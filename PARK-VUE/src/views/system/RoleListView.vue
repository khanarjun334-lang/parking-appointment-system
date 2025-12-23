<template>
  <div>
    <div class="flex justify-between items-center mb-4">
      <h2 class="text-2xl font-bold">角色管理</h2>
      <div class="space-x-2">
        <el-button type="success" @click="handleExport">导出 Excel</el-button>
        <el-button @click="triggerImport">导入 Excel</el-button>
        <input ref="fileInputRef" type="file" accept=".xlsx,.xls" class="hidden" @change="onFileChange" />
        <el-button type="danger" :disabled="selectedRows.length === 0" @click="handleBatchDelete">批量删除</el-button>
        <el-button type="primary" @click="handleCreate">新增角色</el-button>
      </div>
    </div>
    <el-card class="mb-4">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="编码">
          <el-input v-model="searchForm.code" placeholder="角色编码" clearable />
        </el-form-item>
        <el-form-item label="名称">
          <el-input v-model="searchForm.name" placeholder="角色名称" clearable />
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
        <el-table-column prop="code" label="角色编码" />
        <el-table-column prop="name" label="角色名称" />
        <el-table-column prop="description" label="描述" />
        <el-table-column label="权限组" width="300">
          <template #default="scope">
            <template v-if="Array.isArray(scope.row.permissionGroups) && scope.row.permissionGroups.length > 0">
              <div class="flex flex-wrap gap-1 max-h-24 overflow-y-auto">
                <el-tag v-for="g in scope.row.permissionGroups" :key="g" size="small" class="!m-0">
                  {{ g }}
                </el-tag>
              </div>
            </template>
            <template v-else>—</template>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" />
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <el-button size="small" type="primary" @click="handleEdit(scope.row)">编辑</el-button>
            <el-dropdown trigger="click" class="ml-2">
              <el-button size="small">
                更多<el-icon class="el-icon--right"><arrow-down /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="openPermDialog(scope.row)">分配权限</el-dropdown-item>
                  <el-dropdown-item divided class="text-red-500" @click="confirmDelete(scope.row.id)">删除角色</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑角色' : '新增角色'">
      <el-form :model="form" ref="formRef" label-width="80px">
        <el-form-item label="编码" prop="code" required>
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
    <el-dialog v-model="permDialogVisible" title="分配权限" width="800px">
      <div class="mb-2 text-gray-500">选择该角色可用的权限</div>
      <el-transfer
        v-model="selectedPermissionIds"
        :data="permissionOptions"
        filterable
        :props="{ key: 'key', label: 'label' }"
        :titles="['未分配', '已分配']"
      />
      <template #footer>
        <el-button @click="permDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPermAssign">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getRolesPage, getRolesList, createRole, updateRole, deleteRole, getPermissionsList, getRolePermissionIds, assignPermissionsToRole, batchDelete, batchSave } from '@/api/system'
import type { Role, Permission } from '@/types'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'
import * as XLSX from 'xlsx'
import { saveAs } from 'file-saver'

const loading = ref(false)
const tableData = ref<Role[]>([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const searchForm = ref<{ code?: string; name?: string }>({ code: '', name: '' })
const selectedRows = ref<Role[]>([])
const fileInputRef = ref<HTMLInputElement>()

const dialogVisible = ref(false)
const isEdit = ref(false)
const form = ref<Partial<Role>>({})
const permDialogVisible = ref(false)
const currentRoleId = ref<number | null>(null)
const permissionList = ref<Permission[]>([])
const permissionOptions = ref<Array<{ key: number; label: string }>>([])
const selectedPermissionIds = ref<number[]>([])

const loadData = async () => {
  loading.value = true
  try {
    const res = await getRolesPage({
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

const onSelectionChange = (rows: Role[]) => {
  selectedRows.value = rows
}

const handleCreate = () => {
  isEdit.value = false
  form.value = {}
  dialogVisible.value = true
}

const handleEdit = (row: Role) => {
  isEdit.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

const handleDelete = async (id: number) => {
  await deleteRole(id)
  ElMessage.success('删除成功')
  loadData()
}

const handleSubmit = async () => {
  try {
    if (isEdit.value) {
      await updateRole(form.value)
    } else {
      await createRole(form.value)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } catch (e) {
    console.error(e)
  }
}

const confirmDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定删除该角色吗？', '警告', { type: 'warning' })
    await handleDelete(id)
  } catch (_) {}
}

const handleBatchDelete = async () => {
  if (selectedRows.value.length === 0) return
  await batchDelete('/roles', selectedRows.value.map(r => r.id))
  ElMessage.success('批量删除成功')
  selectedRows.value = []
  loadData()
}

const handleExport = async () => {
  try {
    const res = await getRolesList()
    if (res.code === 200) {
      let rows = res.data
      const code = searchForm.value.code?.trim()
      const name = searchForm.value.name?.trim()
      if (code) {
        rows = rows.filter(r => r.code?.includes(code))
      }
      if (name) {
        rows = rows.filter(r => r.name?.includes(name))
      }
      const ws = XLSX.utils.json_to_sheet(rows)
      const wb = XLSX.utils.book_new()
      XLSX.utils.book_append_sheet(wb, ws, 'Roles')
      const wbout = XLSX.write(wb, { bookType: 'xlsx', type: 'array' })
      saveAs(new Blob([wbout], { type: 'application/octet-stream' }), 'roles.xlsx')
    }
  } catch (e) {
    console.error(e)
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
    const list = XLSX.utils.sheet_to_json(ws || {}) as Array<{ code?: string; name?: string; description?: string }>
    if (list.length === 0) {
      ElMessage.warning('文件中没有数据')
      return
    }
    const payloads: Partial<Role>[] = []
    for (const item of list) {
      const payload: Partial<Role> = {
        code: item.code || '',
        name: item.name || '',
        description: item.description || ''
      }
      payloads.push(payload)
    }
    if (payloads.length > 0) {
      await batchSave('/roles', payloads as any)
    }
    ElMessage.success('导入完成')
    ;(e.target as HTMLInputElement).value = ''
    loadData()
  } catch (err) {
    console.error(err)
    ElMessage.error('导入失败')
  }
}

const openPermDialog = async (row: Role) => {
  currentRoleId.value = row.id
  const allRes = await getPermissionsList()
  if (allRes.code === 200) {
    permissionList.value = allRes.data
    permissionOptions.value = permissionList.value.map(p => ({ key: p.id, label: `${p.code} (${p.name || ''})` }))
  } else {
    permissionList.value = []
    permissionOptions.value = []
  }
  const selRes = await getRolePermissionIds(row.id)
  if (selRes.code === 200) {
    selectedPermissionIds.value = selRes.data || []
  } else {
    selectedPermissionIds.value = []
  }
  permDialogVisible.value = true
}

const submitPermAssign = async () => {
  if (!currentRoleId.value) return
  await assignPermissionsToRole(currentRoleId.value, selectedPermissionIds.value)
  ElMessage.success('权限已更新')
  permDialogVisible.value = false
}

onMounted(loadData)
</script>

<style scoped>
/* 权限分配穿梭框样式优化 */
:deep(.el-transfer-panel) {
  width: 280px;
}

:deep(.el-transfer-panel__list) {
  height: 350px;
}

:deep(.el-transfer-panel__item) {
  white-space: normal;
  word-break: break-word;
  line-height: 1.4;
  padding: 8px 15px;
}
</style>
