<template>
  <div>
    <el-table v-loading="loading" :data="list" border>
      <el-table-column prop="orderNo" label="订单号" width="220" />
      <el-table-column label="金额" width="140">
        <template #default="{ row }">{{ formatPrice(row.totalAmount) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="orderStatusTagType(row.status)">
            {{ orderStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="下单时间" />
    </el-table>

    <el-pagination
      class="pager"
      layout="total, prev, pager, next"
      :total="total"
      :page-size="query.pageSize"
      :current-page="query.pageNum"
      @current-change="onPageChange"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { fetchOrders } from '@/api/order'
import { formatPrice, orderStatusText, orderStatusTagType } from '@/utils/format'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ pageNum: 1, pageSize: 10 })

async function loadData() {
  loading.value = true
  try {
    const page = await fetchOrders(query)
    list.value = page.list
    total.value = page.total
  } catch {
    ElMessage.warning('加载订单失败，请确认后端服务已启动')
  } finally {
    loading.value = false
  }
}

function onPageChange(pageNum) {
  query.pageNum = pageNum
  loadData()
}

onMounted(loadData)
</script>

<style scoped>
.pager {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
