<template>
  <div class="user-center">
    <h1>User Center</h1>
    
    <el-tabs v-model="activeTab">
      <el-tab-pane label="Profile" name="profile">
        <el-form :model="profileForm" label-width="100px" @submit.prevent="updateProfile">
          <el-form-item label="Avatar">
            <el-avatar :size="80" :src="profileForm.avatar">
              {{ profileForm.nickname?.charAt(0) }}
            </el-avatar>
          </el-form-item>
          <el-form-item label="Username">
            <el-input v-model="profileForm.username" disabled />
          </el-form-item>
          <el-form-item label="Nickname">
            <el-input v-model="profileForm.nickname" />
          </el-form-item>
          <el-form-item label="Email">
            <el-input v-model="profileForm.email" />
          </el-form-item>
          <el-form-item label="Phone">
            <el-input v-model="profileForm.phone" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="updateProfile">Save</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>
      
      <el-tab-pane label="Addresses" name="addresses">
        <div class="address-list">
          <div v-for="addr in addresses" :key="addr.id" class="address-card">
            <div class="address-content">
              <p><strong>{{ addr.receiverName }}</strong> {{ addr.receiverPhone }}</p>
              <p>{{ addr.province }} {{ addr.city }} {{ addr.district }} {{ addr.detailAddress }}</p>
              <el-tag v-if="addr.isDefault" type="success" size="small">Default</el-tag>
            </div>
            <div class="address-actions">
              <el-button link type="primary" @click="editAddress(addr)">Edit</el-button>
              <el-button link type="warning" @click="setDefault(addr)" v-if="!addr.isDefault">Set Default</el-button>
              <el-button link type="danger" @click="deleteAddress(addr)">Delete</el-button>
            </div>
          </div>
        </div>
        <el-button type="primary" @click="showAddressDialog">Add Address</el-button>
      </el-tab-pane>
      
      <el-tab-pane label="Change Password" name="password">
        <el-form :model="passwordForm" label-width="120px" @submit.prevent="changePassword">
          <el-form-item label="Current Password">
            <el-input v-model="passwordForm.oldPassword" type="password" show-password />
          </el-form-item>
          <el-form-item label="New Password">
            <el-input v-model="passwordForm.newPassword" type="password" show-password />
          </el-form-item>
          <el-form-item label="Confirm Password">
            <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="changePassword">Change Password</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>
    </el-tabs>
    
    <el-dialog v-model="addressDialogVisible" title="Address" width="500px">
      <el-form :model="addressForm" label-width="100px">
        <el-form-item label="Name">
          <el-input v-model="addressForm.receiverName" />
        </el-form-item>
        <el-form-item label="Phone">
          <el-input v-model="addressForm.receiverPhone" />
        </el-form-item>
        <el-form-item label="Province">
          <el-input v-model="addressForm.province" />
        </el-form-item>
        <el-form-item label="City">
          <el-input v-model="addressForm.city" />
        </el-form-item>
        <el-form-item label="District">
          <el-input v-model="addressForm.district" />
        </el-form-item>
        <el-form-item label="Address">
          <el-input v-model="addressForm.detailAddress" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addressDialogVisible = false">Cancel</el-button>
        <el-button type="primary" @click="saveAddress">Save</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import api from '@/utils/api'

const userStore = useUserStore()
const activeTab = ref('profile')
const addresses = ref([])
const addressDialogVisible = ref(false)

const profileForm = reactive({
  username: '',
  nickname: '',
  email: '',
  phone: '',
  avatar: '',
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
})

const addressForm = reactive({
  id: null,
  receiverName: '',
  receiverPhone: '',
  province: '',
  city: '',
  district: '',
  detailAddress: '',
})

onMounted(async () => {
  if (userStore.user) {
    Object.assign(profileForm, userStore.user)
  }
  await fetchAddresses()
})

async function fetchAddresses() {
  try {
    const res = await api.get('/user/addresses')
    addresses.value = res.data || []
  } catch (e) {
    console.error('Failed to fetch addresses:', e)
  }
}

async function updateProfile() {
  try {
    await userStore.updateProfile(profileForm)
    ElMessage.success('Profile updated')
  } catch (e) {
    ElMessage.error('Failed to update profile')
  }
}

async function changePassword() {
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.error('Passwords do not match')
    return
  }
  
  try {
    await api.put('/user/password', null, {
      params: {
        oldPassword: passwordForm.oldPassword,
        newPassword: passwordForm.newPassword,
      },
    })
    ElMessage.success('Password changed')
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
  } catch (e) {
    ElMessage.error('Failed to change password')
  }
}

function showAddressDialog() {
  Object.assign(addressForm, { id: null, receiverName: '', receiverPhone: '', province: '', city: '', district: '', detailAddress: '' })
  addressDialogVisible.value = true
}

function editAddress(addr) {
  Object.assign(addressForm, addr)
  addressDialogVisible.value = true
}

async function saveAddress() {
  try {
    if (addressForm.id) {
      await api.put(`/user/addresses/${addressForm.id}`, addressForm)
    } else {
      await api.post('/user/addresses', addressForm)
    }
    ElMessage.success('Address saved')
    addressDialogVisible.value = false
    await fetchAddresses()
  } catch (e) {
    ElMessage.error('Failed to save address')
  }
}

async function setDefault(addr) {
  try {
    await api.put(`/user/addresses/${addr.id}/default`)
    ElMessage.success('Default address set')
    await fetchAddresses()
  } catch (e) {
    ElMessage.error('Failed to set default address')
  }
}

async function deleteAddress(addr) {
  try {
    await api.delete(`/user/addresses/${addr.id}`)
    ElMessage.success('Address deleted')
    await fetchAddresses()
  } catch (e) {
    ElMessage.error('Failed to delete address')
  }
}
</script>

<style lang="scss" scoped>
.user-center {
  max-width: 800px;
  margin: 0 auto;
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  
  h1 { margin-bottom: 20px; }
}

.address-list {
  margin-bottom: 20px;
}

.address-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border: 1px solid #eee;
  border-radius: 8px;
  margin-bottom: 12px;
  
  .address-content {
    p { margin: 4px 0; }
  }
  
  .address-actions {
    display: flex;
    gap: 8px;
  }
}
</style>
