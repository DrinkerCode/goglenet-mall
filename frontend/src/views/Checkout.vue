<template>
  <div class="checkout-page">
    <h1>Checkout</h1>
    
    <div class="checkout-content">
      <div class="checkout-main">
        <div class="section">
          <h2>Shipping Address</h2>
          <div class="address-list">
            <div
              v-for="addr in addresses"
              :key="addr.id"
              :class="['address-item', { active: selectedAddressId === addr.id }]"
              @click="selectedAddressId = addr.id"
            >
              <div class="address-info">
                <p><strong>{{ addr.receiverName }}</strong> {{ addr.receiverPhone }}</p>
                <p>{{ addr.province }} {{ addr.city }} {{ addr.district }} {{ addr.detailAddress }}</p>
              </div>
              <el-icon v-if="selectedAddressId === addr.id" class="check-icon"><Check /></el-icon>
            </div>
          </div>
          <el-button @click="showAddressDialog = true">Add New Address</el-button>
        </div>
        
        <div class="section">
          <h2>Payment Method</h2>
          <el-radio-group v-model="paymentType">
            <el-radio :value="1">Alipay</el-radio>
            <el-radio :value="2">WeChat Pay</el-radio>
            <el-radio :value="3">Credit Card</el-radio>
          </el-radio-group>
        </div>
        
        <div class="section">
          <h2>Order Items</h2>
          <div class="order-items">
            <div v-for="item in orderItems" :key="item.id" class="order-item">
              <img :src="item.productImage" :alt="item.productName" />
              <div class="item-info">
                <p class="name">{{ item.productName }}</p>
                <p class="sku" v-if="item.skuName">{{ item.skuName }}</p>
              </div>
              <div class="item-price">${{ item.price }}</div>
              <div class="item-quantity">x{{ item.quantity }}</div>
              <div class="item-total">${{ (item.price * item.quantity).toFixed(2) }}</div>
            </div>
          </div>
        </div>
        
        <div class="section">
          <h2>Order Note</h2>
          <el-input
            v-model="userNote"
            type="textarea"
            :rows="3"
            placeholder="Leave a note for your order..."
          />
        </div>
      </div>
      
      <div class="checkout-sidebar">
        <div class="order-summary">
          <h3>Order Summary</h3>
          <div class="summary-row">
            <span>Subtotal:</span>
            <span>${{ subtotal.toFixed(2) }}</span>
          </div>
          <div class="summary-row">
            <span>Shipping:</span>
            <span>${{ shipping.toFixed(2) }}</span>
          </div>
          <div class="summary-row" v-if="discount > 0">
            <span>Discount:</span>
            <span>-${{ discount.toFixed(2) }}</span>
          </div>
          <div class="summary-row total">
            <span>Total:</span>
            <span>${{ total.toFixed(2) }}</span>
          </div>
          
          <el-button type="primary" size="large" @click="placeOrder" :loading="loading">
            Place Order
          </el-button>
        </div>
      </div>
    </div>
    
    <el-dialog v-model="showAddressDialog" title="Add Address" width="500px">
      <el-form :model="newAddress" label-width="100px">
        <el-form-item label="Name">
          <el-input v-model="newAddress.receiverName" />
        </el-form-item>
        <el-form-item label="Phone">
          <el-input v-model="newAddress.receiverPhone" />
        </el-form-item>
        <el-form-item label="Province">
          <el-input v-model="newAddress.province" />
        </el-form-item>
        <el-form-item label="City">
          <el-input v-model="newAddress.city" />
        </el-form-item>
        <el-form-item label="District">
          <el-input v-model="newAddress.district" />
        </el-form-item>
        <el-form-item label="Address">
          <el-input v-model="newAddress.detailAddress" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddressDialog = false">Cancel</el-button>
        <el-button type="primary" @click="saveAddress">Save</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useCartStore } from '@/stores/cart'
import api from '@/utils/api'

const router = useRouter()
const route = useRoute()
const cartStore = useCartStore()

const addresses = ref([])
const selectedAddressId = ref(null)
const paymentType = ref(1)
const userNote = ref('')
const orderItems = ref([])
const loading = ref(false)
const showAddressDialog = ref(false)
const newAddress = ref({})

const subtotal = computed(() => {
  return orderItems.value.reduce((total, item) => total + item.price * item.quantity, 0)
})

const shipping = computed(() => {
  return subtotal.value >= 99 ? 0 : 10
})

