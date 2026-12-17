<template>
  <div class="admin-brands">
    <div class="page-header">
      <h2>Brands</h2>
      <el-button type="primary" @click="showDialog(null)">Add Brand</el-button>
    </div>
    
    <el-table :data="brands" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="logo" label="Logo" width="100">
        <template #default="{ row }">
          <img v-if="row.logo" :src="row.logo" style="width: 60px; height: 40px; object-fit: contain" />
        </template>
      </el-table-column>
      <el-table-column prop="name" label="Name" />
      <el-table-column prop="slug" label="Slug" width="150" />
      <el-table-column prop="sort" label="Sort" width="80" />
      <el-table-column prop="status" label="Status" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? 'Active' : 'Inactive' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="Actions" width="150">
        <template #default="{ row }">
          <el-button link type="primary" @click="showDialog(row)">Edit</el-button>
          <el-button link type="danger" @click="deleteBrand(row)">Delete</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <el-dialog v-model="dialogVisible" :title="isEdit ? 'Edit Brand' : 'Add Brand'" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="Name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="Slug"><el-input v-model="form.slug" /></el-form-item>
        <el-form-item label="Logo"><el-input v-model="form.logo" /></el-form-item>
        <el-form-item label="Description"><el-input v-model="form.description" type="textarea" /></el-form-item>
        <el-form-item label="Sort"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
        <el-form-item label="Status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">Active</el-radio>
            <el-radio :value="0">Inactive</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="saveBrand">Save</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/utils/api'

const brands = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const form = reactive({ id: null, name: '', slug: '', logo: '', description: '', sort: 0, status: 1 })
const isEdit = computed(() => !!form.id)

onMounted(() => fetchBrands())

async function fetchBrands() {
  loading.value = true
  try {
    const res = await api.get('/admin/brands', { params: { size: 100 } })
    brands.value = res.data?.records || []
  } finally {
    loading.value = false
  }
}

function showDialog(brand) {
  if (brand) {
    Object.assign(form, brand)
  } else {
    Object.assign(form, { id: null, name: '', slug: '', logo: '', description: '', sort: 0, status: 1 })
  }
  dialogVisible.value = true
}

async function saveBrand() {
  try {
    if (isEdit.value) {
      await api.put(`/admin/brands/${form.id}`, form)
    } else {
      await api.post('/admin/brands', form)
    }
    ElMessage.success('Brand saved')
    dialogVisible.value = false
    await fetchBrands()
  } catch (e) {
    ElMessage.error('Failed to save brand')
  }
}

async function deleteBrand(brand) {
  try {
    await ElMessageBox.confirm('Are you sure?', 'Confirm', { type: 'warning' })
    await api.delete(`/admin/brands/${brand.id}`)
    ElMessage.success('Brand deleted')
    await fetchBrands()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('Failed to delete brand')
  }
}
</script>

<style lang="scss" scoped>
.admin-brands {
  .page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; h2 { margin: 0; } }
}
</style>
