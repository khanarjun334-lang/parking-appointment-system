<template>
  <div v-loading="loading">
    <div class="flex justify-between items-center mb-4">
      <h2 class="text-2xl font-bold">{{ isEdit ? '编辑停车场' : '新增停车场' }}</h2>
      <el-button @click="$router.back()">返回</el-button>
    </div>

    <el-card>
      <el-form :model="form" label-width="120px" ref="formRef" :rules="rules">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model="form.address">
            <template #append>
              <el-button @click="showMapDialog">
                <el-icon class="mr-1"><MapLocation /></el-icon> 地图选点
              </el-button>
            </template>
          </el-input>
        </el-form-item>
        <el-row>
          <el-col :span="12">
            <el-form-item label="经度" prop="longitude">
              <el-input-number v-model="form.longitude" :precision="6" :step="0.000001" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="纬度" prop="latitude">
              <el-input-number v-model="form.latitude" :precision="6" :step="0.000001" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="总车位" prop="totalSpaces">
          <el-input-number v-model="form.totalSpaces" :min="0" />
        </el-form-item>
        <el-form-item label="可用车位" prop="availableSpaces">
          <el-input-number v-model="form.availableSpaces" :min="0" :max="form.totalSpaces" />
          <span class="ml-2 text-gray-500">可手动调整释放车位</span>
        </el-form-item>
        <el-form-item label="营业时间" prop="bizHours">
          <el-input v-model="form.bizHours" placeholder="例如: 08:00-22:00" />
        </el-form-item>
        <el-form-item label="价格描述" prop="priceDesc">
          <el-input v-model="form.priceDesc" type="textarea" />
        </el-form-item>
        <el-form-item label="标签" prop="tags">
          <el-input v-model="form.tags" placeholder="逗号分隔，例如: 室内,充电桩" />
        </el-form-item>
        <el-form-item label="状态" prop="enabled">
          <el-switch v-model="form.enabled" :active-value="1" :inactive-value="0" :disabled="isOperator" active-text="营业" inactive-text="停业" />
          <template v-if="isOperator">
            <div class="text-sm text-gray-500 ml-2">运营商创建后为待审核状态</div>
          </template>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSubmit">保存</el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>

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
            <span v-if="form.address">当前选择: {{ form.address }}</span>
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
import { ref, onMounted, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getParkingLot, createParkingLot, updateParkingLot } from '@/api/parking'
import type { ParkingLot } from '@/types'
import { ElMessage } from 'element-plus'
import type { FormInstance } from 'element-plus'
import { useUserStore } from '@/stores/user'
import MapContainer from '@/components/common/MapContainer.vue'
import { MapLocation } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const formRef = ref<FormInstance>()
const loading = ref(false)
const userStore = useUserStore()

const isEdit = computed(() => !!route.params.id)
const isOperator = computed(() => userStore.hasRole('operator'))

const form = ref<Partial<ParkingLot>>({
  name: '',
  address: '',
  longitude: 0,
  latitude: 0,
  totalSpaces: 0,
  availableSpaces: 0,
  enabled: 1,
  bizHours: '',
  rating: 5.0,
  reviewCount: 0,
  tags: '',
  priceDesc: '',
  imageUrl: ''
})

const rules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  address: [{ required: true, message: '请输入地址', trigger: 'blur' }],
  totalSpaces: [{ required: true, message: '请输入总车位', trigger: 'blur' }]
}

// Map Logic
const mapDialogVisible = ref(false)
const mapCenter = ref<number[]>([109.119254, 21.473343]) // Default Beihai

const showMapDialog = () => {
  if (form.value.longitude && form.value.latitude) {
    mapCenter.value = [form.value.longitude, form.value.latitude]
  }
  mapDialogVisible.value = true
}

const handleMapSelect = (data: { lng: number; lat: number; address: string }) => {
  form.value.longitude = data.lng
  form.value.latitude = data.lat
  if (data.address) {
    form.value.address = data.address
  }
}

const confirmMapSelection = () => {
  if (!form.value.longitude || !form.value.latitude) {
    ElMessage.warning('请在地图上选择位置')
    return
  }
  mapDialogVisible.value = false
}

const loadData = async () => {
  if (!isEdit.value) return
  
  const id = Number(route.params.id)
  loading.value = true
  try {
    const res = await getParkingLot(id)
    if (res.code === 200) {
      form.value = res.data
      // If editing existing lot with coordinates, update map center
      if (res.data.longitude && res.data.latitude) {
        mapCenter.value = [res.data.longitude, res.data.latitude]
      }
    }
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const api = isEdit.value ? updateParkingLot : createParkingLot
        
        // Handle tags if it's a string from input but backend expects JSON string or string?
        // Wait, earlier I fixed Operator view to send JSON string.
        // But ParkingFormView uses el-input for tags.
        // Let's check the backend. Entity has `private String tags;` which is JSON string.
        // If I send "tag1,tag2", it might be invalid JSON.
        // I should probably convert it to JSON array string if it's not already.
        // But let's look at `createParkingLot` payload.
        // The Operator view splits it. Here I should probably do the same to be consistent.
        
        let payload = { ...form.value }
        
        // Ensure tags is valid JSON
        if (payload.tags && !payload.tags.startsWith('[')) {
             const tagArray = payload.tags.split(/[,，]/).map(t => t.trim()).filter(Boolean)
             payload.tags = JSON.stringify(tagArray)
        }

        const res = await api(payload)
        if (res.code === 200) {
          ElMessage.success('保存成功')
          router.push('/parking/list')
        } else {
            ElMessage.error(res.message || '保存失败')
        }
      } catch (error) {
        console.error(error)
      } finally {
        loading.value = false
      }
    }
  })
}

onMounted(() => {
  loadData()
})
</script>
