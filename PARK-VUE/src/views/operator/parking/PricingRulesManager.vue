<template>
  <div>
    <div class="flex justify-between items-center mb-4">
      <h2 class="text-2xl font-bold">计费规则管理</h2>
      <el-button type="primary" @click="handleCreateRule">新增规则</el-button>
    </div>

    <el-card>
      <el-table :data="rules" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="规则名称" />
        <el-table-column prop="ruleType" label="类型">
          <template #default="scope">
            {{ formatRuleType(scope.row.ruleType) }}
          </template>
        </el-table-column>
        <el-table-column prop="basePrice" label="基础价格" />
        <el-table-column prop="baseMinutes" label="基础时长(分)" />
        <el-table-column prop="unitPrice" label="单位价格" />
        <el-table-column prop="unitMinutes" label="单位时长(分)" />
        <el-table-column label="操作" width="250">
          <template #default="scope">
            <el-button size="small" @click="handleEditRule(scope.row)">编辑</el-button>
            <el-button size="small" type="success" @click="handleManageItems(scope.row)">管理明细</el-button>
            <el-popconfirm title="确定删除吗？" @confirm="handleDeleteRule(scope.row.id)">
              <template #reference>
                <el-button size="small" type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- Rule Dialog -->
    <el-dialog v-model="ruleDialogVisible" :title="isEditRule ? '编辑规则' : '新增规则'" width="500px">
      <el-form :model="ruleForm" label-width="100px">
        <el-form-item label="名称" required>
          <el-input v-model="ruleForm.name" />
        </el-form-item>
        <el-form-item label="类型" required>
          <el-select v-model="ruleForm.ruleType">
            <el-option label="按时计费" value="hourly" />
            <el-option label="分段计费" value="tiered" />
            <el-option label="一口价" value="flat" />
          </el-select>
        </el-form-item>
        <el-form-item label="基础价格">
          <el-input-number v-model="ruleForm.basePrice" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="基础时长(分)">
          <el-input-number v-model="ruleForm.baseMinutes" :min="0" />
        </el-form-item>
        <el-form-item label="单位价格">
          <el-input-number v-model="ruleForm.unitPrice" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="单位时长(分)">
          <el-input-number v-model="ruleForm.unitMinutes" :min="0" />
        </el-form-item>
        <el-form-item label="每日封顶">
          <el-input-number v-model="ruleForm.dailyCap" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="默认规则">
          <el-switch v-model="ruleForm.isDefault" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="ruleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRule">保存</el-button>
      </template>
    </el-dialog>

    <!-- Items Drawer -->
    <el-drawer v-model="itemsDrawerVisible" title="计费明细管理" size="80%">
      <div v-if="currentRuleId">
        <PricingRuleView :rule-id="currentRuleId" />
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { getPricingRulesPage, createPricingRule, updatePricingRule, deletePricingRule } from '@/api/marketing'
import type { PricingRule } from '@/types'
import { ElMessage } from 'element-plus'
import PricingRuleView from '@/views/marketing/PricingRuleView.vue'

const route = useRoute()
const lotId = computed(() => Number(route.params.id))
const loading = ref(false)
const rules = ref<PricingRule[]>([])

const ruleDialogVisible = ref(false)
const isEditRule = ref(false)
const ruleForm = ref<Partial<PricingRule>>({})

const itemsDrawerVisible = ref(false)
const currentRuleId = ref<number | undefined>(undefined)

const formatRuleType = (type: string) => {
  const map: Record<string, string> = {
    hourly: '按时计费',
    tiered: '分段计费',
    flat: '一口价'
  }
  return map[type] || type
}

const loadRules = async () => {
  loading.value = true
  try {
    // Assuming API supports filtering by lotId in params or we filter client side.
    // Since getPricingRulesPage takes params, I'll pass lotId.
    const res = await getPricingRulesPage({ current: 1, size: 100, lotId: lotId.value } as any)
    if (res.code === 200) {
      let data = res.data.records
      // Double check filter if API doesn't support it
      if (lotId.value) {
        data = data.filter(r => r.lotId === lotId.value)
      }
      rules.value = data
    }
  } catch (e) {
    ElMessage.error('加载规则失败')
  } finally {
    loading.value = false
  }
}

const handleCreateRule = () => {
  isEditRule.value = false
  ruleForm.value = { 
    lotId: lotId.value,
    ruleType: 'hourly',
    basePrice: 0,
    baseMinutes: 30,
    unitPrice: 0,
    unitMinutes: 30,
    isDefault: 0
  }
  ruleDialogVisible.value = true
}

const handleEditRule = (row: PricingRule) => {
  isEditRule.value = true
  ruleForm.value = { ...row }
  ruleDialogVisible.value = true
}

const handleDeleteRule = async (id: number) => {
  try {
    await deletePricingRule(id)
    ElMessage.success('删除成功')
    loadRules()
  } catch (e) {
    ElMessage.error('删除失败')
  }
}

const submitRule = async () => {
  try {
    if (isEditRule.value) {
      await updatePricingRule(ruleForm.value)
    } else {
      await createPricingRule(ruleForm.value)
    }
    ElMessage.success('保存成功')
    ruleDialogVisible.value = false
    loadRules()
  } catch (e) {
    ElMessage.error('保存失败')
  }
}

const handleManageItems = (row: PricingRule) => {
  currentRuleId.value = row.id
  itemsDrawerVisible.value = true
}

onMounted(() => {
  loadRules()
})
</script>
