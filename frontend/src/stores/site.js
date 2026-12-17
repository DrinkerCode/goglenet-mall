import { defineStore } from 'pinia'
import { ref } from 'vue'
import api from '@/utils/api'

export const useSiteStore = defineStore('site', () => {
  const config = ref({})
  const categories = ref([])
  const brands = ref([])

  async function fetchConfig() {
    try {
      const res = await api.get('/public/configs')
      config.value = res.data
    } catch (e) {
      console.error('Failed to fetch site config:', e)
    }
  }

  async function fetchCategories() {
    try {
      const res = await api.get('/categories')
      categories.value = res.data
    } catch (e) {
      console.error('Failed to fetch categories:', e)
    }
  }

  async function fetchBrands() {
    try {
      const res = await api.get('/brands')
      brands.value = res.data
    } catch (e) {
      console.error('Failed to fetch brands:', e)
    }
  }

  function getConfig(key, defaultValue = '') {
    return config.value[key] || defaultValue
  }

  return {
    config,
    categories,
    brands,
    fetchConfig,
    fetchCategories,
    fetchBrands,
    getConfig,
  }
})
