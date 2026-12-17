<template>
  <div class="admin-dashboard">
    <el-row :gutter="20">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background: #409eff">
            <el-icon :size="32"><Goods /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.productCount }}</div>
            <div class="stat-label">Products</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background: #67c23a">
            <el-icon :size="32"><List /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.orderCount }}</div>
            <div class="stat-label">Orders</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background: #e6a23c">
            <el-icon :size="32"><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.userCount }}</div>
            <div class="stat-label">Users</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon" style="background: #f56c6c">
            <el-icon :size="32"><Money /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">${{ stats.totalRevenue }}</div>
            <div class="stat-label">Revenue</div>
          </div>
        </div>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="16">
        <div class="dashboard-card">
          <h3>Recent Orders</h3>
          <el-table :data="recentOrders" stripe>
            <el-table-column prop="orderNo" label="Order No" width="180" />
            <el-table-column prop="receiverName" label="Customer" />
            <el-table-column prop="totalAmount" label="Amount">
              <template #default="{ row }">
                ${{ row.totalAmount }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="Status">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="Date" width="180" />
          </el-table>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="dashboard-card">
          <h3>Top Products</h3>
          <div class="top-products">
            <div v-for="(product, index) in topProducts" :key="product.id" class="product-item">
              <span class="rank">{{ index + 1 }}</span>
              <span class="name">{{ product.name }}</span>
              <span class="sales">{{ product.sales }} sold</span>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/utils/api'

const stats = ref({
  productCount: 0,
  orderCount: 0,
  userCount: 0,
  totalRevenue: 0,
})

const recentOrders = ref([])
const topProducts = ref([])

onMounted(async () => {
  await Promise.all([
    fetchStats(),
    fetchRecentOrders(),
    fetchTopProducts(),
  ])
})

async function fetchStats() {
  try {
    const [products, orders, users] = await Promise.all([
      api.get('/admin/products', { params: { size: 1 } }),
      api.get('/admin/orders', { params: { size: 1 } }),
      api.get('/admin/users', { params: { size: 1 } }),
    ])
    
    stats.value.productCount = products.data?.total || 0
    stats.value.orderCount = orders.data?.total || 0
    stats.value.userCount = users.data?.total || 0
    stats.value.totalRevenue = '0.00'
  } catch (e) {
    console.error('Failed to fetch stats:', e)
  }
}

async function fetchRecentOrders() {
  try {
    const res = await api.get('/admin/orders', { params: { size: 10 } })
    recentOrders.value = res.data?.records || []
  } catch (e) {
    console.error('Failed to fetch recent orders:', e)
  }
}

async function fetchTopProducts() {
  try {
    const res = await api.get('/products/hot', { params: { limit: 5 } })
    topProducts.value = res.data || []
  } catch (e) {
    console.error('Failed to fetch top products:', e)
  }
}

function getStatusType(status) {
  const types = {
    0: 'warning',
    1: 'info',
    2: 'primary',
    3: 'success',
    4: 'danger',
    5: 'danger',
  }
  return types[status] || 'info'
}

function getStatusText(status) {
  const texts = {
    0: 'Pending Payment',
    1: 'Pending Shipment',
    2: 'Shipped',
    3: 'Completed',
    4: 'Cancelled',
    5: 'Refunded',
  }
  return texts[status] || 'Unknown'
}
</script>

<style lang="scss" scoped>
.admin-dashboard {
  .stat-card {
    background: #fff;
    border-radius: 8px;
    padding: 20px;
    display: flex;
    align-items: center;
    gap: 16px;
    
    .stat-icon {
      width: 64px;
      height: 64px;
      border-radius: 8px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
    }
    
    .stat-info {
      .stat-value {
        font-size: 28px;
        font-weight: bold;
        color: #333;
      }
      
      .stat-label {
        color: #999;
        font-size: 14px;
      }
    }
  }
  
  .dashboard-card {
    background: #fff;
    border-radius: 8px;
    padding: 20px;
    
    h3 {
      margin: 0 0 16px;
      font-size: 16px;
    }
  }
  
  .top-products {
    .product-item {
      display: flex;
      align-items: center;
      padding: 12px 0;
      border-bottom: 1px solid #eee;
      
      &:last-child {
        border-bottom: none;
      }
      
      .rank {
        width: 24px;
        height: 24px;
        background: #409eff;
        color: #fff;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 12px;
        margin-right: 12px;
      }
      
      .name {
        flex: 1;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }
      
      .sales {
        color: #999;
        font-size: 12px;
      }
    }
  }
}
</style>
