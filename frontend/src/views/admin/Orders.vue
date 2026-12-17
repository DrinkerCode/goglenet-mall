<template>
  <div class="admin-orders">
    <div class="page-header">
      <h2>Orders</h2>
    </div>
    
    <div class="filter-bar">
      <el-input v-model="searchKeyword" placeholder="Search orders..." style="width: 300px" @keyup.enter="fetchOrders" />
      <el-select v-model="filterStatus" placeholder="Status" clearable @change="fetchOrders">
        <el-option label="Pending Payment" :value="0" />
        <el-option label="Pending Shipment" :value="1" />
        <el-option label="Shipped" :value="2" />
        <el-option label="Completed" :value="3" />
        <el-option label="Cancelled" :value="4" />
        <el-option label="Refunded" :value="5" />
      </el-select>
    </div>
    
    <el-table :data="orders" v-loading="loading" stripe>
      <el-table-column prop="orderNo" label="Order No" width="180" />
      <el-table-column prop="receiverName" label="Customer" width="120" />
      <el-table-column prop="totalAmount" label="Total" width="100">
        <template #default="{ row }">${{ row.totalAmount }}</template>
      </el-table-column>
      <el-table-column prop="payAmount" label="Paid" width="100">
        <template #default="{ row }">${{ row.payAmount }}</template>
      </el-table-column>
      <el-table-column prop="status" label="Status" width="120">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="Created" width="180" />
      <el-table-column label="Actions" width="200" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="showOrderDetail(row)">View</el-button>
          <el-button v-if="row.status === 1" link type="warning" @click="shipOrder(row)">Ship</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <el-pagination
      v-model:current-page="page"
      v-model:page-size="pageSize"
      :total="total"
      :page-sizes="[10, 20, 50]"
      layout="total, sizes, prev, pager, next"
      @current-change="fetchOrders"
      @size-change="fetchOrders"
      style="margin-top: 20px; justify-content: flex-end"
    />
    
    <el-dialog v-model="showShipDialog" title="Ship Order" width="400px">
      <el-form :model="shipForm" label-width="100px">
        <el-form-item label="Company">
          <el-select v-model="shipForm.company" placeholder="Select company">
            <el-option label="FedEx" value="FedEx" />
            <el-option label="UPS" value="UPS" />
            <el-option label="DHL" value="DHL" />
            <el-option label="USPS" value="USPS" />
          </el-select>
        </el-form-item>
        <el-form-item label="Tracking No">
          <el-input v-model="shipForm.trackingNo" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showShipDialog = false">Cancel</el-button>
        <el-button type="primary" @click="confirmShip">Confirm</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="showDetailDialog" title="Order Detail" width="700px">
      <div v-if="currentOrder" class="order-detail">
        <div class="detail-section">
          <h4>Order Info</h4>
          <p><strong>Order No:</strong> {{ currentOrder.orderNo }}</p>
          <p><strong>Status:</strong> <el-tag :type="getStatusType(currentOrder.status)">{{ getStatusText(currentOrder.status) }}</el-tag></p>
          <p><strong>Total:</strong> ${{ currentOrder.totalAmount }}</p>
          <p><strong>Paid:</strong> ${{ currentOrder.payAmount }}</p>
        </div>
        <div class="detail-section">
          <h4>Shipping Address</h4>
          <p>{{ currentOrder.receiverName }} {{ currentOrder.receiverPhone }}</p>
          <p>{{ currentOrder.receiverProvince }} {{ currentOrder.receiverCity }} {{ currentOrder.receiverDistrict }}</p>
          <p>{{ currentOrder.receiverAddress }}</p>
        </div>
        <div class="detail-section">
          <h4>Items</h4>
          <el-table :data="currentOrder.orderItems" size="small">
            <el-table-column prop="productName" label="Product" />
            <el-table-column prop="skuName" label="SKU" />
            <el-table-column prop="price" label="Price">
              <template #default="{ row }">${{ row.price }}</template>
            </el-table-column>
            <el-table-column prop="quantity" label="Qty" />
            <el-table-column label="Subtotal">
              <template #default="{ row }">${{ row.totalAmount }}</template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '@/utils/api'

const orders = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchKeyword = ref('')
const filterStatus = ref(null)
const showShipDialog = ref(false)
const showDetailDialog = ref(false)
const currentOrder = ref(null)
const shipForm = ref({ company: '', trackingNo: '' })

onMounted(() => {
  fetchOrders()
})

async function fetchOrders() {
  loading.value = true
  try {
    const res = await api.get('/admin/orders', {
      params: {
        page: page.value,
        size: pageSize.value,
        keyword: searchKeyword.value,
        status: filterStatus.value,
      },
    })
    orders.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

function getStatusType(status) {
  const types = { 0: 'warning', 1: 'info', 2: 'primary', 3: 'success', 4: 'danger', 5: 'danger' }
  return types[status] || 'info'
}

function getStatusText(status) {
  const texts = { 0: 'Pending Payment', 1: 'Pending Shipment', 2: 'Shipped', 3: 'Completed', 4: 'Cancelled', 5: 'Refunded' }
  return texts[status] || 'Unknown'
}

function showOrderDetail(order) {
  currentOrder.value = order
  showDetailDialog.value = true
}

function shipOrder(order) {
  currentOrder.value = order
  shipForm.value = { company: '', trackingNo: '' }
  showShipDialog.value = true
}

async function confirmShip() {
  if (!shipForm.value.company || !shipForm.value.trackingNo) {
    ElMessage.warning('Please fill in all fields')
    return
  }
  
  try {
    await api.put(`/admin/orders/${currentOrder.value.id}/ship`, null, {
      params: {
        company: shipForm.value.company,
        trackingNo: shipForm.value.trackingNo,
      },
    })
    ElMessage.success('Order shipped')
    showShipDialog.value = false
    await fetchOrders()
  } catch (e) {
    ElMessage.error('Failed to ship order')
  }
}
</script>

<style lang="scss" scoped>
.admin-orders {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    h2 { margin: 0; }
  }
  
  .filter-bar {
    display: flex;
    gap: 16px;
    margin-bottom: 20px;
  }
  
  .order-detail {
    .detail-section {
      margin-bottom: 20px;
      h4 { margin-bottom: 10px; border-bottom: 1px solid #eee; padding-bottom: 8px; }
      p { margin: 8px 0; color: #666; }
    }
  }
}
</style>
