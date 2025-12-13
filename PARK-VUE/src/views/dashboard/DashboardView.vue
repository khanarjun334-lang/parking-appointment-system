<template>
  <div>
    <h2 class="text-2xl font-bold mb-4">仪表板</h2>
    <div class="grid grid-cols-1 md:grid-cols-4 gap-4 mb-8">
      <el-card shadow="hover">
        <template #header>总订单数</template>
        <div class="text-3xl font-bold text-blue-500">1,234</div>
      </el-card>
      <el-card shadow="hover">
        <template #header>总收入</template>
        <div class="text-3xl font-bold text-green-500">¥ 12,345</div>
      </el-card>
      <el-card shadow="hover">
        <template #header>停车场数量</template>
        <div class="text-3xl font-bold text-orange-500">12</div>
      </el-card>
      <el-card shadow="hover">
        <template #header>活跃用户</template>
        <div class="text-3xl font-bold text-purple-500">567</div>
      </el-card>
    </div>
    
    <div class="bg-white p-4 rounded shadow">
      <RevenueChart :data="revenueData" :labels="revenueLabels" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import RevenueChart from '@/components/charts/RevenueChart.vue'

const revenueData = ref([820, 932, 901, 934, 1290, 1330, 1320])
const revenueLabels = ref(['周一', '周二', '周三', '周四', '周五', '周六', '周日'])
</script>
