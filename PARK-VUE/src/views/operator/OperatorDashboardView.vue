<template>
  <div class="p-6">
    <div class="flex justify-between items-center mb-6">
      <h2 class="text-2xl font-bold">运营商管理面板</h2>
      <el-button type="primary" @click="showAddDialog">
        <el-icon class="mr-1"><Plus /></el-icon>新增停车场
      </el-button>
    </div>

    <!-- 统计卡片 (保留之前的汇总信息，如果有用的话) -->
    <el-row :gutter="16" class="mb-6">
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="text-gray-500">今日总营收</div>
          <div class="text-2xl font-bold mt-2">¥{{ formatAmount(summary.todayRevenue) }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="text-gray-500">本月总营收</div>
          <div class="text-2xl font-bold mt-2">¥{{ formatAmount(summary.monthRevenue) }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="text-gray-500">管理停车场数</div>
          <div class="text-2xl font-bold mt-2">{{ summary.totalLots }}</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 停车场列表 -->
    <h3 class="text-lg font-bold mb-4">我的停车场</h3>
    <div v-loading="loading">
      <el-empty v-if="parkingLots.length === 0" description="暂无停车场，请添加" />
      <el-row :gutter="20" v-else>
        <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="lot in parkingLots" :key="lot.id" class="mb-4">
          <el-card shadow="hover" class="h-full flex flex-col cursor-pointer transition-all hover:scale-105" @click="enterParkingLot(lot)">
            <template #header>
              <div class="flex justify-between items-center">
                <span class="font-bold truncate" :title="lot.name">{{ lot.name }}</span>
                <el-tag :type="lot.enabled === 1 ? 'success' : 'info'" size="small">
                  {{ lot.enabled === 1 ? '运营中' : '审核中/停用' }}
                </el-tag>
              </div>
            </template>
            <div class="flex-1">
              <div class="text-sm text-gray-500 mb-2 truncate" :title="lot.address">
                <el-icon class="mr-1"><Location /></el-icon>{{ lot.address }}
              </div>
              <div class="flex justify-between text-sm mt-4">
                <div>
                  <div class="text-gray-400">总车位</div>
                  <div class="font-semibold">{{ lot.totalSpaces }}</div>
                </div>
                <div>
                  <div class="text-gray-400">评分</div>
                  <div class="font-semibold text-orange-400">{{ lot.rating || '-' }}</div>
                </div>
              </div>
            </div>
            <div class="mt-4 pt-4 border-t border-gray-100 flex justify-end">
              <el-button type="primary" link @click.stop="enterParkingLot(lot)">进入管理 >></el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 新增停车场弹窗 -->
    <el-dialog v-model="addDialogVisible" title="新增停车场" width="500px">
      <el-form :model="addForm" label-width="100px" ref="addFormRef" :rules="addRules">
        <el-form-item label="名称" prop="name">
          <el-input v-model="addForm.name" placeholder="请输入停车场名称" />
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model="addForm.address" placeholder="请输入详细地址" />
        </el-form-item>
        <el-form-item label="总车位" prop="totalSpaces">
          <el-input-number v-model="addForm.totalSpaces" :min="0" />
        </el-form-item>
        <el-form-item label="现场照片">
          <el-input v-model="addForm.imageUrl" placeholder="请输入图片URL" />
        </el-form-item>
        <el-alert title="新增停车场需要系统管理员审核后方可使用" type="warning" :closable="false" class="mt-2" />
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAdd" :loading="submitting">提交审核</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus, Location } from '@element-plus/icons-vue'
import { getOperatorSummary } from '@/api/operator'
import { getParkingLotsPage, createParkingLot } from '@/api/parking'
import { useUserStore } from '@/stores/user'
import type { ParkingLot } from '@/types'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const parkingLots = ref<ParkingLot[]>([])
const summary = ref<any>({
  todayRevenue: 0,
  monthRevenue: 0,
  totalLots: 0
})

const addDialogVisible = ref(false)
const submitting = ref(false)
const addForm = ref<Partial<ParkingLot>>({
  name: '',
  address: '',
  totalSpaces: 0,
  imageUrl: '',
  enabled: 0 // Default to disabled/pending
})
const addFormRef = ref()
const addRules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  address: [{ required: true, message: '请输入地址', trigger: 'blur' }],
  totalSpaces: [{ required: true, message: '请输入总车位', trigger: 'blur' }]
}

const formatAmount = (x: any) => {
  const n = typeof x === 'string' ? Number(x) : Number(x || 0)
  return (isNaN(n) ? 0 : n).toFixed(2)
}

const loadData = async () => {
  loading.value = true
  try {
    // 1. Get Summary Stats
    const summaryRes = await getOperatorSummary(userStore.operatorId || undefined)
    if (summaryRes.code === 200) {
      summary.value = summaryRes.data || {}
    }

    // 2. Get Parking Lots List
    // We fetch a page with a large size to get all lots, or we could paginate.
    // Assuming we want to show all for now.
    // Note: This API returns ALL lots. Ideally backend should filter by operator.
    // If backend doesn't filter, we might see all lots.
    // I'll assume for now I need to filter client side if backend doesn't.
    // But wait, ParkingLot interface has operatorId.
    const lotsRes = await getParkingLotsPage({ current: 1, size: 100 })
    if (lotsRes.code === 200) {
      const allLots = lotsRes.data.records
      // Filter by current operator if operatorId is available
      if (userStore.operatorId) {
        parkingLots.value = allLots.filter(lot => lot.operatorId === userStore.operatorId)
      } else {
        // If I am an operator but don't have operatorId (maybe user.id is used?),
        // or if the API already filtered it.
        // Let's assume the API returns what I can see.
        // But to be safe, if I have operatorId, I filter.
        // If userStore.operatorId is null, maybe I'm an admin viewing this view?
        // But this view is for 'operator' role.
        parkingLots.value = allLots
      }
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const showAddDialog = () => {
  addForm.value = { name: '', address: '', totalSpaces: 0, imageUrl: '', enabled: 0 }
  addDialogVisible.value = true
}

const submitAdd = async () => {
  if (!addFormRef.value) return
  await addFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      submitting.value = true
      try {
        const payload = { ...addForm.value, operatorId: userStore.operatorId || undefined }
        const res = await createParkingLot(payload)
        if (res.code === 200) {
          ElMessage.success('提交成功，请等待审核')
          addDialogVisible.value = false
          loadData()
        }
      } catch (e) {
        // Error handled by request interceptor usually
      } finally {
        submitting.value = false
      }
    }
  })
}

const enterParkingLot = (lot: ParkingLot) => {
  // Navigate to the new parking lot management layout
  router.push(`/operator/parking/${lot.id}`)
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.el-card {
  transition: all 0.3s;
}
.el-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}
</style>
