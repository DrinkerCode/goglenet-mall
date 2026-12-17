<template>
  <div class="admin-settings">
    <div class="page-header">
      <h2>Site Settings</h2>
    </div>
    
    <el-tabs v-model="activeTab">
      <el-tab-pane label="Basic Settings" name="basic">
        <el-form :model="basicForm" label-width="150px">
          <el-form-item label="Site Name">
            <el-input v-model="basicForm.site_name" />
          </el-form-item>
          <el-form-item label="Site URL">
            <el-input v-model="basicForm.site_url" />
          </el-form-item>
          <el-form-item label="Site Logo">
            <el-input v-model="basicForm.site_logo" />
          </el-form-item>
          <el-form-item label="Site Keywords">
            <el-input v-model="basicForm.site_keywords" />
          </el-form-item>
          <el-form-item label="Site Description">
            <el-input v-model="basicForm.site_description" type="textarea" :rows="3" />
          </el-form-item>
          <el-form-item label="ICP Number">
            <el-input v-model="basicForm.site_icp" />
          </el-form-item>
          <el-form-item label="Copyright">
            <el-input v-model="basicForm.site_copyright" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="saveBasicSettings">Save</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>
      
      <el-tab-pane label="Contact Settings" name="contact">
        <el-form :model="contactForm" label-width="150px">
          <el-form-item label="Contact Email">
            <el-input v-model="contactForm.contact_email" />
          </el-form-item>
          <el-form-item label="Contact Phone">
            <el-input v-model="contactForm.contact_phone" />
          </el-form-item>
          <el-form-item label="Contact Address">
            <el-input v-model="contactForm.contact_address" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="saveContactSettings">Save</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>
      
      <el-tab-pane label="Social Media" name="social">
        <el-form :model="socialForm" label-width="150px">
          <el-form-item label="Facebook">
            <el-input v-model="socialForm.social_facebook" />
          </el-form-item>
          <el-form-item label="Twitter">
            <el-input v-model="socialForm.social_twitter" />
          </el-form-item>
          <el-form-item label="Instagram">
            <el-input v-model="socialForm.social_instagram" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="saveSocialSettings">Save</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>
      
      <el-tab-pane label="Shipping Settings" name="shipping">
        <el-form :model="shippingForm" label-width="150px">
          <el-form-item label="Free Shipping Amount">
            <el-input-number v-model="shippingForm.free_shipping_amount" :min="0" />
          </el-form-item>
          <el-form-item label="Default Freight">
            <el-input-number v-model="shippingForm.default_freight" :min="0" :precision="2" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="saveShippingSettings">Save</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '@/utils/api'

const activeTab = ref('basic')
const basicForm = reactive({
  site_name: '',
  site_url: '',
  site_logo: '',
  site_keywords: '',
  site_description: '',
  site_icp: '',
  site_copyright: '',
})

const contactForm = reactive({
  contact_email: '',
  contact_phone: '',
  contact_address: '',
})

const socialForm = reactive({
  social_facebook: '',
  social_twitter: '',
  social_instagram: '',
})

const shippingForm = reactive({
  free_shipping_amount: 99,
  default_freight: 10,
})

let allConfigs = {}

onMounted(async () => {
  try {
    const res = await api.get('/public/configs')
    allConfigs = res.data || {}
    
    Object.keys(basicForm).forEach(key => {
      basicForm[key] = allConfigs[key] || ''
    })
    Object.keys(contactForm).forEach(key => {
      contactForm[key] = allConfigs[key] || ''
    })
    Object.keys(socialForm).forEach(key => {
      socialForm[key] = allConfigs[key] || ''
    })
    Object.keys(shippingForm).forEach(key => {
      shippingForm[key] = Number(allConfigs[key]) || 0
    })
  } catch (e) {
    console.error('Failed to fetch configs:', e)
  }
})

async function saveSettings(form) {
  try {
    for (const [key, value] of Object.entries(form)) {
      await api.put(`/admin/configs/${key}`, JSON.stringify(value), {
        headers: { 'Content-Type': 'application/json' },
      })
    }
    ElMessage.success('Settings saved')
  } catch (e) {
    ElMessage.error('Failed to save settings')
  }
}

const saveBasicSettings = () => saveSettings(basicForm)
const saveContactSettings = () => saveSettings(contactForm)
const saveSocialSettings = () => saveSettings(socialForm)
const saveShippingSettings = () => saveSettings(shippingForm)
</script>

<style lang="scss" scoped>
.admin-settings {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  
  .page-header {
    margin-bottom: 20px;
    h2 { margin: 0; }
  }
  
  .el-form {
    max-width: 600px;
  }
}
</style>
