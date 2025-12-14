<template>
  <div>
    <h2 class="text-2xl font-bold mb-4">计费规则明细</h2>
    <div class="mb-4">
      <el-button type="primary" @click="handleCreate">新增明细</el-button>
    </div>
    <el-card>
      <el-table :data="tableData" v-loading="loading">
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
          <el-input-number v-model="form.ruleId" />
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
import { ref, onMounted } from 'vue'
import { getPricingRuleItemsPage, createPricingRuleItem, updatePricingRuleItem, deletePricingRuleItem } from '@/api/marketing'
import type { PricingRuleItem } from '@/types'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const tableData = ref<PricingRuleItem[]>([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = ref<Partial<PricingRuleItem>>({})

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
    const res = await getPricingRuleItemsPage({ current: 1, size: 100 })
    if (res.code === 200) {
      tableData.value = res.data.records
    }
  } finally {
    loading.value = false
  }
}

const handleCreate = () => {
  isEdit.value = false
  form.value = { dayType: 'all', startHour: '00:00:00', endHour: '23:59:59', priceMultiplier: 1 }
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

onMounted(loadData)
</script>
