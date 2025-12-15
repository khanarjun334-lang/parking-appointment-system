<template>
  <div>
    <div class="flex justify-between items-center mb-4">
      <h2 class="text-2xl font-bold">运营商管理</h2>
      <div class="space-x-2">
        <el-button type="success" @click="handleExport">导出 Excel</el-button>
        <el-button @click="triggerImport">导入 Excel</el-button>
        <input ref="fileInputRef" type="file" accept=".xlsx,.xls" class="hidden" @change="onFileChange" />
        <el-button type="warning" :disabled="selectedRows.length === 0" @click="handleBatchEnable">批量启用</el-button>
        <el-button type="info" :disabled="selectedRows.length === 0" @click="handleBatchDisable">批量禁用</el-button>
        <el-button type="danger" :disabled="selectedRows.length === 0" @click="handleBatchDelete">批量删除</el-button>
        <el-button type="primary" @click="handleCreate">新增运营商</el-button>
      </div>
    </div>
    <el-card class="mb-4">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="名称">
          <el-input v-model="searchForm.name" placeholder="运营商名称" clearable />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="searchForm.mobile" placeholder="手机号" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    <el-card>
      <el-table :data="tableData" v-loading="loading" @selection-change="onSelectionChange">
        <el-table-column type="selection" width="48" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="名称" />
        <el-table-column prop="contactName" label="联系人" />
        <el-table-column prop="mobile" label="手机号" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
              {{ scope.row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" />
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑运营商' : '新增运营商'" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="名称" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="联系人">
          <el-input v-model="form.contactName" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.mobile" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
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
import { getOperatorsPage, getOperatorsList, createOperator, updateOperator, deleteOperator, batchDelete, batchSave, batchUpdateStatus } from '@/api/system'
import type { Operator } from '@/types'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const tableData = ref<Operator[]>([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchForm = ref<{ name?: string; mobile?: string; status?: number | undefined }>({ name: '', mobile: '', status: undefined })
const selectedRows = ref<Operator[]>([])
const fileInputRef = ref<HTMLInputElement>()

const dialogVisible = ref(false)
const isEdit = ref(false)
const form = ref<Partial<Operator>>({})

const loadData = async () => {
  loading.value = true
  try {
    const res = await getOperatorsPage({
      current: currentPage.value,
      size: pageSize.value,
      name: searchForm.value.name?.trim() || undefined,
      mobile: searchForm.value.mobile?.trim() || undefined,
      status: searchForm.value.status
    } as any)
    if (res.code === 200) {
      tableData.value = res.data.records
      total.value = res.data.total
    }
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadData()
}

const handleReset = () => {
  searchForm.value = { name: '', mobile: '', status: undefined }
  currentPage.value = 1
  loadData()
}

const onSelectionChange = (rows: Operator[]) => {
  selectedRows.value = rows
}

const handleCreate = () => {
  isEdit.value = false
  form.value = { status: 1 }
  dialogVisible.value = true
}

const handleEdit = (row: Operator) => {
  isEdit.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

const handleDelete = async (id: number) => {
  await deleteOperator(id)
  ElMessage.success('删除成功')
  loadData()
}

const handleBatchDelete = async () => {
  if (selectedRows.value.length === 0) return
  await batchDelete('/operators', selectedRows.value.map(r => r.id))
  ElMessage.success('批量删除成功')
  selectedRows.value = []
  loadData()
}

const handleBatchEnable = async () => {
  if (selectedRows.value.length === 0) return
  await batchUpdateStatus('/operators', selectedRows.value.map(r => r.id), 'status', 1)
  ElMessage.success('批量启用成功')
  loadData()
}

const handleBatchDisable = async () => {
  if (selectedRows.value.length === 0) return
  await batchUpdateStatus('/operators', selectedRows.value.map(r => r.id), 'status', 0)
  ElMessage.success('批量禁用成功')
  loadData()
}

const handleSubmit = async () => {
  try {
    if (isEdit.value) {
      await updateOperator(form.value)
    } else {
      await createOperator(form.value)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } catch (e) {}
}

const handleSizeChange = (val: number) => {
  pageSize.value = val
  loadData()
}

const handleCurrentChange = (val: number) => {
  currentPage.value = val
  loadData()
}

const handleExport = async () => {
  const res = await getOperatorsList()
  if (res.code === 200) {
    let rows = res.data
    const name = searchForm.value.name?.trim()
    const mobile = searchForm.value.mobile?.trim()
    const status = searchForm.value.status
    if (name) rows = rows.filter(x => x.name?.includes(name))
    if (mobile) rows = rows.filter(x => x.mobile?.includes(mobile))
    if (status !== undefined) rows = rows.filter(x => x.status === status)
    const ws = XLSX.utils.json_to_sheet(rows)
    const wb = XLSX.utils.book_new()
    XLSX.utils.book_append_sheet(wb, ws, 'Operators')
    const wbout = XLSX.write(wb, { bookType: 'xlsx', type: 'array' })
    saveAs(new Blob([wbout], { type: 'application/octet-stream' }), 'operators.xlsx')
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
    const list = XLSX.utils.sheet_to_json(ws || {}) as Array<Partial<Operator>>
    if (list.length === 0) {
      ElMessage.warning('文件中没有数据')
      return
    }
    const payloads: Partial<Operator>[] = []
    for (const item of list) {
      const payload: Partial<Operator> = {
        name: item.name || '',
        contactName: item.contactName || '',
        mobile: item.mobile || '',
        email: item.email || '',
        status: item.status ?? 1
      }
      payloads.push(payload)
    }
    if (payloads.length > 0) {
      await batchSave('/operators', payloads as any)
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
