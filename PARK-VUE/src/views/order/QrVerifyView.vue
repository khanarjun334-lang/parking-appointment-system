<template>
  <div>
    <div class="flex justify-between items-center mb-4">
      <h2 class="text-2xl font-bold">二维码核销</h2>
      <div class="space-x-2">
        <el-button @click="$router.back()">返回</el-button>
      </div>
    </div>

    <el-card>
      <el-form :inline="true">
        <el-form-item label="二维码内容">
          <el-input v-model="qrCodeContent" placeholder="parking:reservation:RESV..." clearable style="width: 520px" />
        </el-form-item>
        <el-form-item label="闸机ID">
          <el-input v-model="gateIdText" placeholder="可选" clearable style="width: 160px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleVerifyQr">查询订单</el-button>
          <el-button type="success" :loading="loading" :disabled="!verifiedReservation" @click="handleEntryByQr">核销入场</el-button>
          <el-button :disabled="!qrCodeContent && !verifiedReservation" @click="resetPanel">清空</el-button>
        </el-form-item>
      </el-form>

      <el-descriptions v-if="verifiedReservation" class="mt-4" :column="3" border>
        <el-descriptions-item label="订单号">{{ verifiedReservation.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="车牌号">{{ verifiedReservation.vehiclePlate }}</el-descriptions-item>
        <el-descriptions-item label="停车场">{{ getLotName(verifiedReservation.lotId) }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ verifiedReservation.startTime }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ verifiedReservation.endTime }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag>{{ verifiedReservation.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="总金额">{{ verifiedReservation.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="优惠金额">{{ verifiedReservation.discountAmount }}</el-descriptions-item>
        <el-descriptions-item label="实付金额">{{ verifiedReservation.payAmount }}</el-descriptions-item>
      </el-descriptions>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import type { Reservation } from '@/types'
import { verifyOrderQrCode, entryByQrCode } from '@/api/order'
import { getParkingLotsList } from '@/api/parking'

const qrCodeContent = ref('')
const gateIdText = ref('')
const loading = ref(false)
const verifiedReservation = ref<Reservation | null>(null)
const lotNameMap = ref<Record<number, string>>({})

const getLotName = (lotId?: number) => {
  if (lotId == null) return ''
  return lotNameMap.value[lotId] || String(lotId)
}

const loadLotNames = async () => {
  const res = await getParkingLotsList()
  if (res.code !== 200) return
  const map: Record<number, string> = {}
  for (const lot of res.data || []) {
    if (lot && lot.id != null) {
      map[lot.id] = lot.name
    }
  }
  lotNameMap.value = map
}

const handleVerifyQr = async () => {
  const content = (qrCodeContent.value || '').trim()
  if (!content) {
    ElMessage.warning('请输入二维码内容')
    return
  }
  loading.value = true
  try {
    const res = await verifyOrderQrCode(content)
    if (res.code === 200) {
      verifiedReservation.value = res.data
      if (!verifiedReservation.value) {
        ElMessage.warning('未找到订单')
      } else {
        ElMessage.success('订单已解析')
      }
    }
  } finally {
    loading.value = false
  }
}

const handleEntryByQr = async () => {
  const content = (qrCodeContent.value || '').trim()
  if (!content) {
    ElMessage.warning('请输入二维码内容')
    return
  }
  const gateIdVal = (gateIdText.value || '').trim()
  const gateId = gateIdVal ? Number(gateIdVal) : undefined
  if (gateIdVal && (gateId == null || Number.isNaN(gateId))) {
    ElMessage.warning('闸机ID格式不正确')
    return
  }
  loading.value = true
  try {
    const res = await entryByQrCode(content, gateId)
    if (res.code === 200) {
      ElMessage.success('核销成功，已生成入场记录')
      sessionStorage.setItem('orders_need_refresh', '1')
      const verifyRes = await verifyOrderQrCode(content)
      if (verifyRes.code === 200) {
        verifiedReservation.value = verifyRes.data
      }
    }
  } finally {
    loading.value = false
  }
}

const resetPanel = () => {
  qrCodeContent.value = ''
  gateIdText.value = ''
  verifiedReservation.value = null
}

onMounted(() => {
  loadLotNames()
})
</script>
