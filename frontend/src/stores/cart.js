import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import api from '@/utils/api'

export const useCartStore = defineStore('cart', () => {
  const items = ref([])
  const loading = ref(false)

  const itemCount = computed(() => items.value.length)
  
  const selectedItems = computed(() => items.value.filter(item => item.selected))
  
  const totalAmount = computed(() => {
    return selectedItems.value.reduce((total, item) => {
      const price = item.sku?.price || item.product?.price || 0
      return total + price * item.quantity
    }, 0)
  })

  async function fetchCart() {
    loading.value = true
    try {
      const res = await api.get('/cart')
      items.value = res.data
    } finally {
      loading.value = false
    }
  }

  async function addToCart(data) {
    const res = await api.post('/cart', data)
    await fetchCart()
    return res
  }

  async function updateQuantity(cartId, quantity) {
    await api.put(`/cart/${cartId}`, null, { params: { quantity } })
    await fetchCart()
  }

  async function removeFromCart(cartId) {
    await api.delete(`/cart/${cartId}`)
    await fetchCart()
  }

  async function clearCart() {
    await api.delete('/cart')
    items.value = []
  }

  async function toggleSelected(cartId, selected) {
    await api.put(`/cart/${cartId}/select`, null, { params: { selected } })
    await fetchCart()
  }

  async function selectAll(selected) {
    await api.put('/cart/select-all`, null, { params: { selected } }')
    await fetchCart()
  }

  return {
    items,
    loading,
    itemCount,
    selectedItems,
    totalAmount,
    fetchCart,
    addToCart,
    updateQuantity,
    removeFromCart,
    clearCart,
    toggleSelected,
    selectAll,
  }
})
