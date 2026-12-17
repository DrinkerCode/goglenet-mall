<template>
  <div class="search-page">
    <div class="search-header">
      <h1>Search Results for "{{ keyword }}"</h1>
      <p>{{ total }} products found</p>
    </div>
    
    <div class="products-grid" v-loading="loading">
      <product-card v-for="product in products" :key="product.id" :product="product" />
    </div>
    
    <el-empty v-if="!loading && products.length === 0" description="No products found" />
    
    <el-pagination
      v-model:current-page="page"
      v-model:page-size="pageSize"
      :total="total"
      layout="total, prev, pager, next"
      @current-change="searchProducts"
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
const keyword = ref('')
const products = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(12)
const total = ref(0)

watch(() => route.query.q, (q) => {
  if (q) {
    keyword.value = q
    searchProducts()
  }
}, { immediate: true })

useHead({
  title: computed(() => `Search: ${keyword.value}`),
  meta: [{ name: 'robots', content: 'noindex' }],
})

async function searchProducts() {
  if (!keyword.value) return
  
  loading.value = true
  try {
    const res = await api.get('/products/search', {
      params: {
        keyword: keyword.value,
        page: page.value,
        size: pageSize.value,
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
.search-page {
  max-width: 1200px;
  margin: 0 auto;
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  
  .search-header {
    margin-bottom: 24px;
    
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

@media (max-width: 992px) {
  .search-page .products-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .search-page .products-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
