<template>
  <div class="admin-banners">
    <div class="page-header">
      <h2>Banners</h2>
      <el-button type="primary" @click="showDialog(null)">Add Banner</el-button>
    </div>
    
    <el-table :data="banners" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="image" label="Image" width="200">
        <template #default="{ row }">
          <img :src="row.image" style="width: 160px; height: 60px; object-fit: cover; border-radius: 4px" />
        </template>
      </el-table-column>
      <el-table-column prop="title" label="Title" />
      <el-table-column prop="link" label="Link" width="200" />
      <el-table-column prop="position" label="Position" width="100" />
      <el-table-column prop="sort" label="Sort" width="80" />
      <el-table-column prop="status" label="Status" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? 'Active' : 'Inactive' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="Actions" width="150">
        <template #default="{ row }">
          <el-button link type="primary" @click="showDialog(row)">Edit</el-button>
          <el-button link type="danger" @click="deleteBanner(row)">Delete</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <el-dialog v-model="dialogVisible" :title="isEdit ? 'Edit Banner' : 'Add Banner'" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="Title"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="Image"><el-input v-model="form.image" /></el-form-item>
        <el-form-item label="Link"><el-input v-model="form.link" /></el-form-item>
        <el-form-item label="Position">
          <el-select v-model="form.position">
            <el-option label="Home" value="home" />
            <el-option label="Category" value="category" />
          </el-select>
        </el-form-item>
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
        <el-button type="primary" @click="saveBanner">Save</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/utils/api'

const banners = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const form = reactive({ id: null, title: '', image: '', link: '', position: 'home', sort: 0, status: 1 })
const isEdit = computed(() => !!form.id)

onMounted(() => fetchBanners())

async function fetchBanners() {
  loading.value = true
  try {
    const res = await api.get('/admin/banners')
    banners.value = res.data || []
  } finally {
    loading.value = false
  }
}

function showDialog(banner) {
  if (banner) {
    Object.assign(form, banner)
  } else {
    Object.assign(form, { id: null, title: '', image: '', link: '', position: 'home', sort: 0, status: 1 })
  }
  dialogVisible.value = true
}

async function saveBanner() {
  try {
    if (isEdit.value) {
      await api.put(`/admin/banners/${form.id}`, form)
    } else {
      await api.post('/admin/banners', form)
    }
    ElMessage.success('Banner saved')
    dialogVisible.value = false
    await fetchBanners()
  } catch (e) {
    ElMessage.error('Failed to save banner')
  }
}

async function deleteBanner(banner) {
  try {
    await ElMessageBox.confirm('Are you sure?', 'Confirm', { type: 'warning' })
    await api.delete(`/admin/banners/${banner.id}`)
    ElMessage.success('Banner deleted')
    await fetchBanners()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('Failed to delete banner')
  }
}
</script>

<style lang="scss" scoped>
.admin-banners {
  .page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; h2 { margin: 0; } }
}
</style>
