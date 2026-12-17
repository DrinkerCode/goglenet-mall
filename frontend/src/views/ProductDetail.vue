<template>
  <div class="product-detail">
    <div class="product-main">
      <div class="product-gallery">
        <div class="main-image">
          <img :src="currentImage" :alt="product.name" />
        </div>
        <div class="thumbnails" v-if="images.length > 1">
          <img
            v-for="(img, index) in images"
            :key="index"
            :src="img"
            :class="{ active: currentImage === img }"
            @click="currentImage = img"
          />
        </div>
      </div>
      
      <div class="product-info">
        <h1 class="product-name">{{ product.name }}</h1>
        <p class="product-desc">{{ product.description }}</p>
        
        <div class="price-box">
          <span class="current-price">${{ selectedSku?.price || product.price }}</span>
          <span v-if="selectedSku?.originalPrice || product.originalPrice" class="original-price">
            ${{ selectedSku?.originalPrice || product.originalPrice }}
          </span>
        </div>
        
        <div class="sku-selector" v-if="product.skuList?.length">
          <h4>Select Options:</h4>
          <div class="sku-options">
            <div
              v-for="sku in product.skuList"
              :key="sku.id"
              :class="['sku-option', { active: selectedSku?.id === sku.id, disabled: sku.stock <= 0 }]"
              @click="selectSku(sku)"
            >
              {{ sku.name }}
            </div>
          </div>
        </div>
        
        <div class="quantity-selector">
          <span>Quantity:</span>
          <el-input-number v-model="quantity" :min="1" :max="maxStock" />
          <span class="stock-info">Stock: {{ maxStock }}</span>
        </div>
        
        <div class="action-buttons">
          <el-button type="primary" size="large" @click="addToCart" :disabled="maxStock <= 0">
            Add to Cart
          </el-button>
          <el-button size="large" @click="buyNow" :disabled="maxStock <= 0">
            Buy Now
          </el-button>
          <el-button size="large" @click="toggleFavorite">
            <el-icon><Star /></el-icon>
          </el-button>
        </div>
        
        <div class="product-meta">
          <p><strong>SKU:</strong> {{ selectedSku?.skuCode || product.sku }}</p>
          <p><strong>Category:</strong> 
            <router-link :to="`/category/${category?.slug}`">{{ category?.name }}</router-link>
          </p>
          <p v-if="brand">
            <strong>Brand:</strong>
            <router-link :to="`/brand/${brand.slug}`">{{ brand.name }}</router-link>
          </p>
        </div>
      </div>
    </div>
    
    <div class="product-tabs">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="Description" name="description">
          <div class="product-detail-content" v-html="product.detail"></div>
        </el-tab-pane>
        <el-tab-pane label="Reviews" name="reviews">
          <div class="reviews-section">
            <div v-if="reviews.length === 0" class="no-reviews">
              No reviews yet. Be the first to review!
            </div>
            <div v-else class="review-list">
              <div v-for="review in reviews" :key="review.id" class="review-item">
                <div class="review-header">
                  <span class="reviewer">{{ review.user?.nickname }}</span>
                  <el-rate :model-value="review.rating" disabled />
                  <span class="date">{{ formatDate(review.createTime) }}</span>
                </div>
                <p class="review-content">{{ review.content }}</p>
              </div>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
    
    <section class="related-products" v-if="relatedProducts.length">
      <h2>Related Products</h2>
      <div class="products-grid">
        <product-card
          v-for="product in relatedProducts"
          :key="product.id"
          :product="product"
        />
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useHead } from '@vueuse/head'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'
import api from '@/utils/api'
import ProductCard from '@/components/ProductCard.vue'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const product = ref({})
const category = ref(null)
const brand = ref(null)
const reviews = ref([])
const relatedProducts = ref([])
const selectedSku = ref(null)
const quantity = ref(1)
const currentImage = ref('')
const activeTab = ref('description')

const images = computed(() => {
  if (product.value.images) {
    try {
      return JSON.parse(product.value.images)
    } catch {
      return [product.value.mainImage]
    }
  }
  return product.value.mainImage ? [product.value.mainImage] : []
})

const maxStock = computed(() => {
  if (selectedSku.value) {
    return selectedSku.value.stock
  }
  return product.value.stock || 0
})

useHead({
  title: computed(() => product.value.name || 'Product Detail'),
  meta: [
    { name: 'description', content: computed(() => product.value.seoDescription || product.value.description) },
    { name: 'keywords', content: computed(() => product.value.seoKeywords) },
    { property: 'og:title', content: computed(() => product.value.name) },
    { property: 'og:description', content: computed(() => product.value.description) },
    { property: 'og:image', content: computed(() => product.value.mainImage) },
    { property: 'og:type', content: 'product' },
  ],
})

watch(() => route.params.slug, fetchProduct, { immediate: true })

async function fetchProduct() {
  try {
    const res = await api.get(`/products/slug/${route.params.slug}`)
    product.value = res.data
    
    if (product.value.mainImage) {
      currentImage.value = product.value.mainImage
    }
    
    if (product.value.categoryId) {
      const catRes = await api.get(`/categories/${product.value.categoryId}`)
      category.value = catRes.data
    }
    
    if (product.value.brandId) {
      const brandRes = await api.get(`/brands/${product.value.brandId}`)
      brand.value = brandRes.data
    }
    
    fetchReviews()
    fetchRelatedProducts()
    fetchStructuredData()
  } catch (e) {
    ElMessage.error('Product not found')
    router.push('/')
  }
}

