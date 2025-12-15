<template>
  <div>
    <div class="flex justify-between items-center mb-4">
      <h2 class="text-2xl font-bold">停车场列表</h2>
      <div class="space-x-2">
        <el-button type="success" @click="handleExport">导出 Excel</el-button>
        <el-button @click="triggerImport">导入 Excel</el-button>
        <input ref="fileInputRef" type="file" accept=".xlsx,.xls" class="hidden" @change="onFileChange" />
        <el-button type="warning" :disabled="selectedRows.length === 0" @click="handleBatchEnable" v-if="hasPermission('lot:edit') && !isOperator">批量启用</el-button>
        <el-button type="info" :disabled="selectedRows.length === 0" @click="handleBatchDisable" v-if="hasPermission('lot:edit') && !isOperator">批量停用</el-button>
        <el-button type="danger" :disabled="selectedRows.length === 0" @click="handleBatchDelete" v-if="hasPermission('lot:edit') && !isOperator">批量删除</el-button>
        <el-button type="primary" v-if="hasPermission('lot:edit')" @click="$router.push('/parking/new')">新增停车场</el-button>
      </div>
    </div>
    <el-card class="mb-4">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="名称">
          <el-input v-model="searchForm.name" placeholder="停车场名称" clearable />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="searchForm.address" placeholder="地址" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.enabled" placeholder="全部" clearable style="width: 120px">
            <el-option label="正常" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    <el-card>
      <el-table :data="tableData" style="width: 100%" v-loading="loading" @row-click="handleRowClick" @selection-change="onSelectionChange">
        <el-table-column type="selection" width="48" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="名称" />
        <el-table-column prop="address" label="地址" />
        <el-table-column prop="totalSpaces" label="总车位" />
        <el-table-column prop="availableSpaces" label="可用车位" />
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="scope.row.enabled === 1 ? 'success' : 'warning'">
              {{ scope.row.enabled === 1 ? '正常' : (isOperator ? '待审核' : '停用') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <el-button size="small" type="primary" v-if="hasPermission('lot:edit')" @click="$router.push(`/parking/edit/${scope.row.id}`)">编辑</el-button>
            <el-popconfirm title="确定删除吗？" @confirm="handleDelete(scope.row.id)">
              <template #reference>
                <el-button size="small" type="danger" v-if="hasPermission('lot:edit') && !isOperator">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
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
import { useRouter } from 'vue-router'
import { usePermission } from '@/composables/usePermission'
import { useUserStore } from '@/stores/user'
import * as XLSX from 'xlsx'
import { saveAs } from 'file-saver'
import { getParkingLotsPage, getParkingLotsList, createParkingLot, updateParkingLot, deleteParkingLot } from '@/api/parking'
import type { ParkingLot } from '@/types'
import { ElMessage } from 'element-plus'

const { hasPermission } = usePermission()
const userStore = useUserStore()
const router = useRouter()
const loading = ref(false)
const tableData = ref<ParkingLot[]>([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchForm = ref<{ name?: string; address?: string; enabled?: number | undefined }>({ name: '', address: '', enabled: undefined })
const selectedRows = ref<ParkingLot[]>([])
const fileInputRef = ref<HTMLInputElement>()
const isOperator = userStore.hasRole('operator')

const loadData = async () => {
  loading.value = true
  try {
    const res = await getParkingLotsPage({
      current: currentPage.value,
      size: pageSize.value,
      name: searchForm.value.name?.trim() || undefined,
      address: searchForm.value.address?.trim() || undefined,
      enabled: searchForm.value.enabled
    })
    if (res.code === 200) {
      tableData.value = res.data.records
      total.value = res.data.total
    }
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadData()
}

const handleReset = () => {
  searchForm.value = { name: '', address: '', enabled: undefined }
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

const onSelectionChange = (rows: ParkingLot[]) => {
  selectedRows.value = rows
}

const handleRowClick = (row: ParkingLot) => {
  router.push(`/parking/${row.id}`)
}

const handleDelete = async (id: number) => {
  try {
    const res = await deleteParkingLot(id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadData()
    }
  } catch (error) {
    console.error(error)
  }
}

const handleBatchDelete = async () => {
  if (selectedRows.value.length === 0) return
  await Promise.all(selectedRows.value.map(r => deleteParkingLot(r.id)))
  ElMessage.success('批量删除成功')
  selectedRows.value = []
  loadData()
}

const handleBatchEnable = async () => {
  if (selectedRows.value.length === 0) return
  await Promise.all(selectedRows.value.map(r => updateParkingLot({ id: r.id, enabled: 1 })))
  ElMessage.success('批量启用成功')
  loadData()
}

const handleBatchDisable = async () => {
  if (selectedRows.value.length === 0) return
  await Promise.all(selectedRows.value.map(r => updateParkingLot({ id: r.id, enabled: 0 })))
  ElMessage.success('批量停用成功')
  loadData()
}

const handleExport = async () => {
  const res = await getParkingLotsList()
  if (res.code === 200) {
    let rows = res.data
    const name = searchForm.value.name?.trim()
    const address = searchForm.value.address?.trim()
    const enabled = searchForm.value.enabled
    if (name) rows = rows.filter(x => x.name?.includes(name))
    if (address) rows = rows.filter(x => x.address?.includes(address))
    if (enabled !== undefined) rows = rows.filter(x => x.enabled === enabled)
    const ws = XLSX.utils.json_to_sheet(rows)
    const wb = XLSX.utils.book_new()
    XLSX.utils.book_append_sheet(wb, ws, 'ParkingLots')
    const wbout = XLSX.write(wb, { bookType: 'xlsx', type: 'array' })
    saveAs(new Blob([wbout], { type: 'application/octet-stream' }), 'parking-lots.xlsx')
  }
}

const triggerImport = () => {
  fileInputRef.value?.click()
}

const onFileChange = async (e: Event) => {
  const file = (e.target as HTMLInputElement).files?.[0]
  if (!file) return
  try {
    const data = await file.arrayBuffer()
    const wb = XLSX.read(data, { type: 'array' })
    const sheetName = wb.SheetNames && wb.SheetNames.length > 0 ? wb.SheetNames[0] : ''
    if (!sheetName) {
      ElMessage.warning('未找到工作表')
      return
    }
    const ws = wb.Sheets[sheetName]
    const list = XLSX.utils.sheet_to_json(ws || {}) as Array<Partial<ParkingLot>>
    if (list.length === 0) {
      ElMessage.warning('文件中没有数据')
      return
    }
    for (const item of list) {
      const payload: Partial<ParkingLot> = {
        name: item.name || '',
        address: item.address || '',
        longitude: item.longitude ?? undefined,
        latitude: item.latitude ?? undefined,
        totalSpaces: item.totalSpaces ?? 0,
        availableSpaces: item.availableSpaces ?? 0,
        enabled: item.enabled ?? 1,
        bizHours: item.bizHours ?? '',
        priceDesc: item.priceDesc ?? '',
        tags: item.tags ?? ''
      }
      try {
        await createParkingLot(payload)
      } catch (_) {}
    }
    ElMessage.success('导入完成')
    ;(e.target as HTMLInputElement).value = ''
    loadData()
  } catch (err) {
    console.error(err)
    ElMessage.error('导入失败')
  }
}

onMounted(() => {
  loadData()
})
</script>
