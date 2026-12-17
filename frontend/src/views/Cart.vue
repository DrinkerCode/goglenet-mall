<template>
  <div class="cart-page">
    <h1>Shopping Cart</h1>
    
    <div v-if="cartStore.items.length === 0" class="empty-cart">
      <el-empty description="Your cart is empty">
        <router-link to="/products">
          <el-button type="primary">Continue Shopping</el-button>
        </router-link>
      </el-empty>
    </div>
    
    <div v-else class="cart-content">
      <div class="cart-items">
        <el-table :data="cartStore.items" @selection-change="handleSelectionChange">
          <el-table-column type="selection" width="55" />
          <el-table-column label="Product" min-width="300">
            <template #default="{ row }">
              <div class="product-cell">
                <img :src="row.product?.mainImage" :alt="row.product?.name" />
                <div class="product-info">
                  <router-link :to="`/product/${row.product?.slug}`">
                    {{ row.product?.name }}
                  </router-link>
                  <p v-if="row.sku" class="sku-name">{{ row.sku?.name }}</p>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="Price" width="120">
            <template #default="{ row }">
              ${{ row.sku?.price || row.product?.price }}
            </template>
          </el-table-column>
          <el-table-column label="Quantity" width="150">
            <template #default="{ row }">
              <el-input-number
                v-model="row.quantity"
                :min="1"
                :max="row.sku?.stock || row.product?.stock"
                size="small"
                @change="(val) => updateQuantity(row.id, val)"
              />
            </template>
          </el-table-column>
          <el-table-column label="Subtotal" width="120">
            <template #default="{ row }">
              ${{ ((row.sku?.price || row.product?.price) * row.quantity).toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column label="Action" width="80">
            <template #default="{ row }">
              <el-button type="danger" link @click="removeItem(row.id)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
      
      <div class="cart-summary">
        <div class="summary-item">
          <span>Selected Items:</span>
          <span>{{ selectedItems.length }}</span>
        </div>
        <div class="summary-item total">
          <span>Total:</span>
          <span>${{ totalAmount.toFixed(2) }}</span>
        </div>
        
        <div class="coupon-section">
          <el-input v-model="couponCode" placeholder="Coupon code" />
          <el-button @click="applyCoupon">Apply</el-button>
        </div>
        
        <el-button type="primary" size="large" @click="checkout" :disabled="selectedItems.length === 0">
          Checkout
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useCartStore } from '@/stores/cart'

const router = useRouter()
const cartStore = useCartStore()

const selectedItems = ref([])
const couponCode = ref('')

const totalAmount = computed(() => {
  return selectedItems.value.reduce((total, item) => {
    const price = item.sku?.price || item.product?.price || 0
    return total + price * item.quantity
  }, 0)
})

onMounted(() => {
  cartStore.fetchCart()
})

function handleSelectionChange(selection) {
  selectedItems.value = selection
}

async function updateQuantity(cartId, quantity) {
  await cartStore.updateQuantity(cartId, quantity)
}

async function removeItem(cartId) {
  await cartStore.removeFromCart(cartId)
}

async function applyCoupon() {
  if (!couponCode.value) {
    ElMessage.warning('Please enter coupon code')
    return
  }
  ElMessage.success('Coupon applied')
}

function checkout() {
  const cartIds = selectedItems.value.map(item => item.id).join(',')
  router.push({ name: 'Checkout', query: { cartIds } })
}
</script>

<style lang="scss" scoped>
.cart-page {
  max-width: 1200px;
  margin: 0 auto;
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  
  h1 {
    margin-bottom: 24px;
  }
}

.cart-content {
  display: grid;
  grid-template-columns: 1fr 300px;
  gap: 24px;
}

.product-cell {
  display: flex;
  gap: 16px;
  
  img {
    width: 80px;
    height: 80px;
    object-fit: cover;
    border-radius: 4px;
  }
  
  .product-info {
    a {
      font-weight: 500;
      color: #333;
      text-decoration: none;
      
      &:hover {
        color: #409eff;
      }
    }
    
    .sku-name {
      color: #999;
      font-size: 12px;
      margin: 4px 0 0;
    }
  }
}

.cart-summary {
  background: #f9f9f9;
  border-radius: 8px;
  padding: 20px;
  height: fit-content;
  
  .summary-item {
    display: flex;
    justify-content: space-between;
    margin-bottom: 12px;
    
    &.total {
      font-size: 18px;
      font-weight: bold;
      margin-top: 16px;
      padding-top: 16px;
      border-top: 1px solid #eee;
    }
  }
  
  .coupon-section {
    display: flex;
    gap: 8px;
    margin: 20px 0;
  }
  
  .el-button {
    width: 100%;
    margin-top: 16px;
  }
}
</style>
