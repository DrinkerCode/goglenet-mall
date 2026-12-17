<template>
  <div class="admin-pages">
    <div class="page-header">
      <h2>Pages</h2>
      <el-button type="primary" @click="showDialog(null)">Add Page</el-button>
    </div>
    
    <el-table :data="pages" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="title" label="Title" />
      <el-table-column prop="slug" label="Slug" width="200" />
      <el-table-column prop="status" label="Status" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? 'Active' : 'Inactive' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="Actions" width="150">
        <template #default="{ row }">
          <el-button link type="primary" @click="showDialog(row)">Edit</el-button>
          <el-button link type="danger" @click="deletePage(row)">Delete</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <el-dialog v-model="dialogVisible" :title="isEdit ? 'Edit Page' : 'Add Page'" width="700px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="Title"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="Slug"><el-input v-model="form.slug" /></el-form-item>
        <el-form-item label="Content"><el-input v-model="form.content" type="textarea" :rows="10" /></el-form-item>
        <el-form-item label="SEO Title"><el-input v-model="form.seoTitle" /></el-form-item>
        <el-form-item label="SEO Keywords"><el-input v-model="form.seoKeywords" /></el-form-item>
        <el-form-item label="SEO Description"><el-input v-model="form.seoDescription" type="textarea" /></el-form-item>
        <el-form-item label="Status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">Active</el-radio>
            <el-radio :value="0">Inactive</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="savePage">Save</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/utils/api'

const pages = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const form = reactive({ id: null, title: '', slug: '', content: '', seoTitle: '', seoKeywords: '', seoDescription: '', status: 1 })
const isEdit = computed(() => !!form.id)

onMounted(() => fetchPages())

async function fetchPages() {
  loading.value = true
  try {
    const res = await api.get('/admin/pages')
    pages.value = res.data || []
  } finally {
    loading.value = false
  }
}

function showDialog(page) {
  if (page) {
    Object.assign(form, page)
  } else {
    Object.assign(form, { id: null, title: '', slug: '', content: '', seoTitle: '', seoKeywords: '', seoDescription: '', status: 1 })
  }
  dialogVisible.value = true
}

async function savePage() {
  try {
    if (isEdit.value) {
      await api.put(`/admin/pages/${form.id}`, form)
    } else {
      await api.post('/admin/pages', form)
    }
    ElMessage.success('Page saved')
    dialogVisible.value = false
    await fetchPages()
  } catch (e) {
    ElMessage.error('Failed to save page')
  }
}

async function deletePage(page) {
  try {
    await ElMessageBox.confirm('Are you sure?', 'Confirm', { type: 'warning' })
    await api.delete(`/admin/pages/${page.id}`)
    ElMessage.success('Page deleted')
    await fetchPages()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('Failed to delete page')
  }
}
</script>

<style lang="scss" scoped>
.admin-pages {
  .page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; h2 { margin: 0; } }
}
</style>