async function fetchReviews() {
  try {
    const res = await api.get(`/products/${product.value.id}/reviews`)
    reviews.value = res.data?.records || res.data || []
  } catch (e) {
    console.error('Failed to fetch reviews:', e)
  }
}

async function fetchRelatedProducts() {
  try {
    const res = await api.get('/products', {
      params: {
        categoryId: product.value.categoryId,
        size: 4,
      },
    })
    relatedProducts.value = (res.data?.records || []).filter(p => p.id !== product.value.id).slice(0, 4)
  } catch (e) {
    console.error('Failed to fetch related products:', e)
  }
}

async function fetchStructuredData() {
  try {
    const res = await api.get(`/seo/structured-data/product/${product.value.id}`)
    const script = document.createElement('script')
    script.type = 'application/ld+json'
    script.textContent = JSON.stringify(res.data)
    document.head.appendChild(script)
  } catch (e) {
    console.error('Failed to fetch structured data:', e)
  }
}

function selectSku(sku) {
  if (sku.stock > 0) {
    selectedSku.value = sku
    if (sku.image) {
      currentImage.value = sku.image
    }
    quantity.value = 1
  }
}

async function addToCart() {
  if (!userStore.isLoggedIn) {
    router.push({ name: 'Login', query: { redirect: route.fullPath } })
    return
  }
  
  await cartStore.addToCart({
    productId: product.value.id,
    skuId: selectedSku.value?.id,
    quantity: quantity.value,
  })
  
  ElMessage.success('Added to cart')
}

async function buyNow() {
  await addToCart()
  router.push('/checkout')
}

async function toggleFavorite() {
  if (!userStore.isLoggedIn) {
    router.push({ name: 'Login', query: { redirect: route.fullPath } })
    return
  }
  
  try {
    await api.post(`/products/${product.value.id}/favorite`)
    ElMessage.success('Added to favorites')
  } catch (e) {
    ElMessage.error('Failed to add to favorites')
  }
}

function formatDate(date) {
  return dayjs(date).format('YYYY-MM-DD')
}
</script>

<style lang="scss" scoped>
.product-detail {
  max-width: 1200px;
  margin: 0 auto;
  background: #fff;
  border-radius: 8px;
  padding: 24px;
}

.product-main {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 40px;
  margin-bottom: 40px;
}

.product-gallery {
  .main-image {
    border-radius: 8px;
    overflow: hidden;
    margin-bottom: 16px;
    
    img {
      width: 100%;
      height: 400px;
      object-fit: cover;
    }
  }
  
  .thumbnails {
    display: flex;
    gap: 8px;
    
    img {
      width: 80px;
      height: 80px;
      object-fit: cover;
      border-radius: 4px;
      cursor: pointer;
      border: 2px solid transparent;
      
      &.active {
        border-color: #409eff;
      }
    }
  }
}

.product-info {
  .product-name {
    font-size: 24px;
    margin: 0 0 16px;
  }
  
  .product-desc {
    color: #666;
    margin-bottom: 24px;
  }
  
  .price-box {
    margin-bottom: 24px;
    
    .current-price {
      font-size: 28px;
      font-weight: bold;
      color: #f56c6c;
    }
    
    .original-price {
      font-size: 18px;
      color: #999;
      text-decoration: line-through;
      margin-left: 12px;
    }
  }
  
  .sku-selector {
    margin-bottom: 24px;
    
    h4 {
      margin-bottom: 12px;
    }
    
    .sku-options {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
      
      .sku-option {
        padding: 8px 16px;
        border: 1px solid #ddd;
        border-radius: 4px;
        cursor: pointer;
        
        &.active {
          border-color: #409eff;
          background: #ecf5ff;
        }
        
        &.disabled {
          opacity: 0.5;
          cursor: not-allowed;
        }
      }
    }
  }
  
  .quantity-selector {
    display: flex;
    align-items: center;
    gap: 16px;
    margin-bottom: 24px;
    
    .stock-info {
      color: #999;
    }
  }
  
  .action-buttons {
    display: flex;
    gap: 12px;
    margin-bottom: 24px;
  }
  
  .product-meta {
    p {
      margin: 8px 0;
      color: #666;
      
      a {
        color: #409eff;
        text-decoration: none;
      }
    }
  }
}

.product-tabs {
  margin-bottom: 40px;
}

.product-detail-content {
  line-height: 1.8;
  
  img {
    max-width: 100%;
  }
}

.reviews-section {
  .review-item {
    padding: 16px 0;
    border-bottom: 1px solid #eee;
    
    .review-header {
      display: flex;
      align-items: center;
      gap: 12px;
      margin-bottom: 8px;
      
      .reviewer {
        font-weight: bold;
      }
      
      .date {
        color: #999;
        font-size: 12px;
      }
    }
    
    .review-content {
      margin: 0;
      line-height: 1.6;
    }
  }
}

.related-products {
  h2 {
    font-size: 20px;
    margin-bottom: 20px;
  }
  
  .products-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 20px;
  }
}

@media (max-width: 768px) {
  .product-main {
    grid-template-columns: 1fr;
  }
  
  .related-products .products-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
