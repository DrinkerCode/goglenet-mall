<template>
  <div class="admin-products">
    <div class="page-header">
      <h2>Products</h2>
      <router-link to="/admin/products/create">
        <el-button type="primary">Add Product</el-button>
      </router-link>
    </div>
    
    <div class="filter-bar">
      <el-input v-model="searchKeyword" placeholder="Search products..." style="width: 300px" @keyup.enter="fetchProducts" />
      <el-select v-model="filterCategory" placeholder="Category" clearable @change="fetchProducts">
        <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
      </el-select>
      <el-select v-model="filterStatus" placeholder="Status" clearable @change="fetchProducts">
        <el-option label="Active" :value="1" />
        <el-option label="Inactive" :value="0" />
      </el-select>
    </div>
    
    <el-table :data="products" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="Image" width="100">
        <template #default="{ row }">
          <img :src="row.mainImage" style="width: 60px; height: 60px; object-fit: cover; border-radius: 4px" />
        </template>
      </el-table-column>
      <el-table-column prop="name" label="Name" min-width="200" />
      <el-table-column prop="price" label="Price" width="100">
        <template #default="{ row }">${{ row.price }}</template>
      </el-table-column>
      <el-table-column prop="stock" label="Stock" width="80" />
      <el-table-column prop="sales" label="Sales" width="80" />
      <el-table-column prop="status" label="Status" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? 'Active' : 'Inactive' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="Actions" width="200" fixed="right">
        <template #default="{ row }">
          <router-link :to="`/admin/products/${row.id}/edit`">
            <el-button link type="primary">Edit</el-button>
          </router-link>
          <el-button link type="warning" @click="toggleStatus(row)">
            {{ row.status === 1 ? 'Disable' : 'Enable' }}
          </el-button>
          <el-button link type="danger" @click="deleteProduct(row)">Delete</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <el-pagination
      v-model:current-page="page"
      v-model:page-size="pageSize"
      :total="total"
      :page-sizes="[10, 20, 50]"
      layout="total, sizes, prev, pager, next"
      @current-change="fetchProducts"
      @size-change="fetchProducts"
      style="margin-top: 20px; justify-content: flex-end"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/utils/api'

const products = ref([])
const categories = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchKeyword = ref('')
const filterCategory = ref(null)
const filterStatus = ref(null)

onMounted(async () => {
  await Promise.all([
    fetchProducts(),
    fetchCategories(),
  ])
})

async function fetchProducts() {
  loading.value = true
  try {
    const res = await api.get('/admin/products', {
      params: {
        page: page.value,
        size: pageSize.value,
        keyword: searchKeyword.value,
        categoryId: filterCategory.value,
        status: filterStatus.value,
      },
    })
    products.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

async function fetchCategories() {
  try {
    const res = await api.get('/categories')
    categories.value = res.data || []
  } catch (e) {
    console.error('Failed to fetch categories:', e)
  }
}

async function toggleStatus(product) {
  try {
    await api.put(`/admin/products/${product.id}/status`, null, {
      params: { status: product.status === 1 ? 0 : 1 },
    })
    ElMessage.success('Status updated')
    await fetchProducts()
  } catch (e) {
    ElMessage.error('Failed to update status')
  }
}

async function deleteProduct(product) {
  try {
    await ElMessageBox.confirm('Are you sure you want to delete this product?', 'Confirm', {
      type: 'warning',
    })
    await api.delete(`/admin/products/${product.id}`)
    ElMessage.success('Product deleted')
    await fetchProducts()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('Failed to delete product')
    }
  }
}
</script>

<style lang="scss" scoped>
.admin-products {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    
    h2 {
      margin: 0;
    }
  }
  
  .filter-bar {
    display: flex;
    gap: 16px;
    margin-bottom: 20px;
  }
}
</style>
