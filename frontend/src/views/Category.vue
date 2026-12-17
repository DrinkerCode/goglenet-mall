<template>
  <div class="category-page">
    <div class="category-header" v-if="category">
      <h1>{{ category.name }}</h1>
      <p>{{ category.description }}</p>
    </div>
    
    <div class="filter-bar">
      <el-select v-model="sortField" placeholder="Sort by" @change="fetchProducts">
        <el-option label="Default" value="" />
        <el-option label="Price: Low to High" value="price" />
        <el-option label="Price: High to Low" value="price-desc" />
        <el-option label="Best Selling" value="sales" />
      </el-select>
    </div>
    
    <div class="products-grid" v-loading="loading">
      <product-card v-for="product in products" :key="product.id" :product="product" />
    </div>
    
    <el-empty v-if="!loading && products.length === 0" description="No products in this category" />
    
    <el-pagination
      v-model:current-page="page"
      v-model:page-size="pageSize"
      :total="total"
      layout="total, prev, pager, next"
      @current-change="fetchProducts"
      style="margin-top: 30px; justify-content: center"
    />
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useHead } from '@vueuse/head'
import api from '@/utils/api'
import ProductCard from '@/components/ProductCard.vue'

const route = useRoute()
const category = ref(null)
const products = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(12)
const total = ref(0)
const sortField = ref('')

watch(() => route.params.slug, fetchCategory, { immediate: true })

async function fetchCategory() {
  try {
    const res = await api.get(`/categories/slug/${route.params.slug}`)
    category.value = res.data
    
    useHead({
      title: res.data?.seoTitle || res.data?.name,
      meta: [
        { name: 'description', content: res.data?.seoDescription || res.data?.description },
        { name: 'keywords', content: res.data?.seoKeywords },
      ],
    })
    
    await fetchProducts()
  } catch (e) {
    console.error('Category not found:', e)
  }
}

async function fetchProducts() {
  if (!category.value) return
  
  loading.value = true
  try {
    const [field, order] = sortField.value ? sortField.value.split('-') : ['', '']
    const res = await api.get('/products', {
      params: {
        page: page.value,
        size: pageSize.value,
        categoryId: category.value.id,
        sortField: field || undefined,
        sortOrder: order || 'asc',
      },
    })
    products.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.category-page {
  max-width: 1200px;
  margin: 0 auto;
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  
  .category-header {
    margin-bottom: 24px;
    
    h1 { margin: 0 0 8px; }
    p { color: #666; margin: 0; }
  }
  
  .filter-bar {
    margin-bottom: 20px;
  }
  
  .products-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 20px;
    min-height: 200px;
  }
}

@media (max-width: 992px) {
  .category-page .products-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .category-page .products-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
