<template>
  <div class="admin-users">
    <div class="page-header">
      <h2>Users</h2>
    </div>
    
    <div class="filter-bar">
      <el-input v-model="searchKeyword" placeholder="Search users..." style="width: 300px" @keyup.enter="fetchUsers" />
    </div>
    
    <el-table :data="users" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="avatar" label="Avatar" width="80">
        <template #default="{ row }">
          <el-avatar :src="row.avatar" :size="40">{{ row.nickname?.charAt(0) }}</el-avatar>
        </template>
      </el-table-column>
      <el-table-column prop="username" label="Username" />
      <el-table-column prop="email" label="Email" />
      <el-table-column prop="nickname" label="Nickname" />
      <el-table-column prop="role" label="Role" width="100">
        <template #default="{ row }">
          <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'info'">{{ row.role }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="Status" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? 'Active' : 'Disabled' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="Created" width="180" />
      <el-table-column label="Actions" width="150">
        <template #default="{ row }">
          <el-button link type="warning" @click="toggleStatus(row)">
            {{ row.status === 1 ? 'Disable' : 'Enable' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <el-pagination
      v-model:current-page="page"
      v-model:page-size="pageSize"
      :total="total"
      :page-sizes="[10, 20, 50]"
      layout="total, sizes, prev, pager, next"
      @current-change="fetchUsers"
      @size-change="fetchUsers"
      style="margin-top: 20px; justify-content: flex-end"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '@/utils/api'

const users = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchKeyword = ref('')

onMounted(() => {
  fetchUsers()
})

async function fetchUsers() {
  loading.value = true
  try {
    const res = await api.get('/admin/users', {
      params: {
        page: page.value,
        size: pageSize.value,
        keyword: searchKeyword.value,
      },
    })
    users.value = res.data?.records || []
    total.value = res.data?.total || 0
  } finally {
    loading.value = false
  }
}

async function toggleStatus(user) {
  try {
    await api.put(`/admin/users/${user.id}/status`, null, {
      params: { status: user.status === 1 ? 0 : 1 },
    })
    ElMessage.success('Status updated')
    await fetchUsers()
  } catch (e) {
    ElMessage.error('Failed to update status')
  }
}
</script>

<style lang="scss" scoped>
.admin-users {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    h2 { margin: 0; }
  }
  
  .filter-bar {
    display: flex;
    gap: 16px;
    margin-bottom: 20px;
  }
}
</style>
