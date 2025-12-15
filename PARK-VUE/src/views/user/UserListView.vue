<template>
  <div>
    <div class="flex justify-between items-center mb-4">
      <h2 class="text-2xl font-bold">用户列表</h2>
      <div class="space-x-2">
        <el-button type="success" @click="handleExport">导出 Excel</el-button>
        <el-button @click="triggerImport">导入 Excel</el-button>
        <input ref="fileInputRef" type="file" accept=".xlsx,.xls" class="hidden" @change="onFileChange" />
        <el-button type="warning" :disabled="selectedRows.length === 0" @click="handleBatchEnable">批量启用</el-button>
        <el-button type="info" :disabled="selectedRows.length === 0" @click="handleBatchDisable">批量禁用</el-button>
        <el-button type="danger" :disabled="selectedRows.length === 0" @click="handleBatchDelete">批量删除</el-button>
      </div>
    </div>
    <el-card class="mb-4">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="用户名" clearable />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="searchForm.mobile" placeholder="手机号" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="正常" :value="1" />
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
      <el-table :data="tableData" style="width: 100%" v-loading="loading" @selection-change="onSelectionChange">
        <el-table-column type="selection" width="48" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="mobile" label="手机号" />
        <el-table-column prop="nickname" label="昵称" />
        <el-table-column prop="balance" label="余额" />
        <el-table-column prop="score" label="信用分" />
        <el-table-column label="角色">
          <template #default="scope">
            <template v-if="Array.isArray(scope.row.roles) && scope.row.roles.length > 0">
              <el-tag v-for="r in scope.row.roles" :key="r.id" class="mr-1" type="info">
                {{ r.code }}
              </el-tag>
            </template>
            <template v-else>—</template>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
            <template #default="scope">
                <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
                    {{ scope.row.status === 1 ? '正常' : '禁用' }}
                </el-tag>
            </template>
        </el-table-column>
        <el-table-column prop="operatorId" label="所属运营商ID" width="140">
          <template #default="scope">
            <span>{{ scope.row.operatorId || '—' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="注册时间" />
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button size="small" type="primary" @click="openEdit(scope.row)">编辑</el-button>
            <el-dropdown trigger="click" class="ml-2">
              <el-button size="small">
                更多<el-icon class="el-icon--right"><arrow-down /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="openRoleDialog(scope.row)">分配角色</el-dropdown-item>
                  <el-dropdown-item @click="openBindOperatorDialog(scope.row)">绑定运营商</el-dropdown-item>
                  <el-dropdown-item v-if="scope.row.operatorId" @click="submitUnbindOperator(scope.row.id)">解绑运营商</el-dropdown-item>
                  <el-dropdown-item divided class="text-red-500" @click="confirmDelete(scope.row.id)">删除用户</el-dropdown-item>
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
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    <el-dialog v-model="editDialogVisible" title="编辑用户" width="600px">
      <el-form :model="editForm" label-width="100px">
        <el-form-item label="用户名">
          <el-input v-model="editForm.username" disabled />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editForm.mobile" />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="editForm.nickname" />
        </el-form-item>
        <el-form-item label="余额">
          <el-input-number v-model="editForm.balance" :precision="2" />
        </el-form-item>
        <el-form-item label="信用分">
          <el-input-number v-model="editForm.score" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="editForm.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEdit">确定</el-button>
      </template>
    </el-dialog>
    <el-dialog v-model="roleDialogVisible" title="分配角色" width="600px">
      <el-transfer
        v-model="selectedRoleIds"
        :data="roleOptions"
        filterable
        :props="{ key: 'key', label: 'label' }"
        :titles="['未分配', '已分配']"
      />
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRoleAssign">保存</el-button>
      </template>
    </el-dialog>
    <el-dialog v-model="bindOperatorDialogVisible" title="绑定运营商" width="520px">
      <el-form label-width="120px">
        <el-form-item label="选择运营商">
          <el-select v-model="selectedOperatorId" placeholder="请选择运营商" filterable style="width: 320px">
            <el-option v-for="op in operatorOptions" :key="op.id" :label="op.name" :value="op.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="bindOperatorDialogVisible = false">取消</el-button>
        <el-button type="primary" :disabled="!selectedOperatorId" @click="submitBindOperator">绑定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getUsers, getUsersList, updateUser, deleteUser, register } from '@/api/user'
import { getRolesList, getUserRoleIds, assignRolesToUser, batchDelete, batchUpdateStatus, getOperatorsList, assignOperatorToUser, unbindOperatorFromUser } from '@/api/system'
import type { User, Role } from '@/types'
import * as XLSX from 'xlsx'
import { saveAs } from 'file-saver'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown } from '@element-plus/icons-vue'

