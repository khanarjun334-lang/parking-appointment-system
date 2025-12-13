<template>
  <div>
    <div class="flex justify-between items-center mb-4">
      <h2 class="text-2xl font-bold">停车场列表</h2>
      <div class="space-x-2">
        <el-button type="success" @click="handleExport">导出 Excel</el-button>
        <el-button type="primary" v-if="hasPermission('lot:edit')" @click="$router.push('/parking/new')">新增停车场</el-button>
      </div>
    </div>
    
    <el-card>
      <el-table :data="tableData" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="名称" />
        <el-table-column prop="address" label="地址" />
        <el-table-column prop="totalSpaces" label="总车位" />
        <el-table-column prop="availableSpaces" label="可用车位" />
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <el-button size="small" @click="$router.push(`/parking/${scope.row.id}`)">查看</el-button>
            <el-button size="small" type="primary" v-if="hasPermission('lot:edit')">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { usePermission } from '@/composables/usePermission'
import * as XLSX from 'xlsx'
import { saveAs } from 'file-saver'

const { hasPermission } = usePermission()
const loading = ref(false)

const tableData = ref([
  {
    id: 1,
    name: '中央公园停车场',
    address: '主干道 123 号',
    totalSpaces: 100,
    availableSpaces: 45,
    status: 1
  },
  {
    id: 2,
    name: '西区车库',
    address: '西大街 456 号',
    totalSpaces: 200,
    availableSpaces: 12,
    status: 1
  }
])

const handleExport = () => {
  const ws = XLSX.utils.json_to_sheet(tableData.value)
  const wb = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(wb, ws, 'ParkingLots')
  const wbout = XLSX.write(wb, { bookType: 'xlsx', type: 'array' })
  saveAs(new Blob([wbout], { type: 'application/octet-stream' }), 'parking-lots.xlsx')
}
</script>
