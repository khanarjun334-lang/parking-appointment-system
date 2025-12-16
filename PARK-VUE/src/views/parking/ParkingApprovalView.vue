<template>
  <div>
    <h2 class="text-2xl font-bold mb-4">停车场审核</h2>
    <el-card>
      <el-table :data="tableData" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="停车场名称" />
        <el-table-column prop="address" label="地址" />
        <el-table-column prop="totalSpaces" label="总车位" width="120" />
        <el-table-column prop="operatorId" label="申请运营商ID" width="120" />
        <el-table-column prop="imageUrl" label="现场照片" width="120">
          <template #default="scope">
            <el-image 
              v-if="scope.row.imageUrl" 
              style="width: 50px; height: 50px" 
              :src="getFullImageUrl(scope.row.imageUrl)" 
              :preview-src-list="[getFullImageUrl(scope.row.imageUrl)]"
              fit="cover"
              :preview-teleported="true"
            />
            <span v-else class="text-gray-400">无</span>
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="scope">
            <el-button type="success" size="small" @click="handleApprove(scope.row)">通过</el-button>
            <el-button type="danger" size="small" @click="handleReject(scope.row)">驳回</el-button>
            <el-button size="small" @click="viewDetail(scope.row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="mt-4 flex justify-end">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          layout="total, prev, pager, next"
          :total="total"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <el-dialog v-model="detailVisible" title="申请详情" width="600px">
      <el-descriptions :column="1" border v-if="currentLot">
        <el-descriptions-item label="名称">{{ currentLot.name }}</el-descriptions-item>
        <el-descriptions-item label="地址">{{ currentLot.address }}</el-descriptions-item>
        <el-descriptions-item label="总车位">{{ currentLot.totalSpaces }}</el-descriptions-item>
        <el-descriptions-item label="现场照片">
          <el-image v-if="currentLot.imageUrl" :src="getFullImageUrl(currentLot.imageUrl)" class="w-full max-h-64 object-contain" :preview-src-list="[getFullImageUrl(currentLot.imageUrl)]" :preview-teleported="true" />
          <span v-else>无</span>
        </el-descriptions-item>
        <el-descriptions-item label="环境图片组">
          <div v-if="currentLot.images" class="flex gap-2 flex-wrap">
            <el-image 
              v-for="(img, index) in parseImages(currentLot.images)" 
              :key="index" 
              :src="getFullImageUrl(img)" 
              class="w-24 h-24 object-cover" 
              :preview-src-list="parseImages(currentLot.images).map(i => getFullImageUrl(i))"
              :initial-index="index"
              :preview-teleported="true"
            />
          </div>
          <span v-else class="text-gray-400">无</span>
        </el-descriptions-item>
        <el-descriptions-item label="运营资质">
           <el-image v-if="currentLot.qualificationUrl" :src="getFullImageUrl(currentLot.qualificationUrl)" class="w-full max-h-64 object-contain" :preview-src-list="[getFullImageUrl(currentLot.qualificationUrl)]" :preview-teleported="true" />
           <span v-else class="text-gray-400">暂无上传</span>
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button type="success" @click="handleApprove(currentLot!)">通过</el-button>
        <el-button type="danger" @click="handleReject(currentLot!)">驳回</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getParkingLotsPage, updateParkingLot, deleteParkingLot } from '@/api/parking'
import type { ParkingLot } from '@/types'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref<ParkingLot[]>([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const detailVisible = ref(false)
const currentLot = ref<ParkingLot | null>(null)

const loadData = async () => {
  loading.value = true
  try {
    // enabled=0 usually means pending or disabled.
    // Ideally backend has a status enum 'PENDING'.
    // For now we assume enabled=0 needs review.
    const res = await getParkingLotsPage({ 
      current: currentPage.value, 
      size: pageSize.value, 
      enabled: 0 
    })
    if (res.code === 200) {
      tableData.value = res.data.records
      total.value = res.data.total
    }
  } finally {
    loading.value = false
  }
}

const handleApprove = async (row: ParkingLot) => {
  try {
    await updateParkingLot({ id: row.id, enabled: 1 })
    ElMessage.success('审核通过')
    detailVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

const handleReject = async (row: ParkingLot) => {
  try {
    await ElMessageBox.confirm('确定驳回申请吗？该记录将被删除', '提示', { type: 'warning' })
    await deleteParkingLot(row.id)
    ElMessage.success('已驳回')
    detailVisible.value = false
    loadData()
  } catch (e) {
    // cancel or error
  }
}

const getFullImageUrl = (url?: string) => {
  if (!url) return ''
  if (url.startsWith('http')) return url
  // If url is relative path starting with /api, remove /api prefix if backend base url already includes it,
  // OR just append to base URL.
  // Our Vite proxy handles /api -> http://localhost:8080/api.
  // But for img src, if it is relative '/api/static/upload/xxx', browser will request http://localhost:5173/api/static/upload/xxx
  // which will be proxied to http://localhost:8080/api/static/upload/xxx.
  // The backend returns url like '/api/static/upload/xxx'.
  // So it should work directly if using relative path on frontend dev server.
  // However, if the image failed, maybe the path is wrong.
  // Let's check what backend returns. It returns "/api/static/upload/uuid.jpg".
  return url
}

const viewDetail = (row: ParkingLot) => {
  currentLot.value = row
  detailVisible.value = true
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

onMounted(() => {
  loadData()
})
</script>
