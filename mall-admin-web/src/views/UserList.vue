<template>
  <div>
    <el-alert
      title="用户管理目前仅支持按 ID 查询单个用户，列表接口待后端补充。"
      type="info"
      :closable="false"
      class="tip"
    />
    <div class="toolbar">
      <el-input v-model="userId" placeholder="输入用户 ID" class="search" />
      <el-button type="primary" @click="loadUser">查询</el-button>
    </div>
    <el-descriptions v-if="user" :column="2" border>
      <el-descriptions-item label="ID">{{ user.id }}</el-descriptions-item>
      <el-descriptions-item label="用户名">{{ user.username }}</el-descriptions-item>
      <el-descriptions-item label="昵称">{{ user.nickname }}</el-descriptions-item>
      <el-descriptions-item label="手机号">{{ user.phone || '—' }}</el-descriptions-item>
    </el-descriptions>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/api/request'

const userId = ref('')
const user = ref(null)

async function loadUser() {
  if (!userId.value) {
    ElMessage.warning('请输入用户 ID')
    return
  }
  try {
    user.value = await request.get(`/user/users/${userId.value}`)
  } catch {
    user.value = null
  }
}
</script>

<style scoped>
.tip {
  margin-bottom: 16px;
}
.toolbar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}
.search {
  width: 240px;
}
</style>
