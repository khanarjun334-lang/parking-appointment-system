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

    <el-dialog v-model="addDialogVisible" title="新增停车场" width="800px" top="5vh">
      <el-form :model="addForm" label-width="100px" ref="addFormRef" :rules="addRules" class="max-h-[70vh] overflow-y-auto pr-4">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="名称" prop="name">
              <el-input v-model="addForm.name" placeholder="请输入停车场名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="总车位" prop="totalSpaces">
              <el-input-number v-model="addForm.totalSpaces" :min="0" class="w-full" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="地址" prop="address">
          <el-input v-model="addForm.address" placeholder="请输入详细地址">
            <template #append>
              <el-button @click="showMapDialog">
                <el-icon class="mr-1"><MapLocation /></el-icon> 地图选点
              </el-button>
            </template>
          </el-input>
          <div v-if="addForm.longitude && addForm.latitude" class="text-xs text-gray-400 mt-1">
            已选坐标: {{ addForm.longitude.toFixed(6) }}, {{ addForm.latitude.toFixed(6) }}
          </div>
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="营业时间" prop="bizHours">
              <el-input v-model="addForm.bizHours" placeholder="例如: 全天, 08:00-22:00" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
             <el-form-item label="价格描述" prop="priceDesc">
              <el-input v-model="addForm.priceDesc" placeholder="例如: 5元/小时" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="标签" prop="tags">
          <el-input v-model="addForm.tags" placeholder="例如: 室内,充电桩 (逗号分隔)" />
        </el-form-item>

        <el-divider content-position="left">图片资料</el-divider>

        <el-row :gutter="20">
          <el-col :span="12">
             <el-form-item label="封面图片" prop="imageUrl">
              <el-upload
                class="avatar-uploader"
                :action="uploadUrl"
                :headers="uploadHeaders"
                :show-file-list="false"
                :on-success="handleImageSuccess"
                :before-upload="beforeImageUpload"
              >
                <img v-if="addForm.imageUrl" :src="addForm.imageUrl" class="avatar" />
                <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
              </el-upload>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="材料文件" prop="qualificationUrl">
              <el-upload
                class="avatar-uploader"
                :action="uploadUrl"
                :headers="uploadHeaders"
                :show-file-list="false"
                :on-success="handleQualificationSuccess"
                :before-upload="beforeImageUpload"
              >
                <img v-if="addForm.qualificationUrl" :src="addForm.qualificationUrl" class="avatar" />
                <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
              </el-upload>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="环境图片组">
          <el-upload
            list-type="picture-card"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :on-success="handleImagesSuccess"
            :on-remove="handleImagesRemove"
            :file-list="fileList"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        
        <el-alert title="新增停车场需要系统管理员审核后方可使用" type="warning" :closable="false" class="mt-2" show-icon />
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAdd" :loading="submitting">提交审核</el-button>
      </template>
    </el-dialog>

    <!-- Map Selection Dialog -->
    <el-dialog v-model="mapDialogVisible" title="选择位置" width="800px" top="5vh" append-to-body>
      <div class="h-[60vh]">
        <MapContainer 
          :readonly="false" 
          :center="mapCenter" 
          @select="handleMapSelect"
        />
      </div>
      <template #footer>
        <div class="flex justify-between items-center">
          <div class="text-sm text-gray-500">
            <span v-if="addForm.address">当前选择: {{ addForm.address }}</span>
            <span v-else>请在地图上点击选择位置</span>
          </div>
          <div>
            <el-button @click="mapDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="confirmMapSelection">确定</el-button>
          </div>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus, Location, MapLocation } from '@element-plus/icons-vue'
import { getOperatorSummary } from '@/api/operator'
import { getParkingLotsPage, createParkingLot } from '@/api/parking'
import { useUserStore } from '@/stores/user'
import type { ParkingLot } from '@/types'
import MapContainer from '@/components/common/MapContainer.vue'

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
  bizHours: '',
  priceDesc: '',
  tags: '',
  imageUrl: '',
  images: '[]',
  qualificationUrl: '',
  enabled: 0 // Default to disabled/pending
})
const fileList = ref<any[]>([])
const addFormRef = ref()
const addRules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  address: [{ required: true, message: '请输入地址', trigger: 'blur' }],
  totalSpaces: [{ required: true, message: '请输入总车位', trigger: 'blur' }],
  bizHours: [{ required: true, message: '请输入营业时间', trigger: 'blur' }],
  imageUrl: [{ required: true, message: '请上传封面图片', trigger: 'change' }],
  qualificationUrl: [{ required: true, message: '请上传资质文件', trigger: 'change' }]
}

