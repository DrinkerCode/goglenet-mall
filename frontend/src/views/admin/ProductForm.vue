<template>
  <div class="admin-product-form">
    <div class="page-header">
      <h2>{{ isEdit ? 'Edit Product' : 'Add Product' }}</h2>
    </div>
    
    <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" v-loading="loading">
      <el-row :gutter="20">
        <el-col :span="16">
          <el-card header="Basic Information">
            <el-form-item label="Name" prop="name">
              <el-input v-model="form.name" />
            </el-form-item>
            <el-form-item label="Slug" prop="slug">
              <el-input v-model="form.slug" placeholder="URL-friendly identifier" />
            </el-form-item>
            <el-form-item label="Category" prop="categoryId">
              <el-cascader
                v-model="form.categoryId"
                :options="categoryOptions"
                :props="{ value: 'id', label: 'name', checkStrictly: true }"
                clearable
                style="width: 100%"
              />
            </el-form-item>
            <el-form-item label="Brand">
              <el-select v-model="form.brandId" clearable placeholder="Select brand">
                <el-option v-for="brand in brands" :key="brand.id" :label="brand.name" :value="brand.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="Description">
              <el-input v-model="form.description" type="textarea" :rows="3" />
            </el-form-item>
            <el-form-item label="Detail">
              <el-input v-model="form.detail" type="textarea" :rows="6" />
            </el-form-item>
          </el-card>
          
          <el-card header="Price & Inventory" style="margin-top: 20px">
            <el-row :gutter="20">
              <el-col :span="8">
                <el-form-item label="Price" prop="price">
                  <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="Original Price">
                  <el-input-number v-model="form.originalPrice" :min="0" :precision="2" style="width: 100%" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="Stock" prop="stock">
                  <el-input-number v-model="form.stock" :min="0" style="width: 100%" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="20">
              <el-col :span="8">
                <el-form-item label="Unit">
                  <el-input v-model="form.unit" placeholder="e.g. pcs, kg" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="Weight (kg)">
                  <el-input-number v-model="form.weight" :min="0" :precision="3" style="width: 100%" />
                </el-form-item>
              </el-col>
            </el-row>
          </el-card>
          
          <el-card header="SKU Variants" style="margin-top: 20px">
            <div v-for="(sku, index) in form.skuList" :key="index" class="sku-item">
              <el-row :gutter="10">
                <el-col :span="6">
                  <el-input v-model="sku.skuCode" placeholder="SKU Code" />
                </el-col>
                <el-col :span="6">
                  <el-input v-model="sku.name" placeholder="Name" />
                </el-col>
                <el-col :span="4">
                  <el-input-number v-model="sku.price" :min="0" :precision="2" placeholder="Price" style="width: 100%" />
                </el-col>
                <el-col :span="4">
                  <el-input-number v-model="sku.stock" :min="0" placeholder="Stock" style="width: 100%" />
                </el-col>
                <el-col :span="4">
                  <el-button type="danger" @click="removeSku(index)">Remove</el-button>
                </el-col>
              </el-row>
            </div>
            <el-button type="primary" plain @click="addSku">Add SKU</el-button>
          </el-card>
        </el-col>
        
        <el-col :span="8">
          <el-card header="Images">
            <el-form-item label="Main Image">
              <el-upload
                action="/api/upload"
                :show-file-list="false"
                :on-success="(res) => form.mainImage = res.data?.url"
              >
                <img v-if="form.mainImage" :src="form.mainImage" style="width: 100%; max-height: 200px; object-fit: cover" />
                <el-icon v-else class="upload-icon"><Plus /></el-icon>
              </el-upload>
            </el-form-item>
          </el-card>
          
          <el-card header="Settings" style="margin-top: 20px">
            <el-form-item label="Status">
              <el-radio-group v-model="form.status">
                <el-radio :value="1">Active</el-radio>
                <el-radio :value="0">Inactive</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="Flags">
              <el-checkbox v-model="form.isNew">New</el-checkbox>
              <el-checkbox v-model="form.isHot">Hot</el-checkbox>
              <el-checkbox v-model="form.isRecommend">Recommend</el-checkbox>
            </el-form-item>
            <el-form-item label="Sort">
              <el-input-number v-model="form.sort" :min="0" />
            </el-form-item>
          </el-card>
          
          <el-card header="SEO" style="margin-top: 20px">
            <el-form-item label="SEO Title">
              <el-input v-model="form.seoTitle" />
            </el-form-item>
            <el-form-item label="SEO Keywords">
              <el-input v-model="form.seoKeywords" />
            </el-form-item>
            <el-form-item label="SEO Description">
              <el-input v-model="form.seoDescription" type="textarea" :rows="3" />
            </el-form-item>
          </el-card>
          
          <div style="margin-top: 20px">
            <el-button type="primary" @click="submitForm" :loading="submitting">
              {{ isEdit ? 'Update' : 'Create' }}
            </el-button>
            <router-link to="/admin/products">
              <el-button style="margin-left: 10px">Cancel</el-button>
            </router-link>
          </div>
        </el-col>
      </el-row>
    </el-form>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import api from '@/utils/api'

