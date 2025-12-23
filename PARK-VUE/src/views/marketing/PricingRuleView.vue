<template>
  <div>
    <div class="flex justify-between items-center mb-4">
      <h2 class="text-2xl font-bold">计费规则管理</h2>
      <div class="space-x-2">
        <el-button type="success" @click="handleExport">导出 Excel</el-button>
        <el-button @click="triggerImport">导入 Excel</el-button>
        <input ref="fileInputRef" type="file" accept=".xlsx,.xls" class="hidden" @change="onFileChange" />
        <el-button type="danger" :disabled="selectedRows.length === 0" @click="handleBatchDelete">批量删除</el-button>
        <el-button type="primary" @click="handleCreateRule">新增规则</el-button>
      </div>
    </div>

    <!-- 搜索筛选 -->
    <el-card class="mb-4">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="停车场">
          <el-select v-model="searchForm.lotId" placeholder="全部" clearable style="width: 200px">
            <el-option v-for="lot in parkingLots" :key="lot.id" :label="lot.name" :value="lot.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="计费类型">
          <el-select v-model="searchForm.ruleType" placeholder="全部" clearable style="width: 120px">
            <el-option label="按时计费" value="hourly" />
            <el-option label="按次计费" value="flat" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadRules">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 规则列表 -->
    <el-card>
      <el-table :data="rulesData" v-loading="loading" @selection-change="onSelectionChange">
        <el-table-column type="selection" width="48" />
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="lotName" label="停车场" min-width="180">
          <template #default="{ row }">
            <span>{{ row.lotName || `停车场#${row.lotId}` }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="规则名称" min-width="150" />
        <el-table-column prop="ruleType" label="计费类型" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="row.ruleType === 'hourly' ? 'primary' : 'success'">
              {{ row.ruleType === 'hourly' ? '按时计费' : '按次计费' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="basePrice" label="基础价格" width="120">
          <template #default="{ row }">
            ¥{{ row.basePrice }}/{{ formatDuration(row.baseMinutes) }}
          </template>
        </el-table-column>
        <el-table-column prop="unitPrice" label="超时价格" width="120">
          <template #default="{ row }">
            ¥{{ row.unitPrice }}/{{ formatDuration(row.unitMinutes) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" link type="primary" @click="handleEditRule(row)">编辑</el-button>
            <el-button size="small" link type="primary" @click="handleManageItems(row)">时段明细</el-button>
            <el-popconfirm title="确定删除吗？" @confirm="handleDeleteRule(row.id)">
              <template #reference>
                <el-button size="small" link type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑规则弹窗 -->
    <el-dialog v-model="ruleDialogVisible" :title="isEditRule ? '编辑规则' : '新增规则'" width="500px">
      <el-form :model="ruleForm" label-width="100px">
        <el-form-item label="停车场" required>
          <el-select v-model="ruleForm.lotId" placeholder="选择停车场" filterable style="width: 100%">
            <el-option v-for="lot in parkingLots" :key="lot.id" :label="lot.name" :value="lot.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="规则名称" required>
          <el-input v-model="ruleForm.name" placeholder="如：平日标准计费" />
        </el-form-item>
        <el-form-item label="计费类型" required>
          <el-select v-model="ruleForm.ruleType" style="width: 100%">
            <el-option label="按时计费" value="hourly" />
            <el-option label="按次计费" value="flat" />
          </el-select>
        </el-form-item>
        <el-form-item label="基础价格" required>
          <el-input-number v-model="ruleForm.basePrice" :min="0" :precision="2" />
          <span class="ml-2 text-gray-500">元</span>
        </el-form-item>
        <el-form-item label="基础时长" required>
          <el-input-number v-model="ruleForm.baseMinutes" :min="1" />
          <span class="ml-2 text-gray-500">分钟（60分钟=1小时）</span>
        </el-form-item>
        <el-form-item label="单位价格">
          <el-input-number v-model="ruleForm.unitPrice" :min="0" :precision="2" />
          <span class="ml-2 text-gray-500">元</span>
        </el-form-item>
        <el-form-item label="单位时长">
          <el-input-number v-model="ruleForm.unitMinutes" :min="1" />
          <span class="ml-2 text-gray-500">分钟（60分钟=1小时）</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="ruleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitRule">确定</el-button>
      </template>
    </el-dialog>

    <!-- 时段明细弹窗 -->
    <el-dialog v-model="itemsDialogVisible" :title="`${currentRule?.name} - 时段明细`" width="800px">
      <div class="flex justify-between items-center mb-4">
        <div class="text-gray-500">
          停车场：{{ currentRule?.lotName || `#${currentRule?.lotId}` }} | 
          基础价格：¥{{ currentRule?.basePrice }}/{{ formatDuration(currentRule?.baseMinutes) }}
        </div>
        <el-button type="primary" size="small" @click="handleCreateItem">新增时段</el-button>
      </div>
      <el-table :data="itemsData" v-loading="itemsLoading" size="small">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="dayType" label="日期类型" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="getDayTypeTag(row.dayType)">{{ getDayTypeLabel(row.dayType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="时段" width="180">
          <template #default="{ row }">
            {{ formatTime(row.startHour) }} - {{ formatTime(row.endHour) }}
          </template>
        </el-table-column>
        <el-table-column prop="priceMultiplier" label="价格倍率" width="100">
          <template #default="{ row }">
            <span :style="{ color: row.priceMultiplier > 1 ? '#e6a23c' : '#67c23a' }">
              {{ row.priceMultiplier }}x
            </span>
          </template>
        </el-table-column>
        <el-table-column label="实际价格" width="120">
          <template #default="{ row }">
            ¥{{ (currentRule?.basePrice * row.priceMultiplier).toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button size="small" link type="primary" @click="handleEditItem(row)">编辑</el-button>
            <el-popconfirm title="确定删除吗？" @confirm="handleDeleteItem(row.id)">
              <template #reference>
                <el-button size="small" link type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 新增/编辑时段弹窗 -->
    <el-dialog v-model="itemDialogVisible" :title="isEditItem ? '编辑时段' : '新增时段'" width="450px">
      <el-form :model="itemForm" label-width="100px">
        <el-form-item label="日期类型" required>
          <el-select v-model="itemForm.dayType" style="width: 100%">
            <el-option label="全部" value="all" />
            <el-option label="工作日" value="workday" />
            <el-option label="周末" value="weekend" />
            <el-option label="节假日" value="holiday" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间" required>
          <el-time-picker v-model="itemForm.startHour" format="HH:mm:ss" value-format="HH:mm:ss" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束时间" required>
          <el-time-picker v-model="itemForm.endHour" format="HH:mm:ss" value-format="HH:mm:ss" style="width: 100%" />
        </el-form-item>
        <el-form-item label="价格倍率" required>
          <el-input-number v-model="itemForm.priceMultiplier" :min="0.1" :max="10" :step="0.1" :precision="2" />
          <span class="ml-2 text-gray-500">倍</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="itemDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitItem">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import * as XLSX from 'xlsx'
import { saveAs } from 'file-saver'
import { 
  getPricingRulesPage, createPricingRule, updatePricingRule, deletePricingRule,
  getPricingRuleItemsPage, createPricingRuleItem, updatePricingRuleItem, deletePricingRuleItem 
} from '@/api/marketing'
import { getParkingLotsPage } from '@/api/parking'
import type { PricingRule, PricingRuleItem } from '@/types'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const rulesData = ref<(PricingRule & { lotName?: string })[]>([])
const parkingLots = ref<{ id: number; name: string }[]>([])
const selectedRows = ref<PricingRule[]>([])
const fileInputRef = ref<HTMLInputElement>()
const searchForm = ref<{ lotId?: number; ruleType?: string }>({})

// 规则弹窗
const ruleDialogVisible = ref(false)
const isEditRule = ref(false)
const ruleForm = ref<Partial<PricingRule>>({})

// 时段明细弹窗
const itemsDialogVisible = ref(false)
const itemsLoading = ref(false)
const currentRule = ref<PricingRule & { lotName?: string } | null>(null)
const itemsData = ref<PricingRuleItem[]>([])

// 时段编辑弹窗
const itemDialogVisible = ref(false)
const isEditItem = ref(false)
const itemForm = ref<Partial<PricingRuleItem>>({})

const formatTime = (t: any) => {
  if (!t) return ''
  if (typeof t === 'string') return t
  const hh = String(t.hour ?? 0).padStart(2, '0')
  const mm = String(t.minute ?? 0).padStart(2, '0')
  const ss = String(t.second ?? 0).padStart(2, '0')
  return `${hh}:${mm}:${ss}`
}

const formatDuration = (minutes: number | undefined | null) => {
  if (minutes === undefined || minutes === null) return '-'
  if (minutes >= 60 && minutes % 60 === 0) {
    return (minutes / 60) + '小时'
  }
  return minutes + '分钟'
}

const getDayTypeLabel = (type: string) => {
  const map: Record<string, string> = { all: '全部', workday: '工作日', weekend: '周末', holiday: '节假日' }
  return map[type] || type
}

const getDayTypeTag = (type: string) => {
  const map: Record<string, string> = { all: '', workday: 'success', weekend: 'warning', holiday: 'danger' }
  return map[type] || ''
}

const onSelectionChange = (rows: PricingRule[]) => {
  selectedRows.value = rows
}

const loadParkingLots = async () => {
  try {
    const res = await getParkingLotsPage({ current: 1, size: 200 })
    if (res.code === 200) {
      parkingLots.value = res.data.records.map((lot: any) => ({ id: lot.id, name: lot.name }))
    }
  } catch (e) {}
}

const loadRules = async () => {
  loading.value = true
  try {
    const res = await getPricingRulesPage({ current: 1, size: 100 })
    if (res.code === 200) {
      let data = res.data.records.map((rule: PricingRule) => ({
        ...rule,
        lotName: parkingLots.value.find(l => l.id === rule.lotId)?.name
      }))
      // 筛选
      if (searchForm.value.lotId) {
        data = data.filter(r => r.lotId === searchForm.value.lotId)
      }
      if (searchForm.value.ruleType) {
        data = data.filter(r => r.ruleType === searchForm.value.ruleType)
      }
      rulesData.value = data
    }
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.value = {}
  loadRules()
}

const handleCreateRule = () => {
  isEditRule.value = false
  ruleForm.value = { ruleType: 'hourly', basePrice: 6, baseMinutes: 60, unitPrice: 5, unitMinutes: 60 }
  ruleDialogVisible.value = true
}

const handleEditRule = (row: PricingRule) => {
  isEditRule.value = true
  ruleForm.value = { ...row }
  ruleDialogVisible.value = true
}

const handleDeleteRule = async (id: number) => {
  await deletePricingRule(id)
  ElMessage.success('删除成功')
  loadRules()
}

const handleBatchDelete = async () => {
  if (selectedRows.value.length === 0) return
  for (const row of selectedRows.value) {
    try {
      await deletePricingRule(row.id)
    } catch (e) {}
  }
  ElMessage.success('批量删除成功')
  selectedRows.value = []
  loadRules()
}

const handleSubmitRule = async () => {
  try {
    if (isEditRule.value) {
      await updatePricingRule(ruleForm.value)
    } else {
      await createPricingRule(ruleForm.value)
    }
    ElMessage.success('保存成功')
    ruleDialogVisible.value = false
    loadRules()
  } catch (e) {}
}

const handleManageItems = async (rule: PricingRule & { lotName?: string }) => {
  currentRule.value = rule
  itemsDialogVisible.value = true
  await loadItems()
}

const loadItems = async () => {
  if (!currentRule.value) return
  itemsLoading.value = true
  try {
    const res = await getPricingRuleItemsPage({ current: 1, size: 100, ruleId: currentRule.value.id })
    if (res.code === 200) {
      itemsData.value = res.data.records
    }
  } finally {
    itemsLoading.value = false
  }
}

const handleCreateItem = () => {
  isEditItem.value = false
  itemForm.value = { 
    ruleId: currentRule.value?.id, 
    dayType: 'all', 
    startHour: '00:00:00', 
    endHour: '23:59:59', 
    priceMultiplier: 1 
  }
  itemDialogVisible.value = true
}

const handleEditItem = (row: PricingRuleItem) => {
  isEditItem.value = true
  itemForm.value = {
    id: row.id,
    ruleId: row.ruleId,
    dayType: row.dayType,
    startHour: formatTime(row.startHour),
    endHour: formatTime(row.endHour),
    priceMultiplier: row.priceMultiplier
  }
  itemDialogVisible.value = true
}

const handleDeleteItem = async (id: number) => {
  await deletePricingRuleItem(id)
  ElMessage.success('删除成功')
  loadItems()
}

const handleSubmitItem = async () => {
  try {
    if (isEditItem.value) {
      await updatePricingRuleItem(itemForm.value)
    } else {
      await createPricingRuleItem(itemForm.value)
    }
    ElMessage.success('保存成功')
    itemDialogVisible.value = false
    loadItems()
  } catch (e) {}
}

// 导出Excel
const handleExport = () => {
  const data = rulesData.value.map(x => ({
    ID: x.id,
    停车场ID: x.lotId,
    停车场: x.lotName,
    规则名称: x.name,
    计费类型: x.ruleType === 'hourly' ? '按时计费' : '按次计费',
    基础价格: x.basePrice,
    基础时长分钟: x.baseMinutes,
    单位价格: x.unitPrice,
    单位时长分钟: x.unitMinutes
  }))
  const ws = XLSX.utils.json_to_sheet(data)
  const wb = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(wb, ws, 'PricingRules')
  const wbout = XLSX.write(wb, { bookType: 'xlsx', type: 'array' })
  saveAs(new Blob([wbout], { type: 'application/octet-stream' }), 'pricing-rules.xlsx')
}

// 导入Excel
const triggerImport = () => {
  fileInputRef.value?.click()
}

const onFileChange = async (e: Event) => {
  const file = (e.target as HTMLInputElement).files?.[0]
  if (!file) return
  try {
    const data = await file.arrayBuffer()
    const wb = XLSX.read(data, { type: 'array' })
    const sheetName = wb.SheetNames?.[0]
    if (!sheetName) {
      ElMessage.warning('未找到工作表')
      return
    }
    const ws = wb.Sheets[sheetName]
    const list = XLSX.utils.sheet_to_json(ws) as any[]
    if (list.length === 0) {
      ElMessage.warning('文件中没有数据')
      return
    }
    for (const item of list) {
      const payload: Partial<PricingRule> = {
        lotId: item['停车场ID'] || item.lotId,
        name: item['规则名称'] || item.name,
        ruleType: (item['计费类型'] === '按次计费' ? 'flat' : 'hourly') || item.ruleType || 'hourly',
        basePrice: item['基础价格'] || item.basePrice || 6,
        baseMinutes: item['基础时长分钟'] || item.baseMinutes || 60,
        unitPrice: item['单位价格'] || item.unitPrice || 5,
        unitMinutes: item['单位时长分钟'] || item.unitMinutes || 60
      }
      try {
        await createPricingRule(payload)
      } catch (e) {}
    }
    ElMessage.success('导入完成')
    ;(e.target as HTMLInputElement).value = ''
    loadRules()
  } catch (err) {
    console.error(err)
    ElMessage.error('导入失败')
  }
}

onMounted(async () => {
  await loadParkingLots()
  await loadRules()
})
</script>
