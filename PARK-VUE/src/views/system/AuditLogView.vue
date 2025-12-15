<template>
  <div>
    <div class="flex justify-between items-center mb-4">
      <h2 class="text-2xl font-bold">审计日志</h2>
      <div class="space-x-2">
        <el-button type="success" @click="handleExport">导出 Excel</el-button>
        <el-button type="danger" :disabled="selectedRows.length === 0" @click="handleBatchDelete">批量删除</el-button>
      </div>
    </div>
    <el-card class="mb-4">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="操作人ID">
          <el-input v-model="searchForm.operatorId" placeholder="操作人ID" clearable />
        </el-form-item>
        <el-form-item label="动作">
          <el-input v-model="searchForm.action" placeholder="动作" clearable />
        </el-form-item>
        <el-form-item label="对象">
          <el-input v-model="searchForm.target" placeholder="对象" clearable />
        </el-form-item>
        <el-form-item label="IP">
          <el-input v-model="searchForm.ipAddress" placeholder="IP" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    <el-card>
      <el-table :data="tableData" v-loading="loading" @selection-change="onSelectionChange">
        <el-table-column type="selection" width="50" />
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
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import * as XLSX from 'xlsx'
import { saveAs } from 'file-saver'
import { getAuditLogsPage, deleteAuditLog } from '@/api/system'
import type { AuditLog } from '@/types'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref<AuditLog[]>([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const selectedRows = ref<AuditLog[]>([])
const searchForm = ref<{ operatorId?: number | string; action?: string; target?: string; ipAddress?: string }>({})

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { current: currentPage.value, size: pageSize.value }
    if (searchForm.value.operatorId) params.operatorId = Number(searchForm.value.operatorId)
    if (searchForm.value.action) params.action = searchForm.value.action
    if (searchForm.value.target) params.target = searchForm.value.target
    if (searchForm.value.ipAddress) params.ipAddress = searchForm.value.ipAddress
    const res = await getAuditLogsPage(params)
    if (res.code === 200) {
      tableData.value = res.data.records
      total.value = res.data.total
    }
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.value = {}
  currentPage.value = 1
  loadData()
}

const handleSizeChange = (val: number) => {
  pageSize.value = val
  loadData()
}

const handleCurrentChange = (val: number) => {
  currentPage.value = val
  loadData()
}

const onSelectionChange = (rows: AuditLog[]) => {
  selectedRows.value = rows
}

const handleBatchDelete = async () => {
  if (selectedRows.value.length === 0) return
  await ElMessageBox.confirm('确定删除选中的日志吗？', '提示', { type: 'warning' })
  for (const row of selectedRows.value) {
    try {
      await deleteAuditLog(row.id)
    } catch (e) {}
  }
  ElMessage.success('删除成功')
  loadData()
}

const handleExport = () => {
  const data = tableData.value.map((x) => ({
    ID: x.id,
    操作人ID: x.operatorId,
    类型: x.operatorType,
    动作: x.action,
    对象: x.target,
    IP: x.ipAddress,
    时间: x.createdAt
  }))
  const ws = XLSX.utils.json_to_sheet(data)
  const wb = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(wb, ws, 'AuditLogs')
  const wbout = XLSX.write(wb, { bookType: 'xlsx', type: 'array' })
  saveAs(new Blob([wbout], { type: 'application/octet-stream' }), 'audit-logs.xlsx')
}

onMounted(loadData)
</script>