const discount = ref(0)

const total = computed(() => {
  return subtotal.value + shipping.value - discount.value
})

onMounted(async () => {
  await fetchAddresses()
  await fetchOrderItems()
})

async function fetchAddresses() {
  try {
    const res = await api.get('/user/addresses')
    addresses.value = res.data
    if (res.data.length > 0) {
      const defaultAddr = res.data.find(a => a.isDefault === 1)
      selectedAddressId.value = defaultAddr?.id || res.data[0].id
    }
  } catch (e) {
    console.error('Failed to fetch addresses:', e)
  }
}

async function fetchOrderItems() {
  const cartIds = route.query.cartIds?.split(',').map(Number) || []
  
  if (cartIds.length > 0) {
    orderItems.value = cartStore.items.filter(item => cartIds.includes(item.id)).map(item => ({
      productId: item.productId,
      skuId: item.skuId,
      productName: item.product?.name,
      skuName: item.sku?.name,
      productImage: item.product?.mainImage,
      price: item.sku?.price || item.product?.price,
      quantity: item.quantity,
    }))
  } else {
    orderItems.value = cartStore.items.filter(item => item.selected).map(item => ({
      productId: item.productId,
      skuId: item.skuId,
      productName: item.product?.name,
      skuName: item.sku?.name,
      productImage: item.product?.mainImage,
      price: item.sku?.price || item.product?.price,
      quantity: item.quantity,
    }))
  }
}

async function saveAddress() {
  try {
    const res = await api.post('/user/addresses', newAddress.value)
    addresses.value.push(res.data)
    selectedAddressId.value = res.data.id
    showAddressDialog.value = false
    newAddress.value = {}
    ElMessage.success('Address saved')
  } catch (e) {
    ElMessage.error('Failed to save address')
  }
}

async function placeOrder() {
  if (!selectedAddressId.value) {
    ElMessage.warning('Please select a shipping address')
    return
  }
  
  loading.value = true
  
  try {
    const address = addresses.value.find(a => a.id === selectedAddressId.value)
    
    const res = await api.post('/orders', {
      cartIds: route.query.cartIds?.split(',').map(Number),
      addressId: selectedAddressId.value,
      paymentType: paymentType.value,
      userNote: userNote.value,
      receiverName: address.receiverName,
      receiverPhone: address.receiverPhone,
      receiverProvince: address.province,
      receiverCity: address.city,
      receiverDistrict: address.district,
      receiverAddress: address.detailAddress,
    })
    
    ElMessage.success('Order placed successfully')
    await cartStore.fetchCart()
    router.push(`/order/${res.data.id}`)
  } catch (e) {
    ElMessage.error('Failed to place order')
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.checkout-page {
  max-width: 1200px;
  margin: 0 auto;
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  
  h1 {
    margin-bottom: 24px;
  }
}

.checkout-content {
  display: grid;
  grid-template-columns: 1fr 350px;
  gap: 24px;
}

.section {
  margin-bottom: 32px;
  
  h2 {
    font-size: 18px;
    margin-bottom: 16px;
    padding-bottom: 8px;
    border-bottom: 1px solid #eee;
  }
}

.address-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  margin-bottom: 16px;
}

.address-item {
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 16px;
  cursor: pointer;
  position: relative;
  
  &.active {
    border-color: #409eff;
    background: #ecf5ff;
  }
  
  .check-icon {
    position: absolute;
    top: 8px;
    right: 8px;
    color: #409eff;
  }
}

.order-items {
  .order-item {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 16px 0;
    border-bottom: 1px solid #eee;
    
    img {
      width: 80px;
      height: 80px;
      object-fit: cover;
      border-radius: 4px;
    }
    
    .item-info {
      flex: 1;
      
      .name {
        font-weight: 500;
        margin: 0 0 4px;
      }
      
      .sku {
        color: #999;
        font-size: 12px;
        margin: 0;
      }
    }
  }
}

.order-summary {
  background: #f9f9f9;
  border-radius: 8px;
  padding: 20px;
  
  h3 {
    margin: 0 0 20px;
  }
  
  .summary-row {
    display: flex;
    justify-content: space-between;
    margin-bottom: 12px;
    
    &.total {
      font-size: 18px;
      font-weight: bold;
      margin-top: 16px;
      padding-top: 16px;
      border-top: 1px solid #ddd;
    }
  }
  
  .el-button {
    width: 100%;
    margin-top: 20px;
  }
}
</style>
