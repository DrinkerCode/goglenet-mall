<template>
  <div class="admin-articles">
    <div class="page-header">
      <h2>Articles</h2>
      <el-button type="primary" @click="showDialog(null)">Add Article</el-button>
    </div>
    
    <el-table :data="articles" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="title" label="Title" />
      <el-table-column prop="category.name" label="Category" width="120" />
      <el-table-column prop="viewCount" label="Views" width="80" />
      <el-table-column prop="status" label="Status" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? 'Published' : 'Draft' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="Created" width="180" />
      <el-table-column label="Actions" width="150">
        <template #default="{ row }">
          <el-button link type="primary" @click="showDialog(row)">Edit</el-button>
          <el-button link type="danger" @click="deleteArticle(row)">Delete</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <el-dialog v-model="dialogVisible" :title="isEdit ? 'Edit Article' : 'Add Article'" width="700px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="Title"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="Slug"><el-input v-model="form.slug" /></el-form-item>
        <el-form-item label="Category">
          <el-select v-model="form.categoryId" clearable>
            <el-option v-for="cat in categories" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="Cover"><el-input v-model="form.cover" /></el-form-item>
        <el-form-item label="Summary"><el-input v-model="form.summary" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="Content"><el-input v-model="form.content" type="textarea" :rows="8" /></el-form-item>
        <el-form-item label="Status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">Published</el-radio>
            <el-radio :value="0">Draft</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="saveArticle">Save</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/utils/api'

const articles = ref([])
const categories = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const form = reactive({ id: null, title: '', slug: '', categoryId: null, cover: '', summary: '', content: '', status: 1 })
const isEdit = computed(() => !!form.id)

onMounted(async () => {
  await Promise.all([fetchArticles(), fetchCategories()])
})

async function fetchArticles() {
  loading.value = true
  try {
    const res = await api.get('/admin/articles')
    articles.value = res.data?.records || []
  } finally {
    loading.value = false
  }
}

async function fetchCategories() {
  try {
    const res = await api.get('/article-categories')
    categories.value = res.data || []
  } catch (e) {}
}

function showDialog(article) {
  if (article) {
    Object.assign(form, article)
  } else {
    Object.assign(form, { id: null, title: '', slug: '', categoryId: null, cover: '', summary: '', content: '', status: 1 })
  }
  dialogVisible.value = true
}

async function saveArticle() {
  try {
    if (isEdit.value) {
      await api.put(`/admin/articles/${form.id}`, form)
    } else {
      await api.post('/admin/articles', form)
    }
    ElMessage.success('Article saved')
    dialogVisible.value = false
    await fetchArticles()
  } catch (e) {
    ElMessage.error('Failed to save article')
  }
}

async function deleteArticle(article) {
  try {
    await ElMessageBox.confirm('Are you sure?', 'Confirm', { type: 'warning' })
    await api.delete(`/admin/articles/${article.id}`)
    ElMessage.success('Article deleted')
    await fetchArticles()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('Failed to delete article')
  }
}
</script>

<style lang="scss" scoped>
.admin-articles {
  .page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; h2 { margin: 0; } }
}
</style>