const route = useRoute()
const router = useRouter()

const isEdit = computed(() => !!route.params.id)
const formRef = ref()
const loading = ref(false)
const submitting = ref(false)
const categories = ref([])
const brands = ref([])

const form = reactive({
  name: '',
  slug: '',
  categoryId: null,
  brandId: null,
  description: '',
  detail: '',
  price: 0,
  originalPrice: null,
  stock: 0,
  unit: '',
  weight: null,
  mainImage: '',
  status: 1,
  isNew: false,
  isHot: false,
  isRecommend: false,
  sort: 0,
  seoTitle: '',
  seoKeywords: '',
  seoDescription: '',
  skuList: [],
})

const rules = {
  name: [{ required: true, message: 'Please enter product name', trigger: 'blur' }],
  slug: [{ required: true, message: 'Please enter slug', trigger: 'blur' }],
  categoryId: [{ required: true, message: 'Please select category', trigger: 'change' }],
  price: [{ required: true, message: 'Please enter price', trigger: 'blur' }],
  stock: [{ required: true, message: 'Please enter stock', trigger: 'blur' }],
}

const categoryOptions = computed(() => {
  return buildCategoryTree(categories.value, 0)
})

function buildCategoryTree(cats, parentId) {
  return cats
    .filter(c => c.parentId === parentId)
    .map(c => ({
      ...c,
      children: buildCategoryTree(cats, c.id),
    }))
}

onMounted(async () => {
  await Promise.all([
    fetchCategories(),
    fetchBrands(),
  ])
  
  if (isEdit.value) {
    await fetchProduct()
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

async function fetchBrands() {
  try {
    const res = await api.get('/brands')
    brands.value = res.data || []
  } catch (e) {
    console.error('Failed to fetch brands:', e)
  }
}

async function fetchProduct() {
  loading.value = true
  try {
    const res = await api.get(`/admin/products/${route.params.id}`)
    Object.assign(form, res.data)
    form.isNew = !!res.data.isNew
    form.isHot = !!res.data.isHot
    form.isRecommend = !!res.data.isRecommend
    
    if (res.data.images) {
      try {
        form.images = JSON.parse(res.data.images)
      } catch {}
    }
    
    const skuRes = await api.get(`/products/${route.params.id}/skus`)
    form.skuList = skuRes.data || []
  } finally {
    loading.value = false
  }
}

function addSku() {
  form.skuList.push({
    skuCode: '',
    name: '',
    price: form.price,
    stock: 0,
    specs: '',
    image: '',
    weight: null,
  })
}

function removeSku(index) {
  form.skuList.splice(index, 1)
}

async function submitForm() {
  try {
    await formRef.value.validate()
    submitting.value = true
    
    const data = { ...form }
    data.isNew = data.isNew ? 1 : 0
    data.isHot = data.isHot ? 1 : 0
    data.isRecommend = data.isRecommend ? 1 : 0
    
    if (isEdit.value) {
      await api.put(`/admin/products/${route.params.id}`, data)
      ElMessage.success('Product updated')
    } else {
      await api.post('/admin/products', data)
      ElMessage.success('Product created')
    }
    
    router.push('/admin/products')
  } catch (e) {
    if (e !== false) {
      ElMessage.error('Failed to save product')
    }
  } finally {
    submitting.value = false
  }
}
</script>

<style lang="scss" scoped>
.admin-product-form {
  .page-header {
    margin-bottom: 20px;
    
    h2 {
      margin: 0;
    }
  }
  
  .upload-icon {
    width: 100%;
    height: 150px;
    border: 1px dashed #ddd;
    border-radius: 4px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 32px;
    color: #999;
  }
  
  .sku-item {
    margin-bottom: 10px;
    padding: 10px;
    background: #f9f9f9;
    border-radius: 4px;
  }
}
</style>
