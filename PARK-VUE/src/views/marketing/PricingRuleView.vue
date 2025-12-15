<template>
  <div>
    <div class="flex justify-between items-center mb-4">
      <h2 class="text-2xl font-bold">计费规则明细</h2>
      <div class="space-x-2">
        <el-button type="success" @click="handleExport">导出 Excel</el-button>
        <el-button @click="triggerImport">导入 Excel</el-button>
        <input ref="fileInputRef" type="file" accept=".xlsx,.xls" class="hidden" @change="onFileChange" />
        <el-button type="danger" :disabled="selectedRows.length === 0" @click="handleBatchDelete">批量删除</el-button>
        <el-button type="primary" @click="handleCreate">新增明细</el-button>
      </div>
    </div>
    <el-card class="mb-4">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="规则ID" v-if="!props.ruleId">
          <el-input v-model="searchForm.ruleId" placeholder="规则ID" clearable />
        </el-form-item>
        <el-form-item label="日期类型">
          <el-select v-model="searchForm.dayType" placeholder="日期类型" clearable>
            <el-option label="全部" value="all" />
            <el-option label="工作日" value="workday" />
            <el-option label="周末" value="weekend" />
            <el-option label="节假日" value="holiday" />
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
        <el-table-column prop="ruleId" label="规则ID" />
        <el-table-column prop="dayType" label="日期类型" />
        <el-table-column label="开始时段">
          <template #default="scope">
            {{ typeof scope.row.startHour === 'string' ? scope.row.startHour : `${String(scope.row.startHour.hour).padStart(2,'0')}:${String(scope.row.startHour.minute).padStart(2,'0')}:${String(scope.row.startHour.second).padStart(2,'0')}` }}
          </template>
        </el-table-column>
        <el-table-column label="结束时段">
          <template #default="scope">
            {{ typeof scope.row.endHour === 'string' ? scope.row.endHour : `${String(scope.row.endHour.hour).padStart(2,'0')}:${String(scope.row.endHour.minute).padStart(2,'0')}:${String(scope.row.endHour.second).padStart(2,'0')}` }}
          </template>
        </el-table-column>
        <el-table-column prop="priceMultiplier" label="价格倍率" />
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
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑明细' : '新增明细'" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="规则ID" required>
          <el-input-number v-model="form.ruleId" :disabled="!!props.ruleId" />
        </el-form-item>
        <el-form-item label="日期类型" required>
          <el-select v-model="form.dayType">
            <el-option label="全部" value="all" />
            <el-option label="工作日" value="workday" />
            <el-option label="周末" value="weekend" />
            <el-option label="节假日" value="holiday" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时段" required>
          <el-time-picker v-model="form.startHour" placeholder="选择时间" format="HH:mm:ss" value-format="HH:mm:ss" />
        </el-form-item>
        <el-form-item label="结束时段" required>
          <el-time-picker v-model="form.endHour" placeholder="选择时间" format="HH:mm:ss" value-format="HH:mm:ss" />
        </el-form-item>
        <el-form-item label="价格倍率" required>
          <el-input-number v-model="form.priceMultiplier" :precision="2" :step="0.1" />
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
import { ref, onMounted, watch } from 'vue'
import * as XLSX from 'xlsx'
import { saveAs } from 'file-saver'
import { getPricingRuleItemsPage, createPricingRuleItem, updatePricingRuleItem, deletePricingRuleItem } from '@/api/marketing'
import type { PricingRuleItem } from '@/types'
import { ElMessage } from 'element-plus'

const props = defineProps<{
  ruleId?: number
}>()

