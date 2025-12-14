<template>
  <div>
    <h2 class="text-2xl font-bold mb-4">审计日志</h2>
    <el-card>
      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="operatorId" label="操作人ID" />
        <el-table-column prop="operatorType" label="类型" />
        <el-table-column prop="action" label="动作" />
        <el-table-column prop="target" label="对象" />
        <el-table-column prop="ipAddress" label="IP" />
        <el-table-column prop="createdAt" label="时间" />
      </el-table>
      <div class="mt-4 flex justify-end">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          layout="total, prev, pager, next"
          :total="total"
          @current-change="loadData"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getAuditLogsPage } from '@/api/system'
import type { AuditLog } from '@/types'

const loading = ref(false)
const tableData = ref<AuditLog[]>([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const loadData = async () => {
  loading.value = true
  try {
    const res = await getAuditLogsPage({ current: currentPage.value, size: pageSize.value })
    if (res.code === 200) {
      tableData.value = res.data.records
      total.value = res.data.total
    }
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>
