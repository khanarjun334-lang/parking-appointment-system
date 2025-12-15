<template>
  <div>
    <h2 class="text-2xl font-bold mb-4">运营看板</h2>
    <el-row :gutter="16" class="mb-4">
      <el-col :span="6">
        <el-card>
          <div class="text-gray-500">今日营收</div>
          <div class="text-2xl font-bold mt-2">¥{{ formatAmount(summary.todayRevenue) }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div class="text-gray-500">本月营收</div>
          <div class="text-2xl font-bold mt-2">¥{{ formatAmount(summary.monthRevenue) }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div class="text-gray-500">停车场数</div>
          <div class="text-2xl font-bold mt-2">{{ summary.totalLots }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div class="text-gray-500">可用车位/总车位</div>
          <div class="text-2xl font-bold mt-2">{{ summary.availableSpaces }}/{{ summary.totalSpaces }}</div>
        </el-card>
      </el-col>
    </el-row>
    <el-card>
      <template #header>
        <div class="flex justify-between items-center">
          <span>本月停车场营收 Top10</span>
          <div class="space-x-2">
            <el-button type="primary" @click="openJoinDialog">加入共享停车场</el-button>
          </div>
        </div>
      </template>
      <el-table :data="summary.topLots" style="width: 100%" v-loading="loading">
        <el-table-column prop="lotId" label="停车场ID" width="120" />
        <el-table-column prop="name" label="停车场名称" />
        <el-table-column label="本月营收">
          <template #default="scope">
            ¥{{ formatAmount(scope.row.revenue) }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    <el-dialog v-model="joinDialogVisible" title="加入共享停车场" width="520px">
      <el-form label-width="120px">
        <el-form-item label="分享码">
          <el-input v-model="joinShareCode" placeholder="输入分享码，例如 LOT-XXXX" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="joinDialogVisible = false">取消</el-button>
        <el-button type="primary" :disabled="!joinShareCode.trim()" @click="submitJoin">加入</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getOperatorSummary } from '@/api/operator'
import { useUserStore } from '@/stores/user'
import { joinByShareCode } from '@/api/parking'

const userStore = useUserStore()
const loading = ref(false)
const summary = ref<any>({
  todayRevenue: 0,
  monthRevenue: 0,
  totalLots: 0,
  enabledLots: 0,
  totalSpaces: 0,
  availableSpaces: 0,
  topLots: []
})

const formatAmount = (x: any) => {
  const n = typeof x === 'string' ? Number(x) : Number(x || 0)
  return (isNaN(n) ? 0 : n).toFixed(2)
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getOperatorSummary(userStore.operatorId || undefined)
    if (res.code === 200) {
      summary.value = res.data || {}
    }
  } catch (error) {
    ElMessage.error('加载运营汇总失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})

const joinDialogVisible = ref(false)
const joinShareCode = ref('')
const openJoinDialog = () => {
  joinShareCode.value = ''
  joinDialogVisible.value = true
}
const submitJoin = async () => {
  if (!joinShareCode.value.trim()) return
  try {
    const res = await joinByShareCode(joinShareCode.value.trim())
    if (res.code === 200) {
      ElMessage.success('加入成功')
      joinDialogVisible.value = false
      loadData()
    }
  } catch (e) {
    ElMessage.error('加入失败')
  }
}
</script>

<style scoped>
</style>
