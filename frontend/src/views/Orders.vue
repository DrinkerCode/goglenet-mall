<template>
  <div class="orders-page">
    <h1>My Orders</h1>
    
    <el-tabs v-model="activeStatus" @tab-change="fetchOrders">
      <el-tab-pane label="All" name="" />
      <el-tab-pane label="Pending Payment" name="0" />
      <el-tab-pane label="Pending Shipment" name="1" />
      <el-tab-pane label="Shipped" name="2" />
      <el-tab-pane label="Completed" name="3" />
    </el-tabs>
    
    <div class="order-list" v-loading="loading">
      <div v-for="order in orders" :key="order.id" class="order-card">
        <div class="order-header">
          <div class="order-info">
            <span class="order-no">Order #{{ order.orderNo }}</span>
            <span class="order-date">{{ formatDate(order.createTime) }}</span>
          </div>
          <el-tag :type="getStatusType(order.status)">{{ getStatusText(order.status) }}</el-tag>
        </div>
        
        <div class="order-items">
          <div v-for="item in order.orderItems" :key="item.id" class="order-item">
            <img :src="item.productImage" :alt="item.productName" />
            <div class="item-info">
              <p class="name">{{ item.productName }}</p>
              <p class="sku" v-if="item.skuName">{{ item.skuName }}</p>
            </div>
            <div class="item-price">${{ item.price }}</div>
            <div class="item-qty">x{{ item.quantity }}</div>
          </div>
        </div>
        
        <div class="order-footer">
          <div class="order-total">
            Total: <strong>${{ order.payAmount }}</strong>
          </div>
          <div class="order-actions">
            <el-button v-if="order.status === 0" type="primary" @click="payOrder(order)">Pay Now</el-button>
            <el-button v-if="order.status === 0" @click="cancelOrder(order)">Cancel</el-button>
            <el-button v-if="order.status === 2" type="primary" @click="receiveOrder(order)">Confirm Receipt</el-button>
            <router-link :to="`/order/${order.id}`">
              <el-button>View Detail</el-button>
            </router-link>
          </div>
        </div>
      </div>
    </div>
    
    <el-empty v-if="!loading && orders.length === 0" description="No orders yet" />
    
    <el-pagination
      v-model:current-page="page"
      :total="total"
      layout="prev, pager, next"
      @current-change="fetchOrders"
      style="margin-top: 20px; justify-content: center"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '@/utils/api'
import dayjs from 'dayjs'

const router = useRouter()
const orders = ref([])
const loading = ref(false)
const page = ref(1)
const total = ref(0)
const activeStatus = ref('')

onMounted(() => {
  fetchOrders()
})

async function fetchOrders() {
  loading.value = true
  try {
    const res = await api.get('/orders', {
      params: {
        page: page.value,
        size: 10,
        status: activeStatus.value || undefined,
      },
    })
    orders.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

function formatDate(date) {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

function getStatusType(status) {
  return { 0: 'warning', 1: 'info', 2: 'primary', 3: 'success', 4: 'danger', 5: 'danger' }[status] || 'info'
}

function getStatusText(status) {
  return { 0: 'Pending Payment', 1: 'Pending Shipment', 2: 'Shipped', 3: 'Completed', 4: 'Cancelled', 5: 'Refunded' }[status] || 'Unknown'
}

async function payOrder(order) {
  try {
    await api.put(`/orders/${order.id}/pay`, null, { params: { paymentType: 1 } })
    ElMessage.success('Payment successful')
    await fetchOrders()
  } catch (e) {
    ElMessage.error('Payment failed')
  }
}

async function cancelOrder(order) {
  try {
    await ElMessageBox.confirm('Are you sure you want to cancel this order?', 'Confirm')
    await api.put(`/orders/${order.id}/cancel`)
    ElMessage.success('Order cancelled')
    await fetchOrders()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('Failed to cancel order')
    }
  }
}

async function receiveOrder(order) {
  try {
    await api.put(`/orders/${order.id}/receive`)
    ElMessage.success('Order received')
    await fetchOrders()
  } catch (e) {
    ElMessage.error('Failed to confirm receipt')
  }
}
</script>

<style lang="scss" scoped>
.orders-page {
  max-width: 1000px;
  margin: 0 auto;
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  
  h1 { margin-bottom: 20px; }
}

.order-card {
  border: 1px solid #eee;
  border-radius: 8px;
  margin-bottom: 16px;
  
  .order-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px;
    background: #f9f9f9;
    border-bottom: 1px solid #eee;
    
    .order-info {
      .order-no { font-weight: 500; margin-right: 16px; }
      .order-date { color: #999; font-size: 14px; }
    }
  }
  
  .order-items {
    padding: 16px;
    
    .order-item {
      display: flex;
      align-items: center;
      gap: 16px;
      padding: 8px 0;
      
      img {
        width: 60px;
        height: 60px;
        object-fit: cover;
        border-radius: 4px;
      }
      
      .item-info {
        flex: 1;
        .name { margin: 0; }
        .sku { color: #999; font-size: 12px; margin: 4px 0 0; }
      }
      
      .item-price { color: #f56c6c; }
      .item-qty { color: #999; }
    }
  }
  
  .order-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px;
    border-top: 1px solid #eee;
    
    .order-total {
      font-size: 16px;
      strong { color: #f56c6c; font-size: 18px; }
    }
    
    .order-actions {
      display: flex;
      gap: 8px;
    }
  }
}
</style>
