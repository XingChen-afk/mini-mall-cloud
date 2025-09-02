<template>
  <div>
    <el-row :gutter="16">
      <el-col v-for="card in cards" :key="card.label" :span="6">
        <el-card>
          <div class="card-label">{{ card.label }}</div>
          <div class="card-value">{{ card.value }}</div>
        </el-card>
      </el-col>
    </el-row>
    <el-card class="tips">
      <p>这是 mini-mall-cloud 的管理后台示例页面。</p>
      <p>真实数据需要启动后端各服务（网关 8080）后再查看。</p>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'

// 占位数据，接通后端统计接口后再替换
const cards = ref([
  { label: '商品总数', value: '—' },
  { label: '今日订单', value: '—' },
  { label: '注册用户', value: '—' },
  { label: '待发货', value: '—' },
])
</script>

<style scoped>
.card-label {
  color: #909399;
  font-size: 14px;
}
.card-value {
  font-size: 28px;
  font-weight: bold;
  margin-top: 8px;
}
.tips {
  margin-top: 16px;
  color: #666;
}
</style>
