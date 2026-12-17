<template>
  <div class="products-page">
    <div class="products-header">
      <h1>Products</h1>
      <div class="filter-bar">
        <el-select v-model="filters.categoryId" placeholder="Category" clearable @change="fetchProducts">
          <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
        </el-select>
        <el-select v-model="filters.sortField" placeholder="Sort by" @change="fetchProducts">
          <el-option label="Default" value="" />
          <el-option label="Price: Low to High" value="price" />
          <el-option label="Price: High to Low" value="price-desc" />
          <el-option label="Best Selling" value="sales" />
          <el-option label="Newest" value="createTime" />
        </el-select>
      </div>
    </div>
    
    <div class="products-grid" v-loading="loading">
      <product-card v-for="product in products" :key="product.id" :product="product" />
    </div>
    
    <el-empty v-if="!loading && products.length === 0" description="No products found" />
    
    <el-pagination
      v-model:current-page="page"
      v-model:page-size="pageSize"
      :total="total"
      :page-sizes="[12, 24, 48]"
      layout="total, sizes, prev, pager, next"
      @current-change="fetchProducts"
      @size-change="fetchProducts"
      style="margin-top: 30px; justify-content: center"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useHead } from '@vueuse/head'
import api from '@/utils/api'
import ProductCard from '@/components/ProductCard.vue'

const route = useRoute()
const products = ref([])
const categories = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(12)
const total = ref(0)

const filters = reactive({
  categoryId: null,
  sortField: '',
})

useHead({
  title: 'Products',
  meta: [{ name: 'description', content: 'Browse all products at GogleNet Mall' }],
})

onMounted(async () => {
  await fetchCategories()
  if (route.query.category) {
    filters.categoryId = Number(route.query.category)
  }
  await fetchProducts()
})

watch(() => route.query, (query) => {
  if (query.category) {
    filters.categoryId = Number(query.category)
    fetchProducts()
  }
})

async function fetchCategories() {
  try {
    const res = await api.get('/categories')
    categories.value = flattenCategories(res.data || [])
  } catch (e) {
    console.error('Failed to fetch categories:', e)
  }
}

function flattenCategories(cats, result = []) {
  cats.forEach(cat => {
    result.push(cat)
    if (cat.children?.length) {
      flattenCategories(cat.children, result)
    }
  })
  return result
}

async function fetchProducts() {
  loading.value = true
  try {
    const [sortField, sortOrder] = filters.sortField ? filters.sortField.split('-') : ['', '']
    const res = await api.get('/products', {
      params: {
        page: page.value,
        size: pageSize.value,
        categoryId: filters.categoryId,
        sortField: sortField || undefined,
        sortOrder: sortOrder || 'asc',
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
.products-page {
  max-width: 1200px;
  margin: 0 auto;
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  
  .products-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;
    
    h1 { margin: 0; }
    
    .filter-bar {
      display: flex;
      gap: 16px;
    }
  }
  
  .products-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 20px;
    min-height: 200px;
  }
}

@media (max-width: 992px) {
  .products-page .products-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .products-page {
    .products-header {
      flex-direction: column;
      gap: 16px;
      
      .filter-bar {
        width: 100%;
        flex-wrap: wrap;
      }
    }
    
    .products-grid {
      grid-template-columns: repeat(2, 1fr);
    }
  }
}
</style>
