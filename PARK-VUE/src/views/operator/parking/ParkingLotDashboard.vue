<template>
  <div>
    <h2 class="text-2xl font-bold mb-4">停车场概览</h2>
    <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
      <el-card>
        <template #header>
          <div class="flex justify-between items-center">
            <span class="font-bold">基本信息</span>
            <el-button type="primary" size="small" @click="editDialogVisible = true">编辑</el-button>
          </div>
        </template>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="名称">{{ parkingLot.name }}</el-descriptions-item>
          <el-descriptions-item label="地址">{{ parkingLot.address }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="parkingLot.enabled === 1 ? 'success' : 'info'">
              {{ parkingLot.enabled === 1 ? '运营中' : '审核中/停用' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="营业时间">{{ parkingLot.bizHours || '全天' }}</el-descriptions-item>
          <el-descriptions-item label="价格描述">{{ parkingLot.priceDesc || '暂无' }}</el-descriptions-item>
          <el-descriptions-item label="标签">
            <el-tag v-for="tag in (parkingLot.tags ? parkingLot.tags.split(',') : [])" :key="tag" class="mr-1" size="small">{{ tag }}</el-tag>
          </el-descriptions-item>
        </el-descriptions>
      </el-card>

      <el-card>
        <template #header>
          <span class="font-bold">实时状态</span>
        </template>
        <div class="flex flex-col items-center justify-center h-40">
          <el-progress type="dashboard" :percentage="occupancyRate" :color="colors" />
          <div class="mt-2 text-gray-500">
            占用率 ({{ parkingLot.totalSpaces - parkingLot.availableSpaces }} / {{ parkingLot.totalSpaces }})
          </div>
        </div>
      </el-card>
    </div>

    <el-dialog v-model="editDialogVisible" title="编辑停车场信息" width="500px">
      <el-form :model="editForm" label-width="100px">
        <el-form-item label="名称">
          <el-input v-model="editForm.name" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="editForm.address" />
        </el-form-item>
        <el-form-item label="营业时间">
          <el-input v-model="editForm.bizHours" placeholder="例如 08:00-22:00" />
        </el-form-item>
        <el-form-item label="价格描述">
          <el-input v-model="editForm.priceDesc" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEdit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import type { ParkingLot } from '@/types'
import { updateParkingLot } from '@/api/parking'
import { ElMessage } from 'element-plus'

const props = defineProps<{
  parkingLot: ParkingLot
}>()

const occupancyRate = computed(() => {
  if (!props.parkingLot.totalSpaces) return 0
  const occupied = props.parkingLot.totalSpaces - props.parkingLot.availableSpaces
  return Math.round((occupied / props.parkingLot.totalSpaces) * 100)
})

const colors = [
  { color: '#5cb87a', percentage: 20 },
  { color: '#e6a23c', percentage: 40 },
  { color: '#f56c6c', percentage: 80 },
]

const editDialogVisible = ref(false)
const editForm = ref<Partial<ParkingLot>>({})

watch(() => props.parkingLot, (newVal) => {
  if (newVal) {
    editForm.value = { ...newVal }
  }
}, { immediate: true })

const submitEdit = async () => {
  try {
    const res = await updateParkingLot(editForm.value)
    if (res.code === 200) {
      ElMessage.success('更新成功')
      editDialogVisible.value = false
      // In a real app we might emit an event to reload parent, 
      // but here we just wait for next fetch or reload page.
      // Since props are reactive but we need to update the parent's data.
      // We can force reload by refreshing page or emitting update.
      window.location.reload()
    }
  } catch (e) {
    ElMessage.error('更新失败')
  }
}
</script>
