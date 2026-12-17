<template>
  <div class="admin-coupons">
    <div class="page-header">
      <h2>Coupons</h2>
      <el-button type="primary" @click="showDialog(null)">Add Coupon</el-button>
    </div>
    
    <el-table :data="coupons" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="Name" />
      <el-table-column prop="code" label="Code" width="120" />
      <el-table-column prop="type" label="Type" width="100">
        <template #default="{ row }">
          <el-tag>{{ ['-', 'Discount', 'Percent', 'No Threshold'][row.type] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="value" label="Value" width="100">
        <template #default="{ row }">
          {{ row.type === 2 ? row.value + '%' : '$' + row.value }}
        </template>
      </el-table-column>
      <el-table-column prop="minAmount" label="Min Amount" width="100">
        <template #default="{ row }">${{ row.minAmount }}</template>
      </el-table-column>
      <el-table-column label="Usage" width="100">
        <template #default="{ row }">{{ row.used }}/{{ row.total }}</template>
      </el-table-column>
      <el-table-column prop="status" label="Status" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? 'Active' : 'Inactive' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="Actions" width="150">
        <template #default="{ row }">
          <el-button link type="primary" @click="showDialog(row)">Edit</el-button>
          <el-button link type="danger" @click="deleteCoupon(row)">Delete</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <el-pagination
      v-model:current-page="page"
      v-model:page-size="pageSize"
      :total="total"
      :page-sizes="[10, 20, 50]"
      layout="total, sizes, prev, pager, next"
      @current-change="fetchCoupons"
      @size-change="fetchCoupons"
      style="margin-top: 20px; justify-content: flex-end"
    />
    
    <el-dialog v-model="dialogVisible" :title="isEdit ? 'Edit Coupon' : 'Add Coupon'" width="500px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="Name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="Code">
          <el-input v-model="form.code" />
        </el-form-item>
        <el-form-item label="Type">
          <el-select v-model="form.type">
            <el-option label="Discount" :value="1" />
            <el-option label="Percent" :value="2" />
            <el-option label="No Threshold" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="Value">
          <el-input-number v-model="form.value" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="Min Amount">
          <el-input-number v-model="form.minAmount" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="Max Discount">
          <el-input-number v-model="form.maxDiscount" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="Total">
          <el-input-number v-model="form.total" :min="1" />
        </el-form-item>
        <el-form-item label="Per User Limit">
          <el-input-number v-model="form.perLimit" :min="1" />
        </el-form-item>
        <el-form-item label="Start Time">
          <el-date-picker v-model="form.startTime" type="datetime" />
        </el-form-item>
        <el-form-item label="End Time">
          <el-date-picker v-model="form.endTime" type="datetime" />
        </el-form-item>
        <el-form-item label="Status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">Active</el-radio>
            <el-radio :value="0">Inactive</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="saveCoupon">Save</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/utils/api'

const coupons = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const form = reactive({
  id: null,
  name: '',
  code: '',
  type: 1,
  value: 0,
  minAmount: 0,
  maxDiscount: null,
  total: 100,
  perLimit: 1,
  startTime: null,
  endTime: null,
  status: 1,
})

const isEdit = computed(() => !!form.id)

onMounted(() => {
  fetchCoupons()
})

async function fetchCoupons() {
  loading.value = true
  try {
    const res = await api.get('/admin/coupons', {
      params: { page: page.value, size: pageSize.value },
    })
    coupons.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

function showDialog(coupon) {
  if (coupon) {
    Object.assign(form, coupon)
  } else {
    Object.assign(form, {
      id: null,
      name: '',
      code: '',
      type: 1,
      value: 0,
      minAmount: 0,
      maxDiscount: null,
      total: 100,
      perLimit: 1,
      startTime: null,
      endTime: null,
      status: 1,
    })
  }
  dialogVisible.value = true
}

async function saveCoupon() {
  try {
    if (isEdit.value) {
      await api.put(`/admin/coupons/${form.id}`, form)
      ElMessage.success('Coupon updated')
    } else {
      await api.post('/admin/coupons', form)
      ElMessage.success('Coupon created')
    }
    dialogVisible.value = false
    await fetchCoupons()
  } catch (e) {
    ElMessage.error('Failed to save coupon')
  }
}

async function deleteCoupon(coupon) {
  try {
    await ElMessageBox.confirm('Are you sure?', 'Confirm', { type: 'warning' })
    await api.delete(`/admin/coupons/${coupon.id}`)
    ElMessage.success('Coupon deleted')
    await fetchCoupons()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('Failed to delete coupon')
    }
  }
}
</script>

<style lang="scss" scoped>
.admin-coupons {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    h2 { margin: 0; }
  }
}
</style>
