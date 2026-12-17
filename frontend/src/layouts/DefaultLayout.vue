<template>
  <el-container class="default-layout">
    <el-header class="header">
      <div class="header-content">
        <router-link to="/" class="logo">
          <img src="../public/images/logo.png" alt="GogleNet Mall" />
          <span>{{ siteStore.getConfig('site_name', 'GogleNet Mall') }}</span>
        </router-link>
        
        <div class="search-bar">
          <el-input
            v-model="searchKeyword"
            placeholder="Search products..."
            @keyup.enter="handleSearch"
          >
            <template #append>
              <el-button @click="handleSearch">
                <el-icon><Search /></el-icon>
              </el-button>
            </template>
          </el-input>
        </div>
        
        <div class="header-actions">
          <router-link to="/cart" class="cart-link">
            <el-badge :value="cartStore.itemCount" :hidden="cartStore.itemCount === 0">
              <el-icon :size="24"><ShoppingCart /></el-icon>
            </el-badge>
          </router-link>
          
          <template v-if="userStore.isLoggedIn">
            <el-dropdown @command="handleUserCommand">
              <span class="user-dropdown">
                <el-avatar :size="32" :src="userStore.user?.avatar">
                  {{ userStore.user?.nickname?.charAt(0) || 'U' }}
                </el-avatar>
                <span class="username">{{ userStore.user?.nickname }}</span>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">User Center</el-dropdown-item>
                  <el-dropdown-item command="orders">My Orders</el-dropdown-item>
                  <el-dropdown-item v-if="userStore.isAdmin" command="admin" divided>
                    Admin Panel
                  </el-dropdown-item>
                  <el-dropdown-item command="logout" divided>Logout</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <router-link to="/login">
              <el-button type="primary" plain>Login</el-button>
            </router-link>
          </template>
        </div>
      </div>
    </el-header>
    
    <el-container>
      <el-aside width="220px" class="sidebar">
        <div class="category-nav">
          <h3>Categories</h3>
          <el-menu :default-active="activeCategory" router>
            <template v-for="category in siteStore.categories" :key="category.id">
              <el-sub-menu v-if="category.children?.length" :index="String(category.id)">
                <template #title>
                  <router-link :to="`/category/${category.slug}`">{{ category.name }}</router-link>
                </template>
                <el-menu-item
                  v-for="child in category.children"
                  :key="child.id"
                  :index="String(child.id)"
                  :route="`/category/${child.slug}`"
                >
                  {{ child.name }}
                </el-menu-item>
              </el-sub-menu>
              <el-menu-item v-else :index="String(category.id)" :route="`/category/${category.slug}`">
                {{ category.name }}
              </el-menu-item>
            </template>
          </el-menu>
        </div>
      </el-aside>
      
      <el-main class="main-content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
    
    <el-footer class="footer">
      <div class="footer-content">
        <div class="footer-links">
          <div class="footer-section">
            <h4>Customer Service</h4>
            <router-link to="/page/contact-us">Contact Us</router-link>
            <router-link to="/page/shipping-policy">Shipping Policy</router-link>
            <router-link to="/page/return-policy">Return Policy</router-link>
          </div>
          <div class="footer-section">
            <h4>About Us</h4>
            <router-link to="/page/about-us">About Us</router-link>
            <router-link to="/page/privacy-policy">Privacy Policy</router-link>
            <router-link to="/page/terms-of-service">Terms of Service</router-link>
          </div>
          <div class="footer-section">
            <h4>My Account</h4>
            <router-link to="/orders">My Orders</router-link>
            <router-link to="/user">Account Settings</router-link>
          </div>
        </div>
        
        <div class="footer-bottom">
          <p>{{ siteStore.getConfig('site_copyright', '© 2024 GogleNet. All rights reserved.') }}</p>
          <p v-if="siteStore.getConfig('site_icp')">{{ siteStore.getConfig('site_icp') }}</p>
        </div>
        
        <div class="friend-links" v-if="friendLinks.length">
          <span>Friend Links:</span>
          <a v-for="link in friendLinks" :key="link.id" :href="link.url" target="_blank" rel="noopener">
            {{ link.name }}
          </a>
        </div>
      </div>
    </el-footer>
  </el-container>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'
import { useSiteStore } from '@/stores/site'
import api from '@/utils/api'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const cartStore = useCartStore()
const siteStore = useSiteStore()

const searchKeyword = ref('')
const friendLinks = ref([])

const activeCategory = computed(() => {
  if (route.name === 'Category') {
    const category = siteStore.categories.find(c => c.slug === route.params.slug)
    return category ? String(category.id) : ''
  }
  return ''
})

onMounted(async () => {
  await Promise.all([
    siteStore.fetchConfig(),
    siteStore.fetchCategories(),
    siteStore.fetchBrands(),
  ])
  
  if (userStore.isLoggedIn) {
    cartStore.fetchCart()
  }
  
  try {
    const res = await api.get('/friend-links')
    friendLinks.value = res.data
  } catch (e) {
    console.error('Failed to fetch friend links:', e)
  }
})

function handleSearch() {
  if (searchKeyword.value.trim()) {
    router.push({ name: 'Search', query: { q: searchKeyword.value } })
  }
}

function handleUserCommand(command) {
  switch (command) {
    case 'profile':
      router.push('/user')
      break
    case 'orders':
      router.push('/orders')
      break
    case 'admin':
      router.push('/admin')
      break
    case 'logout':
      userStore.logout()
      router.push('/')
      break
  }
}
</script>

<style lang="scss" scoped>
.default-layout {
  min-height: 100vh;
}

.header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  height: auto !important;
  padding: 12px 24px;
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  gap: 24px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  text-decoration: none;
  color: #333;
  font-size: 20px;
  font-weight: bold;
  
  img {
    height: 40px;
  }
}

.search-bar {
  flex: 1;
  max-width: 500px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.cart-link {
  color: #333;
  
  &:hover {
    color: #409eff;
  }
}

.user-dropdown {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  
  .username {
    color: #333;
  }
}

.sidebar {
  background: #fff;
  border-right: 1px solid #eee;
  padding: 16px;
}

.category-nav {
  h3 {
    margin-bottom: 16px;
    padding-bottom: 8px;
    border-bottom: 2px solid #409eff;
  }
}

.main-content {
  background: #f5f5f5;
  min-height: calc(100vh - 200px);
  padding: 24px;
}

.footer {
  background: #333;
  color: #fff;
  height: auto !important;
  padding: 40px 24px 20px;
}

.footer-content {
  max-width: 1400px;
  margin: 0 auto;
}

.footer-links {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 40px;
  margin-bottom: 30px;
}

.footer-section {
  h4 {
    margin-bottom: 16px;
    font-size: 16px;
  }
  
  a {
    display: block;
    color: #aaa;
    text-decoration: none;
    margin-bottom: 8px;
    
    &:hover {
      color: #fff;
    }
  }
}

.footer-bottom {
  text-align: center;
  padding-top: 20px;
  border-top: 1px solid #444;
  color: #aaa;
  font-size: 14px;
}

.friend-links {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #444;
  font-size: 13px;
  color: #aaa;
  
  a {
    color: #aaa;
    margin-left: 16px;
    text-decoration: none;
    
    &:hover {
      color: #fff;
    }
  }
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
