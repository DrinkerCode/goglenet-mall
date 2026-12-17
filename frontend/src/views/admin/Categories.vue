<template>
  <div class="admin-categories">
    <div class="page-header">
      <h2>Categories</h2>
      <el-button type="primary" @click="showDialog(null)">Add Category</el-button>
    </div>
    
    <el-table :data="categories" v-loading="loading" row-key="id" default-expand-all>
      <el-table-column prop="name" label="Name" />
      <el-table-column prop="slug" label="Slug" width="150" />
      <el-table-column prop="sort" label="Sort" width="80" />
      <el-table-column prop="status" label="Status" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? 'Active' : 'Inactive' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="Actions" width="200">
        <template #default="{ row }">
          <el-button link type="primary" @click="showDialog(row)">Edit</el-button>
          <el-button link type="danger" @click="deleteCategory(row)">Delete</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <el-dialog v-model="dialogVisible" :title="isEdit ? 'Edit Category' : 'Add Category'" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="Parent">
          <el-cascader
            v-model="form.parentId"
            :options="categoryOptions"
            :props="{ value: 'id', label: 'name', checkStrictly: true }"
            clearable
            placeholder="Root Category"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="Name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="Slug">
          <el-input v-model="form.slug" />
        </el-form-item>
        <el-form-item label="Icon">
          <el-input v-model="form.icon" />
        </el-form-item>
        <el-form-item label="Image">
          <el-input v-model="form.image" />
        </el-form-item>
        <el-form-item label="Description">
          <el-input v-model="form.description" type="textarea" />
        </el-form-item>
        <el-form-item label="Sort">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
        <el-form-item label="Status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">Active</el-radio>
            <el-radio :value="0">Inactive</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="SEO Title">
          <el-input v-model="form.seoTitle" />
        </el-form-item>
        <el-form-item label="SEO Keywords">
          <el-input v-model="form.seoKeywords" />
        </el-form-item>
        <el-form-item label="SEO Description">
          <el-input v-model="form.seoDescription" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="saveCategory">Save</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/utils/api'

const categories = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const form = reactive({
  id: null,
  parentId: null,
  name: '',
  slug: '',
  icon: '',
  image: '',
  description: '',
  sort: 0,
  status: 1,
  seoTitle: '',
  seoKeywords: '',
  seoDescription: '',
})

const isEdit = computed(() => !!form.id)

const categoryOptions = computed(() => {
  return buildTree(categories.value, 0)
})

function buildTree(items, parentId) {
  return items
    .filter(item => item.parentId === parentId)
    .map(item => ({
      ...item,
      children: buildTree(items, item.id),
    }))
}

onMounted(() => {
  fetchCategories()
})

async function fetchCategories() {
  loading.value = true
  try {
    const res = await api.get('/categories')
    categories.value = flattenCategories(res.data || [])
  } finally {
    loading.value = false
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

function showDialog(category) {
  if (category) {
    Object.assign(form, category)
    form.parentId = category.parentId || null
  } else {
    Object.assign(form, {
      id: null,
      parentId: null,
      name: '',
      slug: '',
      icon: '',
      image: '',
      description: '',
      sort: 0,
      status: 1,
      seoTitle: '',
      seoKeywords: '',
      seoDescription: '',
    })
  }
  dialogVisible.value = true
}

async function saveCategory() {
  try {
    if (isEdit.value) {
      await api.put(`/admin/categories/${form.id}`, form)
      ElMessage.success('Category updated')
    } else {
      await api.post('/admin/categories', form)
      ElMessage.success('Category created')
    }
    dialogVisible.value = false
    await fetchCategories()
  } catch (e) {
    ElMessage.error('Failed to save category')
  }
}

async function deleteCategory(category) {
  try {
    await ElMessageBox.confirm('Are you sure you want to delete this category?', 'Confirm', { type: 'warning' })
    await api.delete(`/admin/categories/${category.id}`)
    ElMessage.success('Category deleted')
    await fetchCategories()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('Failed to delete category')
    }
  }
}
</script>

<style lang="scss" scoped>
.admin-categories {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    h2 { margin: 0; }
  }
}
</style>