const loading = ref(false)
const tableData = ref<User[]>([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchForm = ref<{ username?: string; mobile?: string; status?: number | undefined }>({ username: '', mobile: '', status: undefined })
const selectedRows = ref<User[]>([])
const fileInputRef = ref<HTMLInputElement>()

const loadData = async () => {
  loading.value = true
  try {
    const res = await getUsers({
      current: currentPage.value,
      size: pageSize.value,
      username: searchForm.value.username?.trim() || undefined,
      mobile: searchForm.value.mobile?.trim() || undefined,
      status: searchForm.value.status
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
  searchForm.value = { username: '', mobile: '', status: undefined }
  currentPage.value = 1
  loadData()
}

const onSelectionChange = (rows: User[]) => {
  selectedRows.value = rows
}

const handleSizeChange = (val: number) => {
  pageSize.value = val
  loadData()
}

const handleCurrentChange = (val: number) => {
  currentPage.value = val
  loadData()
}

const handleEnable = async (row: User) => {
  await updateUser({ id: row.id, status: 1 })
  ElMessage.success('已启用')
  loadData()
}

const handleDisable = async (row: User) => {
  await updateUser({ id: row.id, status: 0 })
  ElMessage.success('已禁用')
  loadData()
}

const handleDelete = async (id: number) => {
  await deleteUser(id)
  ElMessage.success('删除成功')
  loadData()
}

const handleBatchDelete = async () => {
  if (selectedRows.value.length === 0) return
  await batchDelete('/users', selectedRows.value.map(r => r.id))
  ElMessage.success('批量删除成功')
  selectedRows.value = []
  loadData()
}

const confirmDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定删除该用户吗？此操作不可恢复', '警告', { type: 'warning' })
    await handleDelete(id)
  } catch (_) {}
}

const handleBatchEnable = async () => {
  if (selectedRows.value.length === 0) return
  await batchUpdateStatus('/users', selectedRows.value.map(r => r.id), 'status', 1)
  ElMessage.success('批量启用成功')
  loadData()
}

const handleBatchDisable = async () => {
  if (selectedRows.value.length === 0) return
  await batchUpdateStatus('/users', selectedRows.value.map(r => r.id), 'status', 0)
  ElMessage.success('批量禁用成功')
  loadData()
}

const handleExport = async () => {
  const res = await getUsersList()
  if (res.code === 200) {
    let rows = res.data
    const username = searchForm.value.username?.trim()
    const mobile = searchForm.value.mobile?.trim()
    const status = searchForm.value.status
    if (username) rows = rows.filter(x => x.username?.includes(username))
    if (mobile) rows = rows.filter(x => x.mobile?.includes(mobile))
    if (status !== undefined) rows = rows.filter(x => x.status === status)
    const ws = XLSX.utils.json_to_sheet(rows)
    const wb = XLSX.utils.book_new()
    XLSX.utils.book_append_sheet(wb, ws, 'Users')
    const wbout = XLSX.write(wb, { bookType: 'xlsx', type: 'array' })
    saveAs(new Blob([wbout], { type: 'application/octet-stream' }), 'users.xlsx')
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
    const list = XLSX.utils.sheet_to_json(ws || {}) as Array<Partial<User>>
    if (list.length === 0) {
      ElMessage.warning('文件中没有数据')
      return
    }
    for (const item of list) {
      const payload: any = {
        username: item.username || '',
        password: item.password || '',
        mobile: item.mobile || '',
        nickname: item.nickname || '',
        registrationCode: item.registrationCode || undefined
      }
      if (!payload.username || !payload.password) {
        continue
      }
      try {
        // 批量导入走注册接口以创建新用户
        // 状态字段导入后续通过批量启用/禁用处理
        await register(payload)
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

// 编辑弹窗
const editDialogVisible = ref(false)
const editForm = ref<Partial<User>>({})
const roleDialogVisible = ref(false)
const currentUserId = ref<number | null>(null)
const allRoles = ref<Role[]>([])
const roleOptions = ref<Array<{ key: number; label: string }>>([])
const selectedRoleIds = ref<number[]>([])
const openEdit = (row: User) => {
  editForm.value = {
    id: row.id,
    username: row.username,
    mobile: row.mobile,
    nickname: row.nickname,
    balance: row.balance,
    score: row.score,
    status: row.status
  }
  editDialogVisible.value = true
}
const submitEdit = async () => {
  await updateUser(editForm.value)
  ElMessage.success('保存成功')
  editDialogVisible.value = false
  loadData()
}

const openRoleDialog = async (row: User) => {
  currentUserId.value = row.id
  const res = await getRolesList()
  if (res.code === 200) {
    allRoles.value = res.data
    roleOptions.value = allRoles.value.map(r => ({ key: r.id, label: `${r.code} (${r.name || ''})` }))
  } else {
    allRoles.value = []
    roleOptions.value = []
  }
  const sel = await getUserRoleIds(row.id)
  if (sel.code === 200) {
    selectedRoleIds.value = sel.data || []
  } else {
    selectedRoleIds.value = []
  }
  roleDialogVisible.value = true
}

const submitRoleAssign = async () => {
  if (!currentUserId.value) return
  await assignRolesToUser(currentUserId.value, selectedRoleIds.value)
  ElMessage.success('角色已更新')
  roleDialogVisible.value = false
}

const bindOperatorDialogVisible = ref(false)
const operatorOptions = ref<any[]>([])
const selectedOperatorId = ref<number | null>(null)
const openBindOperatorDialog = async (row: User) => {
  // Check if user has operator role
  const isOperator = row.roles?.some(r => r.code === 'operator')
  if (!isOperator) {
    ElMessage.warning('该角色无法绑定')
    return
  }

  currentUserId.value = row.id
  selectedOperatorId.value = null
  const res = await getOperatorsList()
  if (res.code === 200) {
    operatorOptions.value = res.data || []
  } else {
    operatorOptions.value = []
  }
  bindOperatorDialogVisible.value = true
}
const submitBindOperator = async () => {
  if (!currentUserId.value || !selectedOperatorId.value) return
  await assignOperatorToUser(currentUserId.value, selectedOperatorId.value)
  ElMessage.success('绑定运营商成功')
  bindOperatorDialogVisible.value = false
  loadData()
}
const submitUnbindOperator = async (userId: number) => {
  await unbindOperatorFromUser(userId)
  ElMessage.success('已解绑运营商')
  loadData()
}
</script>
