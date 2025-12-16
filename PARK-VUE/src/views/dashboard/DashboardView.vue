<template>
  <div>
    <h2 class="text-2xl font-bold mb-4">系统管理仪表板</h2>
    <div v-loading="loading">
      <!-- 统计卡片 -->
      <div class="grid grid-cols-1 md:grid-cols-4 gap-4 mb-8">
        <el-card shadow="hover">
          <template #header>
            <div class="flex justify-between items-center">
              <span>总用户数</span>
              <el-tag type="success">实时</el-tag>
            </div>
          </template>
          <div class="text-3xl font-bold text-blue-500">{{ stats.totalUsers }}</div>
          <div class="text-xs text-gray-500 mt-2">今日新增: {{ stats.newUsersToday }}</div>
        </el-card>
        <el-card shadow="hover">
          <template #header>
            <div class="flex justify-between items-center">
              <span>总订单数</span>
              <el-tag type="primary">累计</el-tag>
            </div>
          </template>
          <div class="text-3xl font-bold text-green-500">{{ stats.totalOrders }}</div>
          <div class="text-xs text-gray-500 mt-2">今日订单: {{ stats.ordersToday }}</div>
        </el-card>
        <el-card shadow="hover">
          <template #header>
            <div class="flex justify-between items-center">
              <span>总营收</span>
              <el-tag type="warning">累计</el-tag>
            </div>
          </template>
          <div class="text-3xl font-bold text-orange-500">¥ {{ stats.totalRevenue.toFixed(2) }}</div>
          <div class="text-xs text-gray-500 mt-2">今日营收: ¥ {{ stats.revenueToday.toFixed(2) }}</div>
        </el-card>
        <el-card shadow="hover">
          <template #header>
            <div class="flex justify-between items-center">
              <span>停车场数量</span>
              <el-tag type="info">状态</el-tag>
            </div>
          </template>
          <div class="text-3xl font-bold text-purple-500">{{ stats.totalLots }}</div>
          <div class="text-xs text-gray-500 mt-2">运营中: {{ stats.activeLots }}</div>
        </el-card>
      </div>

      <!-- 图表区域 -->
      <el-row :gutter="20" class="mb-8">
        <el-col :span="16">
          <el-card shadow="hover" class="mb-4">
            <template #header>
              <div class="flex justify-between items-center">
                <span class="font-bold">近7日营收趋势</span>
              </div>
            </template>
            <RevenueChart :data="revenueData" :labels="revenueLabels" height="300px" />
          </el-card>
          
          <el-card shadow="hover">
            <template #header>
              <div class="flex justify-between items-center">
                <span class="font-bold">停车场分布</span>
              </div>
            </template>
            <div class="h-[400px]">
              <MapMarkerContainer :markers="parkingMarkers" />
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover">
            <template #header>
              <span class="font-bold">快捷入口</span>
            </template>
            <div class="grid grid-cols-2 gap-4">
              <el-button type="primary" plain class="w-full !ml-0" @click="$router.push('/parking/approval')">
                <el-icon class="mr-1"><Stamp /></el-icon> 审核停车场
              </el-button>
              <el-button type="success" plain class="w-full !ml-0" @click="$router.push('/users')">
                <el-icon class="mr-1"><UserIcon /></el-icon> 用户管理
              </el-button>
              <el-button type="warning" plain class="w-full !ml-0" @click="$router.push('/marketing/coupons')">
                <el-icon class="mr-1"><Ticket /></el-icon> 发放优惠券
              </el-button>
              <el-button type="info" plain class="w-full !ml-0" @click="$router.push('/system/audit')">
                <el-icon class="mr-1"><Monitor /></el-icon> 审计日志
              </el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import RevenueChart from '@/components/charts/RevenueChart.vue'
import MapMarkerContainer from '@/components/common/MapMarkerContainer.vue'
import { Stamp, User as UserIcon, Ticket, Monitor } from '@element-plus/icons-vue'
import { getUsers } from '@/api/user'
import { getOrdersPage } from '@/api/order'
import { getParkingLotsPage } from '@/api/parking'
import dayjs from 'dayjs'
import type { ParkingLot } from '@/types'

const loading = ref(false)
const stats = ref({
  totalUsers: 0,
  newUsersToday: 0,
  totalOrders: 0,
  ordersToday: 0,
  totalRevenue: 0,
  revenueToday: 0,
  totalLots: 0,
  activeLots: 0
})

const revenueData = ref<number[]>([])
const revenueLabels = ref<string[]>([])
const parkingMarkers = ref<any[]>([])

const loadData = async () => {
  loading.value = true
  try {
    // 1. Users Stats
    const usersRes = await getUsers({ current: 1, size: 1 })
    if (usersRes.code === 200) {
      stats.value.totalUsers = usersRes.data.total
    }
    
    // 2. Orders Stats
    const ordersRes = await getOrdersPage({ current: 1, size: 1000 })
    if (ordersRes.code === 200) {
      stats.value.totalOrders = ordersRes.data.total
      
      const today = dayjs().format('YYYY-MM-DD')
      const records = ordersRes.data.records
      
      const todayOrders = records.filter(o => o.createdAt?.startsWith(today))
      stats.value.ordersToday = todayOrders.length
      
      const paidOrders = records.filter(o => o.status === 'PAID' || o.status === 'completed')
      stats.value.totalRevenue = paidOrders.reduce((sum, o) => sum + (o.payAmount || 0), 0)
      
      const todayPaidOrders = paidOrders.filter(o => o.createdAt?.startsWith(today))
      stats.value.revenueToday = todayPaidOrders.reduce((sum, o) => sum + (o.payAmount || 0), 0)

      const last7Days = Array.from({ length: 7 }, (_, i) => dayjs().subtract(6 - i, 'day').format('YYYY-MM-DD'))
      revenueLabels.value = last7Days.map(d => dayjs(d).format('MM-DD'))
      revenueData.value = last7Days.map(date => {
        return paidOrders
          .filter(o => o.createdAt?.startsWith(date))
          .reduce((sum, o) => sum + (o.payAmount || 0), 0)
      })
    }

    // 3. Parking Lots Stats & Map Markers
    const lotsRes = await getParkingLotsPage({ current: 1, size: 1000 })
    if (lotsRes.code === 200) {
      stats.value.totalLots = lotsRes.data.total
      const lots = lotsRes.data.records
      stats.value.activeLots = lots.filter(l => l.enabled === 1).length
      
      // Prepare markers
      parkingMarkers.value = lots
        .filter(l => l.longitude && l.latitude)
        .map(l => ({
          id: l.id,
          lng: l.longitude!,
          lat: l.latitude!,
          title: l.name,
          status: l.enabled
        }))
    }

  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>
