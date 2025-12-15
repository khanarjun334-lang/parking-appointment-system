<template>
  <div>
    <div class="flex justify-between items-center mb-4">
      <h2 class="text-2xl font-bold">权限管理</h2>
      <div class="space-x-2">
        <el-button type="success" @click="handleExport">导出 Excel</el-button>
        <el-button @click="triggerImport">导入 Excel</el-button>
        <input ref="fileInputRef" type="file" accept=".xlsx,.xls" class="hidden" @change="onFileChange" />
        <el-button type="danger" :disabled="selectedRows.length === 0" @click="handleBatchDelete">批量删除</el-button>
        <el-button type="primary" @click="handleCreate">新增权限</el-button>
      </div>
    </div>
    <el-card class="mb-4">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="路径/编码">
          <el-input v-model="searchForm.code" placeholder="接口路径或权限编码" clearable />
        </el-form-item>
        <el-form-item label="名称">
          <el-input v-model="searchForm.name" placeholder="权限名称" clearable />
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
        <el-table-column prop="code" label="权限编码(接口路径)" />
        <el-table-column prop="name" label="权限名称" />
        <el-table-column prop="description" label="描述" />
        <el-table-column prop="createdAt" label="创建时间" />
        <el-table-column label="操作" width="180">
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑权限' : '新增权限'">
      <el-form :model="form" ref="formRef" label-width="100px">
        <el-form-item label="编码(路径)" prop="code" required>
          <el-input v-model="form.code" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="名称" prop="name" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" />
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
import { getPermissionsPage, getPermissionsList, createPermission, updatePermission, deletePermission, batchDelete, batchSave } from '@/api/system'
import type { Permission } from '@/types'
import { ElMessage } from 'element-plus'
import * as XLSX from 'xlsx'
import { saveAs } from 'file-saver'

const loading = ref(false)
const tableData = ref<Permission[]>([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchForm = ref<{ code?: string; name?: string }>({ code: '', name: '' })
const fileInputRef = ref<HTMLInputElement>()
const selectedRows = ref<Permission[]>([])

const onSelectionChange = (rows: Permission[]) => {
  selectedRows.value = rows
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getPermissionsPage({
      current: currentPage.value,
      size: pageSize.value,
      code: searchForm.value.code?.trim() || undefined,
      name: searchForm.value.name?.trim() || undefined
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
  searchForm.value = { code: '', name: '' }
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

const dialogVisible = ref(false)
const isEdit = ref(false)
const form = ref<Partial<Permission>>({})

const handleCreate = () => {
  isEdit.value = false
  form.value = {}
  dialogVisible.value = true
}

const handleEdit = (row: Permission) => {
  isEdit.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!form.value.code || !form.value.name) {
    ElMessage.warning('请填写编码与名称')
    return
  }
  if (isEdit.value) {
    await updatePermission(form.value)
  } else {
    await createPermission(form.value)
  }
  ElMessage.success('保存成功')
  dialogVisible.value = false
  loadData()
}

const handleDelete = async (id: number) => {
  await deletePermission(id)
  ElMessage.success('删除成功')
  loadData()
}

const handleBatchDelete = async () => {
  if (selectedRows.value.length === 0) return
  await batchDelete('/permissions', selectedRows.value.map(r => r.id))
  ElMessage.success('批量删除成功')
  selectedRows.value = []
  loadData()
}

const handleExport = async () => {
  const res = await getPermissionsList()
  if (res.code === 200) {
    let rows = res.data
    const code = searchForm.value.code?.trim()
    const name = searchForm.value.name?.trim()
    if (code) rows = rows.filter(x => x.code?.includes(code))
    if (name) rows = rows.filter(x => x.name?.includes(name))
    const ws = XLSX.utils.json_to_sheet(rows)
    const wb = XLSX.utils.book_new()
    XLSX.utils.book_append_sheet(wb, ws, 'Permissions')
    const wbout = XLSX.write(wb, { bookType: 'xlsx', type: 'array' })
    saveAs(new Blob([wbout], { type: 'application/octet-stream' }), 'permissions.xlsx')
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
    const list = XLSX.utils.sheet_to_json(ws || {}) as Array<Partial<Permission>>
    if (list.length === 0) {
      ElMessage.warning('文件中没有数据')
      return
    }
    const payloads: any[] = []
    for (const item of list) {
      const p: any = {
        code: item.code || '',
        name: item.name || '',
        description: item.description || ''
      }
      if (!p.code || !p.name) continue
      payloads.push(p)
    }
    if (payloads.length > 0) {
      await batchSave('/permissions', payloads)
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
