<template>
  <div class="order-detail-page">
    <div class="order-header">
      <h1>Order #{{ order.orderNo }}</h1>
      <el-tag :type="getStatusType(order.status)" size="large">{{ getStatusText(order.status) }}</el-tag>
    </div>
    
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card header="Order Items">
          <div v-for="item in order.orderItems" :key="item.id" class="order-item">
            <img :src="item.productImage" :alt="item.productName" />
            <div class="item-info">
              <p class="name">{{ item.productName }}</p>
              <p class="sku" v-if="item.skuName">{{ item.skuName }}</p>
            </div>
            <div class="item-price">${{ item.price }}</div>
            <div class="item-qty">x{{ item.quantity }}</div>
            <div class="item-total">${{ item.totalAmount }}</div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card header="Order Info">
          <div class="info-row"><span>Order No:</span><span>{{ order.orderNo }}</span></div>
          <div class="info-row"><span>Total:</span><span>${{ order.totalAmount }}</span></div>
          <div class="info-row"><span>Discount:</span><span>-${{ order.discountAmount }}</span></div>
          <div class="info-row"><span>Shipping:</span><span>${{ order.freightAmount }}</span></div>
          <div class="info-row total"><span>Paid:</span><span>${{ order.payAmount }}</span></div>
        </el-card>
        
        <el-card header="Shipping Address" style="margin-top: 20px">
          <p><strong>{{ order.receiverName }}</strong> {{ order.receiverPhone }}</p>
          <p>{{ order.receiverProvince }} {{ order.receiverCity }} {{ order.receiverDistrict }}</p>
          <p>{{ order.receiverAddress }}</p>
        </el-card>
        
        <el-card header="Logistics" style="margin-top: 20px" v-if="order.deliveryNo">
          <p><strong>Company:</strong> {{ order.deliveryCompany }}</p>
          <p><strong>Tracking:</strong> {{ order.deliveryNo }}</p>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import api from '@/utils/api'

const route = useRoute()
const order = ref({})

onMounted(() => fetchOrder())

async function fetchOrder() {
  try {
    const res = await api.get(`/orders/${route.params.id}`)
    order.value = res.data
  } catch (e) {}
}

function getStatusType(status) {
  return { 0: 'warning', 1: 'info', 2: 'primary', 3: 'success', 4: 'danger', 5: 'danger' }[status] || 'info'
}

function getStatusText(status) {
  return { 0: 'Pending Payment', 1: 'Pending Shipment', 2: 'Shipped', 3: 'Completed', 4: 'Cancelled', 5: 'Refunded' }[status] || 'Unknown'
}
</script>

<style lang="scss" scoped>
.order-detail-page {
  max-width: 1200px;
  margin: 0 auto;
  
  .order-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;
    background: #fff;
    padding: 20px;
    border-radius: 8px;
    
    h1 { margin: 0; }
  }
  
  .order-item {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 12px 0;
    border-bottom: 1px solid #eee;
    
    img { width: 60px; height: 60px; object-fit: cover; border-radius: 4px; }
    .item-info { flex: 1; .name { margin: 0; } .sku { color: #999; font-size: 12px; margin: 4px 0 0; } }
  }
  
  .info-row {
    display: flex;
    justify-content: space-between;
    padding: 8px 0;
    border-bottom: 1px solid #f5f5f5;
    
    &.total { font-weight: bold; font-size: 18px; border-bottom: none; }
  }
}
</style>
