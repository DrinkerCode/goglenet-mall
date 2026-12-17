<template>
  <div class="home-page">
    <section class="hero-banner">
      <el-carousel height="400px" :interval="5000">
        <el-carousel-item v-for="banner in banners" :key="banner.id">
          <a :href="banner.link" class="banner-link">
            <img :src="banner.image" :alt="banner.title" />
            <div class="banner-content">
              <h2>{{ banner.title }}</h2>
            </div>
          </a>
        </el-carousel-item>
      </el-carousel>
    </section>
    
    <section class="category-section">
      <h2>Shop by Category</h2>
      <div class="category-grid">
        <router-link
          v-for="category in categories.slice(0, 8)"
          :key="category.id"
          :to="`/category/${category.slug}`"
          class="category-card"
        >
          <img v-if="category.image" :src="category.image" :alt="category.name" />
          <div class="category-icon" v-else>
            <el-icon :size="48"><Grid /></el-icon>
          </div>
          <h3>{{ category.name }}</h3>
        </router-link>
      </div>
    </section>
    
    <section class="products-section">
      <h2>Hot Products</h2>
      <div class="products-grid">
        <product-card
          v-for="product in hotProducts"
          :key="product.id"
          :product="product"
        />
      </div>
    </section>
    
    <section class="products-section">
      <h2>New Arrivals</h2>
      <div class="products-grid">
        <product-card
          v-for="product in newProducts"
          :key="product.id"
          :product="product"
        />
      </div>
    </section>
    
    <section class="products-section">
      <h2>Recommended</h2>
      <div class="products-grid">
        <product-card
          v-for="product in recommendProducts"
          :key="product.id"
          :product="product"
        />
      </div>
    </section>
    
    <section class="brands-section">
      <h2>Popular Brands</h2>
      <div class="brands-grid">
        <router-link
          v-for="brand in brands.slice(0, 8)"
          :key="brand.id"
          :to="`/brand/${brand.slug}`"
          class="brand-card"
        >
          <img v-if="brand.logo" :src="brand.logo" :alt="brand.name" />
          <span v-else>{{ brand.name }}</span>
        </router-link>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useHead } from '@vueuse/head'
import api from '@/utils/api'
import { useSiteStore } from '@/stores/site'
import ProductCard from '@/components/ProductCard.vue'

const siteStore = useSiteStore()

const banners = ref([])
const hotProducts = ref([])
const newProducts = ref([])
const recommendProducts = ref([])
const categories = ref([])
const brands = ref([])

useHead({
  title: 'Home',
  meta: [
    { name: 'description', content: 'Welcome to GogleNet Mall - Your trusted online shopping destination' },
  ],
})

onMounted(async () => {
  const [bannersRes, hotRes, newRes, recommendRes] = await Promise.all([
    api.get('/banners', { params: { position: 'home' } }),
    api.get('/products/hot', { params: { limit: 8 } }),
    api.get('/products/new', { params: { limit: 8 } }),
    api.get('/products/recommend', { params: { limit: 8 } }),
  ])
  
  banners.value = bannersRes.data
  hotProducts.value = hotRes.data
  newProducts.value = newRes.data
  recommendProducts.value = recommendRes.data
  categories.value = siteStore.categories
  brands.value = siteStore.brands
})
</script>

<style lang="scss" scoped>
.home-page {
  max-width: 1200px;
  margin: 0 auto;
}

.hero-banner {
  margin-bottom: 40px;
  
  .banner-link {
    display: block;
    height: 100%;
    position: relative;
    
    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
    
    .banner-content {
      position: absolute;
      bottom: 0;
      left: 0;
      right: 0;
      padding: 40px;
      background: linear-gradient(transparent, rgba(0, 0, 0, 0.7));
      color: #fff;
      
      h2 {
        font-size: 32px;
        margin: 0;
      }
    }
  }
}

.category-section,
.products-section,
.brands-section {
  margin-bottom: 50px;
  
  h2 {
    font-size: 24px;
    margin-bottom: 24px;
    padding-bottom: 12px;
    border-bottom: 2px solid #409eff;
  }
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.category-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  text-align: center;
  text-decoration: none;
  color: #333;
  transition: all 0.3s;
  
  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  }
  
  img {
    width: 80px;
    height: 80px;
    object-fit: cover;
    border-radius: 50%;
    margin-bottom: 12px;
  }
  
  .category-icon {
    width: 80px;
    height: 80px;
    margin: 0 auto 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #f5f5f5;
    border-radius: 50%;
  }
  
  h3 {
    margin: 0;
    font-size: 16px;
  }
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.brands-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.brand-card {
  background: #fff;
  border-radius: 8px;
  padding: 30px;
  text-align: center;
  text-decoration: none;
  color: #333;
  transition: all 0.3s;
  
  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  }
  
  img {
    max-width: 100%;
    max-height: 60px;
  }
  
  span {
    font-size: 18px;
    font-weight: bold;
  }
}

@media (max-width: 992px) {
  .category-grid,
  .products-grid,
  .brands-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .category-grid,
  .products-grid,
  .brands-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
