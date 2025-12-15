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
          <el-input v-model="form.address" />
        </el-form-item>
        <el-form-item label="经度" prop="longitude">
          <el-input-number v-model="form.longitude" :precision="6" :step="0.000001" />
        </el-form-item>
        <el-form-item label="纬度" prop="latitude">
          <el-input-number v-model="form.latitude" :precision="6" :step="0.000001" />
        </el-form-item>
        <el-form-item label="总车位" prop="totalSpaces">
          <el-input-number v-model="form.totalSpaces" :min="0" />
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
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getParkingLot, createParkingLot, updateParkingLot } from '@/api/parking'
import type { ParkingLot } from '@/types'
import { ElMessage } from 'element-plus'
import type { FormInstance } from 'element-plus'
import { useUserStore } from '@/stores/user'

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

const loadData = async () => {
  if (!isEdit.value) return
  
  const id = Number(route.params.id)
  loading.value = true
  try {
    const res = await getParkingLot(id)
    if (res.code === 200) {
      form.value = res.data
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
        // If edit, make sure id is present. The form.value should have it from loadData.
        const res = await api(form.value)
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