const uploadUrl = '/api/files/upload'
const uploadHeaders = computed(() => {
  const token = localStorage.getItem('token')
  return {
    satoken: token || '',
    Authorization: token ? `Bearer ${token}` : ''
  }
})

const handleImageSuccess = (res: any) => {
  if (res.code === 200) {
    addForm.value.imageUrl = res.data
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(res.message || '上传失败')
  }
}

const handleImagesSuccess = (res: any, file: any, fileListRef: any[]) => {
  if (res.code === 200) {
    // Collect all urls
    const urls = fileListRef.map((f: any) => (f.response && f.response.code === 200 ? f.response.data : f.url)).filter(Boolean)
    addForm.value.images = JSON.stringify(urls)
    ElMessage.success('上传成功')
  }
}

const handleImagesRemove = (uploadFile: any, uploadFiles: any[]) => {
  const urls = uploadFiles.map((f: any) => (f.response && f.response.code === 200 ? f.response.data : f.url)).filter(Boolean)
  addForm.value.images = JSON.stringify(urls)
}

const handleQualificationSuccess = (res: any) => {
  if (res.code === 200) {
    addForm.value.qualificationUrl = res.data
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(res.message || '上传失败')
  }
}

const beforeImageUpload = (file: any) => {
  // Can add size/type check here
  return true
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
    const lotsRes = await getParkingLotsPage({ current: 1, size: 100 })
    if (lotsRes.code === 200) {
      const allLots = lotsRes.data.records
      if (userStore.operatorId) {
        parkingLots.value = allLots.filter(lot => lot.operatorId === userStore.operatorId)
      } else {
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

const mapDialogVisible = ref(false)
const mapCenter = ref<number[]>([109.119254, 21.473343]) // Default Beihai

const showMapDialog = () => {
  mapDialogVisible.value = true
}

const handleMapSelect = (data: { lng: number; lat: number; address: string }) => {
  addForm.value.longitude = data.lng
  addForm.value.latitude = data.lat
  if (data.address) {
    addForm.value.address = data.address
  }
}

const confirmMapSelection = () => {
  if (!addForm.value.longitude || !addForm.value.latitude) {
    ElMessage.warning('请在地图上选择位置')
    return
  }
  mapDialogVisible.value = false
}
   const showAddDialog = () => {
  addForm.value = { 
    name: '', 
    address: '', 
    longitude: 0,
    latitude: 0,
    totalSpaces: 0, 
    bizHours: '',
    priceDesc: '',
    tags: '',
    imageUrl: '', 
    images: '[]', 
    qualificationUrl: '', 
    enabled: 0 
  }
  fileList.value = []
  addDialogVisible.value = true
}

const submitAdd = async () => {
  if (!addFormRef.value) return
  await addFormRef.value.validate(async (valid: boolean) => {
    if (valid) {
      submitting.value = true
      try {
        // Ensure tags is valid JSON or empty
        let tagsJson = '[]'
        if (addForm.value.tags) {
          // If user entered comma separated tags, convert to JSON array
          const tagArray = addForm.value.tags.split(/[,，]/).map(t => t.trim()).filter(Boolean)
          tagsJson = JSON.stringify(tagArray)
        }
        
        const payload = { 
          ...addForm.value, 
          tags: tagsJson,
          operatorId: userStore.operatorId || undefined 
        }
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

.avatar-uploader .el-upload {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}
.avatar-uploader .el-upload:hover {
  border-color: var(--el-color-primary);
}
.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  text-align: center;
  line-height: 178px;
  display: flex;
  justify-content: center;
  align-items: center;
}
.avatar {
  width: 178px;
  height: 178px;
  display: block;
  object-fit: cover;
}
</style>
