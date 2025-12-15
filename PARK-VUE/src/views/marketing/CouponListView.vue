<template>
  <div>
    <div class="flex justify-between items-center mb-4">
      <h2 class="text-2xl font-bold">优惠券管理</h2>
      <div class="space-x-2">
        <el-button type="success" @click="handleExport">导出 Excel</el-button>
        <el-button @click="triggerImport">导入 Excel</el-button>
        <input ref="fileInputRef" type="file" accept=".xlsx,.xls" class="hidden" @change="onFileChange" />
        <el-button type="warning" :disabled="selectedRows.length === 0" @click="handleBatchEnable">批量启用</el-button>
        <el-button type="info" :disabled="selectedRows.length === 0" @click="handleBatchDisable">批量停用</el-button>
        <el-button type="danger" :disabled="selectedRows.length === 0" @click="handleBatchDelete">批量删除</el-button>
        <el-button type="primary" @click="handleCreate">新增优惠券</el-button>
      </div>
    </div>
    <el-card class="mb-4">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="名称">
          <el-input v-model="searchForm.name" placeholder="名称" clearable />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="searchForm.type" placeholder="类型" clearable>
            <el-option label="满减" value="amount" />
            <el-option label="折扣" value="percent" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="状态" clearable>
            <el-option label="启用" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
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
        <el-table-column prop="name" label="名称" />
        <el-table-column prop="type" label="类型" />
        <el-table-column prop="value" label="面额/折扣" />
        <el-table-column prop="minSpend" label="最低消费" />
        <el-table-column prop="startTime" label="开始时间" />
        <el-table-column prop="endTime" label="结束时间" />
        <el-table-column prop="totalCount" label="发放总量" />
        <el-table-column prop="status" label="状态" />
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-popconfirm title="确定删除吗？" @confirm="handleDelete(scope.row.id)">
              <template #reference>
                <el-button size="small" type="danger">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑优惠券' : '新增优惠券'" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="名称" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="类型" required>
          <el-select v-model="form.type">
            <el-option label="满减" value="amount" />
            <el-option label="折扣" value="percent" />
          </el-select>
        </el-form-item>
        <el-form-item label="面额/折扣" required>
          <el-input-number v-model="form.value" :precision="2" />
        </el-form-item>
        <el-form-item label="最低消费">
          <el-input-number v-model="form.minSpend" :precision="2" />
        </el-form-item>
        <el-form-item label="开始时间" required>
          <el-date-picker v-model="form.startTime" type="datetime" format="YYYY-MM-DD HH:mm:ss" value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>
        <el-form-item label="结束时间" required>
          <el-date-picker v-model="form.endTime" type="datetime" format="YYYY-MM-DD HH:mm:ss" value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>
        <el-form-item label="发放总量">
          <el-input-number v-model="form.totalCount" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
  </template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import * as XLSX from 'xlsx'
import { saveAs } from 'file-saver'
import { getCouponsPage, createCoupon, updateCoupon, deleteCoupon } from '@/api/marketing'
import type { Coupon } from '@/types'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref<Coupon[]>([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const selectedRows = ref<Coupon[]>([])
const fileInputRef = ref<HTMLInputElement | null>(null)
const searchForm = ref<{ name?: string; type?: string; status?: number }>({})

const dialogVisible = ref(false)
const isEdit = ref(false)
const form = ref<Partial<Coupon>>({})

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { current: currentPage.value, size: pageSize.value }
    if (searchForm.value.name) params.name = searchForm.value.name
    if (searchForm.value.type) params.type = searchForm.value.type
    if (typeof searchForm.value.status === 'number') params.status = searchForm.value.status
    const res = await getCouponsPage(params)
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

const onSelectionChange = (rows: Coupon[]) => {
  selectedRows.value = rows
}

const handleCreate = () => {
  isEdit.value = false
  form.value = { type: 'amount', status: 1 }
  dialogVisible.value = true
}

const handleEdit = (row: Coupon) => {
  isEdit.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

const handleDelete = async (id: number) => {
  await deleteCoupon(id)
  ElMessage.success('删除成功')
  loadData()
}

const handleSubmit = async () => {
  try {
    if (isEdit.value) {
      await updateCoupon(form.value)
    } else {
      await createCoupon(form.value)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } catch (e) {}
}

const handleBatchEnable = async () => {
  if (selectedRows.value.length === 0) return
  for (const row of selectedRows.value) {
    try {
      await updateCoupon({ id: row.id, status: 1 })
    } catch (e) {}
  }
  ElMessage.success('批量启用成功')
  loadData()
}

const handleBatchDisable = async () => {
  if (selectedRows.value.length === 0) return
  for (const row of selectedRows.value) {
    try {
      await updateCoupon({ id: row.id, status: 0 })
    } catch (e) {}
  }
  ElMessage.success('批量停用成功')
  loadData()
}

const handleBatchDelete = async () => {
  if (selectedRows.value.length === 0) return
  await ElMessageBox.confirm('确定删除选中的优惠券吗？', '提示', { type: 'warning' })
  for (const row of selectedRows.value) {
    try {
      await deleteCoupon(row.id)
    } catch (e) {}
  }
  ElMessage.success('删除成功')
  loadData()
}

const handleExport = () => {
  const data = tableData.value.map((x) => ({
    ID: x.id,
    名称: x.name,
    类型: x.type,
    面额折扣: x.value,
    最低消费: x.minSpend,
    开始时间: x.startTime,
    结束时间: x.endTime,
    发放总量: x.totalCount,
    状态: x.status
  }))
  const ws = XLSX.utils.json_to_sheet(data)
  const wb = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(wb, ws, 'Coupons')
  const wbout = XLSX.write(wb, { bookType: 'xlsx', type: 'array' })
  saveAs(new Blob([wbout], { type: 'application/octet-stream' }), 'coupons.xlsx')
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
    const list = XLSX.utils.sheet_to_json(ws || {}) as Array<Partial<Coupon>>
    if (list.length === 0) {
      ElMessage.warning('文件中没有数据')
      return
    }
    for (const item of list) {
      const payload: Partial<Coupon> = {
        name: item.name || '',
        type: (item.type as any) || 'amount',
        value: typeof item.value === 'number' ? item.value : Number(item.value || 0),
        minSpend: typeof item.minSpend === 'number' ? item.minSpend : Number(item.minSpend || 0),
        startTime: (item.startTime as any) || '',
        endTime: (item.endTime as any) || '',
        totalCount: typeof item.totalCount === 'number' ? item.totalCount : Number(item.totalCount || 0),
        status: typeof item.status === 'number' ? item.status : 1
      }
      try {
        await createCoupon(payload)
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

onMounted(loadData)
</script>
