<template>
  <div v-loading="loading">
    <div class="flex justify-between items-center mb-4">
      <h2 class="text-2xl font-bold">停车场详情</h2>
      <div class="space-x-2">
        <el-button @click="$router.back()">返回</el-button>
        <el-button type="primary" v-if="parkingLot" @click="$router.push({ path: '/orders', query: { lotId: parkingLot.id } })">查看该停车场订单</el-button>
        <el-button type="success" v-if="parkingLot && canShare" @click="handleGetShareCode">获取分享码</el-button>
      </div>
    </div>

    <div class="h-96 mb-4 rounded overflow-hidden shadow">
      <MapContainer 
        v-if="parkingLot && parkingLot.longitude && parkingLot.latitude"
        :center="[parkingLot.longitude, parkingLot.latitude]"
        :zoom="15"
      />
      <div v-else class="h-full flex items-center justify-center bg-gray-100 text-gray-500">
        暂无位置信息
      </div>
    </div>

    <el-card v-if="parkingLot" class="mb-4">
      <template #header>
        <div class="flex justify-between items-center">
          <span class="font-bold text-lg">{{ parkingLot.name }}</span>
          <el-tag :type="parkingLot.enabled === 1 ? 'success' : 'danger'">
            {{ parkingLot.enabled === 1 ? '营业中' : '暂停营业' }}
          </el-tag>
        </div>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="ID">{{ parkingLot.id }}</el-descriptions-item>
        <el-descriptions-item label="地址">{{ parkingLot.address }}</el-descriptions-item>
        <el-descriptions-item label="总车位">{{ parkingLot.totalSpaces }}</el-descriptions-item>
        <el-descriptions-item label="可用车位">{{ parkingLot.availableSpaces }}</el-descriptions-item>
        <el-descriptions-item label="评分">{{ parkingLot.rating }} ({{ parkingLot.reviewCount }} 评价)</el-descriptions-item>
        <el-descriptions-item label="营业时间">{{ parkingLot.bizHours }}</el-descriptions-item>
        <el-descriptions-item label="价格描述">{{ parkingLot.priceDesc }}</el-descriptions-item>
        <el-descriptions-item label="标签">{{ parkingLot.tags }}</el-descriptions-item>
        <el-descriptions-item label="环境图片组">
          <div v-if="parkingLot.images" class="flex gap-2 flex-wrap">
            <el-image 
              v-for="(img, index) in parseImages(parkingLot.images)" 
              :key="index" 
              :src="img" 
              class="w-24 h-24 object-cover" 
              :preview-src-list="parseImages(parkingLot.images)"
              :initial-index="index"
            />
          </div>
          <span v-else class="text-gray-400">无</span>
        </el-descriptions-item>
        <el-descriptions-item label="运营资质">
           <el-image v-if="parkingLot.qualificationUrl" :src="parkingLot.qualificationUrl" class="w-full max-h-64 object-contain" :preview-src-list="[parkingLot.qualificationUrl]" />
           <span v-else class="text-gray-400">暂无上传</span>
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <div class="grid grid-cols-1 md:grid-cols-4 gap-4 mb-4">
      <el-card shadow="hover">
        <template #header>累计收入(¥)</template>
        <div class="text-3xl font-bold text-green-600">{{ revenue.toFixed(2) }}</div>
      </el-card>
      <el-card shadow="hover">
        <template #header>订单总数</template>
        <div class="text-3xl font-bold text-blue-600">{{ ordersCount }}</div>
      </el-card>
      <el-card shadow="hover">
        <template #header>占用车位</template>
        <div class="text-3xl font-bold text-orange-600">{{ occupiedCount }}</div>
      </el-card>
      <el-card shadow="hover">
        <template #header>可用车位</template>
        <div class="text-3xl font-bold text-purple-600">{{ availableCount }}</div>
      </el-card>
    </div>

    <el-card>
      <template #header>
        <div class="flex justify-between items-center">
          <span class="font-bold">车位信息</span>
          <div class="text-sm text-gray-500">总数：{{ spaces.length }}，占用：{{ occupiedCount }}，可用：{{ availableCount }}</div>
        </div>
      </template>
      <el-table :data="spaces" style="width: 100%">
        <el-table-column prop="code" label="车位编号" width="120" />
        <el-table-column prop="zone" label="区域" width="120" />
        <el-table-column prop="floor" label="楼层" width="120" />
        <el-table-column label="状态" width="140">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'available' ? 'success' : scope.row.status === 'occupied' ? 'danger' : 'info'">
              {{ scope.row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="140" />
        <el-table-column label="充电桩" width="120">
          <template #default="scope">
            <el-tag :type="scope.row.hasCharger ? 'success' : 'info'">{{ scope.row.hasCharger ? '有' : '无' }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    <el-dialog v-model="shareCodeDialogVisible" title="分享码" width="420px">
      <div class="text-center text-2xl font-bold">{{ shareCode }}</div>
      <div class="text-center text-sm text-gray-500 mt-2">将该码分享给其它运营商以加入共同管理</div>
      <template #footer>
        <el-button @click="shareCodeDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import MapContainer from '@/components/common/MapContainer.vue'
import { getParkingLot, getParkingSpacesPage, getShareCode } from '@/api/parking'
import { getOrdersPage } from '@/api/order'
import type { ParkingLot, ParkingSpace, Reservation } from '@/types'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const route = useRoute()
const userStore = useUserStore()
const loading = ref(false)
const parkingLot = ref<ParkingLot | null>(null)
const spaces = ref<ParkingSpace[]>([])
const ordersCount = ref(0)
const revenue = ref(0)
const occupiedCount = ref(0)
const availableCount = ref(0)
const canShare = ref(false)
const shareCode = ref('')
const shareCodeDialogVisible = ref(false)

const loadData = async () => {
  const id = Number(route.params.id)
  if (!id) return
  
  loading.value = true
  try {
    const res = await getParkingLot(id)
    if (res.code === 200) {
      parkingLot.value = res.data
    }

    const spaceRes = await getParkingSpacesPage({ current: 1, size: 1000 })
    if (spaceRes.code === 200) {
      spaces.value = spaceRes.data.records.filter((s: ParkingSpace) => s.lotId === id)
      occupiedCount.value = spaces.value.filter((s) => s.status === 'occupied' || s.status === 'reserved').length
      availableCount.value = spaces.value.filter((s) => s.status === 'available').length
    }

    const orderRes = await getOrdersPage({ current: 1, size: 200 })
    if (orderRes.code === 200) {
      const lotOrders: Reservation[] = orderRes.data.records.filter((o: Reservation) => o.lotId === id)
      ordersCount.value = lotOrders.length
      revenue.value = lotOrders
        .filter((o) => o.status === 'PAID' || o.status === 'completed')
        .reduce((sum, o) => sum + (o.payAmount || 0), 0)
    }
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
  canShare.value = userStore.hasRole('admin') || userStore.hasRole('operator')
})

const handleGetShareCode = async () => {
  if (!parkingLot.value) return
  try {
    const res = await getShareCode(parkingLot.value.id)
    if (res.code === 200) {
      shareCode.value = res.data || ''
      shareCodeDialogVisible.value = true
    }
  } catch (e) {
    ElMessage.error('获取分享码失败')
  }
}

const parseImages = (jsonStr?: string) => {
  if (!jsonStr) return []
  try {
    const parsed = JSON.parse(jsonStr)
    return Array.isArray(parsed) ? parsed : []
  } catch (e) {
    return []
  }
}
</script>