const loading = ref(false)
const tableData = ref<PricingRuleItem[]>([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = ref<Partial<PricingRuleItem>>({})
const selectedRows = ref<PricingRuleItem[]>([])
const fileInputRef = ref<HTMLInputElement | null>(null)
const searchForm = ref<{ ruleId?: number | string; dayType?: string }>({})

// ... existing helper functions ...
const formatTime = (t: any) => {
  if (!t) return ''
  if (typeof t === 'string') return t
  const hh = String(t.hour ?? 0).padStart(2, '0')
  const mm = String(t.minute ?? 0).padStart(2, '0')
  const ss = String(t.second ?? 0).padStart(2, '0')
  return `${hh}:${mm}:${ss}`
}

const toTimeObj = (s: string) => {
  const [hh, mm, ss] = s.split(':').map((v) => parseInt(v, 10))
  return { hour: hh || 0, minute: mm || 0, second: ss || 0, nano: 0 }
}

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { current: 1, size: 100 }
    // Use prop ruleId if available, otherwise searchForm
    const rId = props.ruleId || searchForm.value.ruleId
    if (rId) params.ruleId = Number(rId)
    
    if (searchForm.value.dayType) params.dayType = searchForm.value.dayType
    const res = await getPricingRuleItemsPage(params)
    if (res.code === 200) {
      tableData.value = res.data.records
    }
  } finally {
    loading.value = false
  }
}

watch(() => props.ruleId, (newVal) => {
  if (newVal) {
    searchForm.value.ruleId = newVal
    loadData()
  }
}, { immediate: true })

const resetSearch = () => {
  searchForm.value = {}
  if (props.ruleId) searchForm.value.ruleId = props.ruleId
  loadData()
}

const onSelectionChange = (rows: PricingRuleItem[]) => {
  selectedRows.value = rows
}
const handleCreate = () => {
  isEdit.value = false
  form.value = { 
    dayType: 'all', 
    startHour: '00:00:00', 
    endHour: '23:59:59', 
    priceMultiplier: 1,
    ruleId: props.ruleId // Pre-fill ruleId
  }
  dialogVisible.value = true
}

const handleEdit = (row: PricingRuleItem) => {
  isEdit.value = true
  form.value = {
    id: row.id,
    ruleId: row.ruleId,
    dayType: row.dayType,
    startHour: formatTime(row.startHour),
    endHour: formatTime(row.endHour),
    priceMultiplier: row.priceMultiplier
  }
  dialogVisible.value = true
}

const handleDelete = async (id: number) => {
  await deletePricingRuleItem(id)
  ElMessage.success('删除成功')
  loadData()
}

const handleSubmit = async () => {
  const payload: any = { ...form.value }
  if (typeof payload.startHour === 'string') payload.startHour = toTimeObj(payload.startHour)
  if (typeof payload.endHour === 'string') payload.endHour = toTimeObj(payload.endHour)
  try {
    if (isEdit.value) {
      await updatePricingRuleItem(payload)
    } else {
      await createPricingRuleItem(payload)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } catch (e) {}
}

const handleBatchDelete = async () => {
  for (const row of selectedRows.value) {
    try {
      await deletePricingRuleItem(row.id)
    } catch (e) {}
  }
  ElMessage.success('删除成功')
  loadData()
}

const handleExport = () => {
  const data = tableData.value.map((x) => ({
    ID: x.id,
    规则ID: x.ruleId,
    日期类型: x.dayType,
    开始时段: formatTime(x.startHour),
    结束时段: formatTime(x.endHour),
    价格倍率: x.priceMultiplier
  }))
  const ws = XLSX.utils.json_to_sheet(data)
  const wb = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(wb, ws, 'PricingRuleItems')
  const wbout = XLSX.write(wb, { bookType: 'xlsx', type: 'array' })
  saveAs(new Blob([wbout], { type: 'application/octet-stream' }), 'pricing-rule-items.xlsx')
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
    const list = XLSX.utils.sheet_to_json(ws || {}) as Array<Partial<PricingRuleItem>>
    if (list.length === 0) {
      ElMessage.warning('文件中没有数据')
      return
    }
    for (const item of list) {
      const payload: Partial<PricingRuleItem> = {
        ruleId: typeof item.ruleId === 'number' ? item.ruleId : Number(item.ruleId || 0),
        dayType: (item.dayType as any) || 'all',
        startHour: typeof item.startHour === 'string' ? item.startHour : formatTime(item.startHour),
        endHour: typeof item.endHour === 'string' ? item.endHour : formatTime(item.endHour),
        priceMultiplier: typeof item.priceMultiplier === 'number' ? item.priceMultiplier : Number(item.priceMultiplier || 1)
      }
      try {
        await createPricingRuleItem(payload)
      } catch (e) {}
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
