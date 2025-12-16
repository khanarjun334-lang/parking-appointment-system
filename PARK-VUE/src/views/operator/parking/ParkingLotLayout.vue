<template>
  <div class="flex h-full">
    <!-- Sidebar for Parking Lot Management -->
    <div class="w-64 bg-white shadow-md flex flex-col">
      <div class="p-4 border-b">
        <div class="font-bold text-lg truncate" :title="parkingLot?.name">{{ parkingLot?.name || '加载中...' }}</div>
        <div class="text-xs text-gray-500 mt-1 truncate">{{ parkingLot?.address }}</div>
        <el-tag size="small" class="mt-2" :type="parkingLot?.enabled === 1 ? 'success' : 'info'">
          {{ parkingLot?.enabled === 1 ? '运营中' : '审核中/停用' }}
        </el-tag>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="border-r-0 flex-1"
        router
      >
        <el-menu-item :index="`/operator/parking/${lotId}/dashboard`">
          <el-icon><Odometer /></el-icon>
          <span>概览</span>
        </el-menu-item>
        <el-menu-item :index="`/operator/parking/${lotId}/rules`">
          <el-icon><Money /></el-icon>
          <span>计费规则</span>
        </el-menu-item>
        <el-menu-item :index="`/operator/parking/${lotId}/marketing`">
          <el-icon><Present /></el-icon>
          <span>营销策略</span>
        </el-menu-item>
        <el-menu-item :index="`/operator/dashboard`">
          <el-icon><Back /></el-icon>
          <span>返回列表</span>
        </el-menu-item>
      </el-menu>
    </div>

    <!-- Main Content Area -->
    <div class="flex-1 overflow-auto bg-gray-50 p-6">
      <router-view v-if="parkingLot" :parking-lot="parkingLot" />
      <div v-else v-loading="loading" class="h-full flex justify-center items-center">
        加载中...
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getParkingLot } from '@/api/parking'
import type { ParkingLot } from '@/types'
import { Odometer, Money, Present, Back } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const lotId = computed(() => Number(route.params.id))
const activeMenu = computed(() => route.path)

const loading = ref(false)
const parkingLot = ref<ParkingLot | null>(null)

const loadLot = async () => {
  if (!lotId.value) return
  loading.value = true
  try {
    const res = await getParkingLot(lotId.value)
    if (res.code === 200) {
      parkingLot.value = res.data
    } else {
      ElMessage.error('无法加载停车场信息')
      router.push('/operator/dashboard')
    }
  } catch (e) {
    ElMessage.error('加载失败')
    router.push('/operator/dashboard')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadLot()
})

watch(() => route.params.id, () => {
  loadLot()
})
</script>

<style scoped>
</style>
