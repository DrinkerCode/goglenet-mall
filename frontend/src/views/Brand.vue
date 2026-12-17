<template>
  <div class="brand-page">
    <div class="brand-header" v-if="brand">
      <img v-if="brand.logo" :src="brand.logo" :alt="brand.name" class="brand-logo" />
      <h1>{{ brand.name }}</h1>
      <p>{{ brand.description }}</p>
    </div>
    
    <div class="products-grid" v-loading="loading">
      <product-card v-for="product in products" :key="product.id" :product="product" />
    </div>
    
    <el-empty v-if="!loading && products.length === 0" description="No products from this brand" />
    
    <el-pagination
      v-model:current-page="page"
      :total="total"
      layout="prev, pager, next"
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
const brand = ref(null)
const products = ref([])
const loading = ref(false)
const page = ref(1)
const total = ref(0)

watch(() => route.params.slug, fetchBrand, { immediate: true })

async function fetchBrand() {
  try {
    const res = await api.get(`/brands/slug/${route.params.slug}`)
    brand.value = res.data
    useHead({ title: res.data?.seoTitle || res.data?.name, meta: [{ name: 'description', content: res.data?.seoDescription }] })
    await fetchProducts()
  } catch (e) {}
}

async function fetchProducts() {
  if (!brand.value) return
  loading.value = true
  try {
    const res = await api.get('/products', { params: { page: page.value, size: 12, brandId: brand.value.id } })
    products.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.brand-page {
  max-width: 1200px;
  margin: 0 auto;
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  
  .brand-header {
    text-align: center;
    margin-bottom: 30px;
    
    .brand-logo { max-height: 80px; margin-bottom: 16px; }
    h1 { margin: 0 0 8px; }
    p { color: #666; margin: 0; }
  }
  
  .products-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 20px;
    min-height: 200px;
  }
}

@media (max-width: 992px) { .brand-page .products-grid { grid-template-columns: repeat(3, 1fr); } }
@media (max-width: 768px) { .brand-page .products-grid { grid-template-columns: repeat(2, 1fr); } }
</style>
