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
        <el-form-item label="作用域">
          <el-select v-model="searchForm.scope" placeholder="作用域" clearable>
            <el-option label="平台级" value="platform" />
            <el-option label="运营商级" value="operator" />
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
        <el-table-column prop="type" label="类型" width="80">
          <template #default="scope">
            <el-tag :type="scope.row.type === 'amount' ? 'success' : 'warning'">
              {{ scope.row.type === 'amount' ? '满减' : '折扣' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="value" label="面额/折扣" width="100">
          <template #default="scope">
            {{ scope.row.type === 'amount' ? `¥${scope.row.value}` : `${scope.row.value}折` }}
          </template>
        </el-table-column>
        <el-table-column prop="minSpend" label="最低消费" width="100">
          <template #default="scope">
            ¥{{ scope.row.minSpend }}
          </template>
        </el-table-column>
        <el-table-column prop="scope" label="作用域" width="140">
          <template #default="scope">
            <el-tag :type="scope.row.scope === 'platform' ? 'primary' : 'info'">
              {{ scope.row.scope === 'platform' ? '平台级' : '运营商级' }}
            </el-tag>
            <div v-if="scope.row.scope === 'operator' && scope.row.operatorId" class="text-xs text-gray-400">
              {{ operators.find(o => o.id === scope.row.operatorId)?.name || `#${scope.row.operatorId}` }}
            </div>
          </template>
        </el-table-column>
        <el-table-column label="领取进度" width="120">
          <template #default="scope">
            <span v-if="scope.row.totalCount === -1">无限量</span>
            <span v-else>{{ scope.row.claimedCount || 0 }}/{{ scope.row.totalCount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="160" />
        <el-table-column prop="endTime" label="结束时间" width="160" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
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
          <span class="ml-2 text-gray-500">{{ form.type === 'amount' ? '元' : '折（如9表示9折）' }}</span>
        </el-form-item>
        <el-form-item label="最低消费">
          <el-input-number v-model="form.minSpend" :precision="2" />
          <span class="ml-2 text-gray-500">元</span>
        </el-form-item>
        <el-form-item label="作用域" required>
          <el-select v-model="form.scope" :disabled="isOperator" style="width: 100%">
            <el-option label="平台级（全平台通用）" value="platform" />
            <el-option label="运营商级（指定停车场）" value="operator" />
          </el-select>
        </el-form-item>
        <el-form-item label="绑定运营商" v-if="form.scope === 'operator'" required>
          <el-select v-model="form.operatorId" placeholder="选择运营商" :disabled="isOperator" style="width: 100%">
            <el-option v-for="op in operators" :key="op.id" :label="op.name" :value="op.id" />
          </el-select>
          <div class="text-xs text-gray-400 mt-1">运营商级优惠券仅在该运营商的停车场可用</div>
        </el-form-item>
        <el-form-item label="开始时间" required>
          <el-date-picker v-model="form.startTime" type="datetime" format="YYYY-MM-DD HH:mm:ss" value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>
        <el-form-item label="结束时间" required>
          <el-date-picker v-model="form.endTime" type="datetime" format="YYYY-MM-DD HH:mm:ss" value-format="YYYY-MM-DD HH:mm:ss" />
        </el-form-item>
        <el-form-item label="发放总量">
          <el-input-number v-model="form.totalCount" :min="-1" />
          <span class="ml-2 text-gray-500">-1表示无限量</span>
        </el-form-item>
        <el-form-item label="已领取数量">
          <el-input-number v-model="form.claimedCount" :min="0" />
          <span class="ml-2 text-gray-500">可手动调整领取进度</span>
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
import { ref, onMounted, computed, watch } from 'vue'
import * as XLSX from 'xlsx'
import { saveAs } from 'file-saver'
import { getCouponsPage, createCoupon, updateCoupon, deleteCoupon } from '@/api/marketing'
import { getOperatorsList } from '@/api/system'
import { getParkingLotsPage } from '@/api/parking'
import type { Coupon, Operator, ParkingLot } from '@/types'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const isOperator = computed(() => userStore.hasRole('operator'))
const loading = ref(false)
const tableData = ref<Coupon[]>([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const selectedRows = ref<Coupon[]>([])
const fileInputRef = ref<HTMLInputElement | null>(null)
const searchForm = ref<{ name?: string; type?: string; status?: number; scope?: string }>({})
const operators = ref<Operator[]>([])
const parkingLots = ref<ParkingLot[]>([])

const dialogVisible = ref(false)
const isEdit = ref(false)
const form = ref<Partial<Coupon>>({})

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { current: currentPage.value, size: pageSize.value }
    if (searchForm.value.name) params.name = searchForm.value.name
    if (searchForm.value.type) params.type = searchForm.value.type
    if (searchForm.value.scope) params.scope = searchForm.value.scope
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
  // 运营商只能创建运营商级优惠券
  form.value = { 
    type: 'amount', 
    status: 1, 
    scope: isOperator.value ? 'operator' : 'platform',
    claimedCount: 0
  }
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
    类型: x.type === 'amount' ? '满减' : '折扣',
    面额折扣: x.value,
    最低消费: x.minSpend,
    作用域: x.scope === 'platform' ? '平台级' : '运营商级',
    运营商ID: x.operatorId || '',
    开始时间: x.startTime,
    结束时间: x.endTime,
    发放总量: x.totalCount,
    已领取: x.claimedCount || 0,
    状态: x.status === 1 ? '启用' : '停用'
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
    const list = XLSX.utils.sheet_to_json(ws || {}) as Array<any>
    if (list.length === 0) {
      ElMessage.warning('文件中没有数据')
      return
    }
    for (const item of list) {
      const typeVal = item['类型'] || item.type
      const scopeVal = item['作用域'] || item.scope
      const payload: Partial<Coupon> = {
        name: item['名称'] || item.name || '',
        type: (typeVal === '折扣' || typeVal === 'percent') ? 'percent' : 'amount',
        value: typeof item['面额折扣'] === 'number' ? item['面额折扣'] : Number(item.value || 0),
        minSpend: typeof item['最低消费'] === 'number' ? item['最低消费'] : Number(item.minSpend || 0),
        scope: (scopeVal === '运营商级' || scopeVal === 'operator') ? 'operator' : 'platform',
        operatorId: item['运营商ID'] || item.operatorId || undefined,
        startTime: item['开始时间'] || item.startTime || '',
        endTime: item['结束时间'] || item.endTime || '',
        totalCount: typeof item['发放总量'] === 'number' ? item['发放总量'] : Number(item.totalCount || 0),
        claimedCount: typeof item['已领取'] === 'number' ? item['已领取'] : Number(item.claimedCount || 0),
        status: (item['状态'] === '启用' || item.status === 1) ? 1 : 0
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

const loadOperators = async () => {
  try {
    const res = await getOperatorsList()
    if (res.code === 200) {
      operators.value = res.data
    }
  } catch (e) {}
}

const loadParkingLots = async (operatorId?: number) => {
  try {
    const res = await getParkingLotsPage({ current: 1, size: 200 })
    if (res.code === 200) {
      let lots = res.data.records
      if (operatorId) {
        lots = lots.filter(l => l.operatorId === operatorId)
      }
      parkingLots.value = lots
    }
  } catch (e) {}
}

// 监听scope变化，重置operatorId
watch(() => form.value.scope, (newScope) => {
  if (newScope === 'platform') {
    form.value.operatorId = undefined
  }
})

onMounted(async () => {
  await loadOperators()
  await loadParkingLots()
  await loadData()
})
</script>
