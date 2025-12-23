<template>
  <div>
    <div class="flex justify-between items-center mb-4">
      <h2 class="text-2xl font-bold">停车核销</h2>
      <el-button @click="$router.back()">返回</el-button>
    </div>

    <!-- 核销类型选择 -->
    <el-card class="mb-4" v-if="!verificationType">
      <div class="text-center py-8">
        <h3 class="text-xl mb-6">请选择核销类型</h3>
        <div class="flex justify-center gap-8">
          <el-card 
            class="verification-card cursor-pointer hover:shadow-lg transition-shadow"
            @click="selectVerificationType('entry')"
          >
            <div class="text-center py-6 px-8">
              <el-icon class="text-5xl text-green-500 mb-4"><CaretRight /></el-icon>
              <h4 class="text-lg font-bold text-green-600">入场核销</h4>
              <p class="text-gray-500 mt-2">确认用户入场</p>
            </div>
          </el-card>
          <el-card 
            class="verification-card cursor-pointer hover:shadow-lg transition-shadow"
            @click="selectVerificationType('exit')"
          >
            <div class="text-center py-6 px-8">
              <el-icon class="text-5xl text-blue-500 mb-4"><CaretLeft /></el-icon>
              <h4 class="text-lg font-bold text-blue-600">出场核销</h4>
              <p class="text-gray-500 mt-2">确认用户出场并结算</p>
            </div>
          </el-card>
        </div>
      </div>
    </el-card>

    <!-- 入场核销面板 -->
    <div v-if="verificationType === 'entry'">
      <el-card class="mb-4">
        <template #header>
          <div class="flex justify-between items-center">
            <span class="text-lg font-bold text-green-600">
              <el-icon><CaretRight /></el-icon> 入场核销
            </span>
            <el-button size="small" @click="resetPanel">切换核销类型</el-button>
          </div>
        </template>
        
        <el-form :inline="true">
          <el-form-item label="订单号">
            <el-input 
              v-model="orderNo" 
              placeholder="请输入订单号或扫描二维码" 
              clearable 
              style="width: 400px"
              @keyup.enter="handleQueryOrder"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="loading" @click="handleQueryOrder">
              查询订单
            </el-button>
            <el-button @click="clearOrder">清空</el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <!-- 订单详情 -->
      <el-card v-if="orderInfo" class="mb-4">
        <template #header>
          <span class="font-bold">订单详情</span>
        </template>
        <el-descriptions :column="3" border>
          <el-descriptions-item label="订单号">{{ orderInfo.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="车牌号">{{ orderInfo.vehiclePlate }}</el-descriptions-item>
          <el-descriptions-item label="停车场">{{ orderInfo.lotName || getLotName(orderInfo.lotId) }}</el-descriptions-item>
          <el-descriptions-item label="预约开始时间">{{ orderInfo.startTime }}</el-descriptions-item>
          <el-descriptions-item label="预约结束时间">{{ orderInfo.endTime }}</el-descriptions-item>
          <el-descriptions-item label="订单状态">
            <el-tag :type="getStatusType(orderInfo.status)">{{ getStatusText(orderInfo.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="订单金额">¥{{ orderInfo.totalAmount }}</el-descriptions-item>
          <el-descriptions-item label="优惠金额">¥{{ orderInfo.discountAmount }}</el-descriptions-item>
          <el-descriptions-item label="实付金额">¥{{ orderInfo.payAmount }}</el-descriptions-item>
        </el-descriptions>

        <div class="mt-4 text-center">
          <el-button 
            type="success" 
            size="large" 
            :loading="verifying"
            :disabled="orderInfo.status !== 'PAID'"
            @click="handleEntryVerify"
          >
            <el-icon class="mr-1"><Check /></el-icon>
            确认入场
          </el-button>
          <p v-if="orderInfo.status !== 'PAID'" class="text-red-500 mt-2">
            只有已支付(PAID)状态的订单才能进行入场核销
          </p>
        </div>
      </el-card>

      <!-- 核销结果 -->
      <el-card v-if="verificationResult">
        <template #header>
          <span class="font-bold">核销结果</span>
        </template>
        <el-result 
          :icon="verificationResult.status === 'success' ? 'success' : 'error'"
          :title="verificationResult.status === 'success' ? '入场核销成功' : '入场核销失败'"
          :sub-title="verificationResult.message"
        >
          <template #extra v-if="verificationResult.status === 'success'">
            <el-descriptions :column="2" border class="mt-4">
              <el-descriptions-item label="核销时间">{{ verificationResult.verifyTime }}</el-descriptions-item>
              <el-descriptions-item label="实际入场时间">{{ verificationResult.actualEntryTime }}</el-descriptions-item>
            </el-descriptions>
          </template>
        </el-result>
      </el-card>
    </div>

    <!-- 出场核销面板 -->
    <div v-if="verificationType === 'exit'">
      <el-card class="mb-4">
        <template #header>
          <div class="flex justify-between items-center">
            <span class="text-lg font-bold text-blue-600">
              <el-icon><CaretLeft /></el-icon> 出场核销
            </span>
            <el-button size="small" @click="resetPanel">切换核销类型</el-button>
          </div>
        </template>
        
        <el-form :inline="true">
          <el-form-item label="订单号">
            <el-input 
              v-model="orderNo" 
              placeholder="请输入订单号或扫描二维码" 
              clearable 
              style="width: 400px"
              @keyup.enter="handlePreviewExit"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="loading" @click="handlePreviewExit">
              查询费用
            </el-button>
            <el-button @click="clearOrder">清空</el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <!-- 费用预览 -->
      <el-card v-if="exitPreview" class="mb-4">
        <template #header>
          <span class="font-bold">费用详情</span>
        </template>
        
        <el-descriptions :column="3" border>
          <el-descriptions-item label="订单号">{{ exitPreview.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="车牌号">{{ exitPreview.vehiclePlate }}</el-descriptions-item>
          <el-descriptions-item label="停车场">{{ exitPreview.lotName }}</el-descriptions-item>
          <el-descriptions-item label="预约开始时间">{{ exitPreview.reservedStartTime }}</el-descriptions-item>
          <el-descriptions-item label="预约结束时间">{{ exitPreview.reservedEndTime }}</el-descriptions-item>
          <el-descriptions-item label="实际入场时间">{{ exitPreview.actualEntryTime }}</el-descriptions-item>
          <el-descriptions-item label="预约时长">{{ exitPreview.reservedMinutes }} 分钟</el-descriptions-item>
          <el-descriptions-item label="实际时长">{{ exitPreview.actualMinutes }} 分钟</el-descriptions-item>
          <el-descriptions-item label="时长差异">
            <span :class="exitPreview.diffMinutes > 0 ? 'text-red-500' : 'text-green-500'">
              {{ exitPreview.diffMinutes > 0 ? '+' : '' }}{{ exitPreview.diffMinutes }} 分钟
              {{ exitPreview.diffMinutes > 0 ? '(超时)' : exitPreview.diffMinutes < 0 ? '(提前)' : '' }}
            </span>
          </el-descriptions-item>
        </el-descriptions>

        <!-- 费用计算 -->
        <el-divider />
        <div class="fee-summary">
          <el-row :gutter="20">
            <el-col :span="8">
              <el-statistic title="原订单金额" :value="exitPreview.originalAmount" prefix="¥" />
            </el-col>
            <el-col :span="8">
              <el-statistic 
                :title="exitPreview.adjustAmount >= 0 ? '需补缴金额' : '退款金额'" 
                :value="Math.abs(exitPreview.adjustAmount)" 
                prefix="¥"
                :value-style="{ color: exitPreview.adjustAmount >= 0 ? '#f56c6c' : '#67c23a' }"
              />
            </el-col>
            <el-col :span="8">
              <el-statistic title="最终金额" :value="exitPreview.finalAmount" prefix="¥" />
            </el-col>
          </el-row>
        </div>

        <!-- 余额信息 -->
        <el-divider />
        <el-alert 
          v-if="exitPreview.needRecharge" 
          type="warning" 
          :closable="false"
          show-icon
        >
          <template #title>
            余额不足，需要充值 ¥{{ exitPreview.rechargeAmount }}
          </template>
          <template #default>
            当前余额: ¥{{ exitPreview.userBalance }}，需补缴: ¥{{ exitPreview.surchargeAmount }}
          </template>
        </el-alert>
        <el-alert 
          v-else-if="exitPreview.surchargeAmount && exitPreview.surchargeAmount > 0" 
          type="info" 
          :closable="false"
          show-icon
        >
          <template #title>
            将从账户余额扣除 ¥{{ exitPreview.surchargeAmount }}
          </template>
          <template #default>
            当前余额: ¥{{ exitPreview.userBalance }}
          </template>
        </el-alert>
        <el-alert 
          v-else-if="exitPreview.refundAmount && exitPreview.refundAmount > 0" 
          type="success" 
          :closable="false"
          show-icon
        >
          <template #title>
            将退款 ¥{{ exitPreview.refundAmount }} 到账户余额
          </template>
          <template #default>
            当前余额: ¥{{ exitPreview.userBalance }}
          </template>
        </el-alert>

        <div class="mt-4 text-center">
          <el-button 
            type="primary" 
            size="large" 
            :loading="verifying"
            :disabled="exitPreview.needRecharge"
            @click="handleExitVerify"
          >
            <el-icon class="mr-1"><Check /></el-icon>
            确认出场
          </el-button>
          <p v-if="exitPreview.needRecharge" class="text-red-500 mt-2">
            用户余额不足，请提醒用户充值后再进行出场核销
          </p>
        </div>
      </el-card>

      <!-- 核销结果 -->
      <el-card v-if="verificationResult">
        <template #header>
          <span class="font-bold">核销结果</span>
        </template>
        <el-result 
          :icon="verificationResult.status === 'success' ? 'success' : 'error'"
          :title="verificationResult.status === 'success' ? '出场核销成功' : '出场核销失败'"
          :sub-title="verificationResult.message"
        >
          <template #extra v-if="verificationResult.status === 'success'">
            <el-descriptions :column="2" border class="mt-4">
              <el-descriptions-item label="核销时间">{{ verificationResult.verifyTime }}</el-descriptions-item>
              <el-descriptions-item label="实际出场时间">{{ verificationResult.actualExitTime }}</el-descriptions-item>
              <el-descriptions-item label="原订单金额">¥{{ verificationResult.originalAmount }}</el-descriptions-item>
              <el-descriptions-item label="最终金额">¥{{ verificationResult.finalAmount }}</el-descriptions-item>
              <el-descriptions-item v-if="verificationResult.refundAmount && verificationResult.refundAmount > 0" label="退款金额">
                <span class="text-green-500">¥{{ verificationResult.refundAmount }}</span>
              </el-descriptions-item>
              <el-descriptions-item v-if="verificationResult.surchargeAmount && verificationResult.surchargeAmount > 0" label="补缴金额">
                <span class="text-red-500">¥{{ verificationResult.surchargeAmount }}</span>
              </el-descriptions-item>
            </el-descriptions>
          </template>
        </el-result>
      </el-card>
    </div>
  </div>
</template>


<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { CaretRight, CaretLeft, Check } from '@element-plus/icons-vue'
import type { Reservation } from '@/types'
import { verifyOrderQrCode } from '@/api/order'
import { verifyEntry, verifyExit, previewExitFee } from '@/api/verification'
import type { VerificationResultVO, ExitFeePreviewVO } from '@/api/verification'
import { getParkingLotsList } from '@/api/parking'

// 核销类型: entry / exit
const verificationType = ref<'entry' | 'exit' | null>(null)
const orderNo = ref('')
const loading = ref(false)
const verifying = ref(false)

// 订单信息（入场核销用）
const orderInfo = ref<Reservation | null>(null)

// 出场费用预览
const exitPreview = ref<ExitFeePreviewVO | null>(null)

// 核销结果
const verificationResult = ref<VerificationResultVO | null>(null)

// 停车场名称映射
const lotNameMap = ref<Record<number, string>>({})

const getLotName = (lotId?: number) => {
  if (lotId == null) return ''
  return lotNameMap.value[lotId] || String(lotId)
}

const getStatusType = (status: string) => {
  const map: Record<string, string> = {
    'PENDING': 'warning',
    'PAID': 'success',
    'active': 'primary',
    'completed': 'info',
    'cancelled': 'danger',
    'timeout': 'danger'
  }
  return map[status] || 'info'
}

const getStatusText = (status: string) => {
  const map: Record<string, string> = {
    'PENDING': '待支付',
    'PAID': '已支付',
    'active': '进行中',
    'completed': '已完成',
    'cancelled': '已取消',
    'timeout': '超时'
  }
  return map[status] || status
}

// 选择核销类型
const selectVerificationType = (type: 'entry' | 'exit') => {
  verificationType.value = type
  clearOrder()
}

// 重置面板
const resetPanel = () => {
  verificationType.value = null
  clearOrder()
}

// 清空订单信息
const clearOrder = () => {
  orderNo.value = ''
  orderInfo.value = null
  exitPreview.value = null
  verificationResult.value = null
}

// 查询订单（入场核销）
const handleQueryOrder = async () => {
  const no = orderNo.value.trim()
  if (!no) {
    ElMessage.warning('请输入订单号')
    return
  }

  // 处理二维码格式: parking:reservation:RESV...
  let actualOrderNo = no
  if (no.startsWith('parking:reservation:')) {
    actualOrderNo = no.replace('parking:reservation:', '')
  }

  loading.value = true
  try {
    const res = await verifyOrderQrCode(`parking:reservation:${actualOrderNo}`)
    if (res.code === 200 && res.data) {
      orderInfo.value = res.data
      verificationResult.value = null
      ElMessage.success('订单查询成功')
    } else {
      ElMessage.error(res.message || '订单不存在')
    }
  } catch (e) {
    console.error(e)
    ElMessage.error('查询失败')
  } finally {
    loading.value = false
  }
}

// 入场核销
const handleEntryVerify = async () => {
  if (!orderInfo.value) return

  verifying.value = true
  try {
    const res = await verifyEntry(orderInfo.value.orderNo)
    if (res.code === 200) {
      verificationResult.value = res.data
      if (res.data.status === 'success') {
        ElMessage.success('入场核销成功')
        // 刷新订单信息
        await handleQueryOrder()
      } else {
        ElMessage.error(res.data.message || '入场核销失败')
      }
    } else {
      ElMessage.error(res.message || '入场核销失败')
    }
  } catch (e) {
    console.error(e)
    ElMessage.error('核销请求失败')
  } finally {
    verifying.value = false
  }
}

// 预览出场费用
const handlePreviewExit = async () => {
  const no = orderNo.value.trim()
  if (!no) {
    ElMessage.warning('请输入订单号')
    return
  }

  // 处理二维码格式: parking:reservation:RESV...
  let actualOrderNo = no
  if (no.startsWith('parking:reservation:')) {
    actualOrderNo = no.replace('parking:reservation:', '')
  }

  loading.value = true
  try {
    const res = await previewExitFee(actualOrderNo)
    if (res.code === 200 && res.data) {
      exitPreview.value = res.data
      verificationResult.value = null
      ElMessage.success('费用查询成功')
    } else {
      ElMessage.error(res.message || '查询失败')
    }
  } catch (e) {
    console.error(e)
    ElMessage.error('查询失败')
  } finally {
    loading.value = false
  }
}

// 出场核销
const handleExitVerify = async () => {
  if (!exitPreview.value) return

  verifying.value = true
  try {
    const res = await verifyExit(exitPreview.value.orderNo)
    if (res.code === 200) {
      verificationResult.value = res.data
      if (res.data.status === 'success') {
        ElMessage.success('出场核销成功')
        exitPreview.value = null
      } else {
        ElMessage.error(res.data.message || '出场核销失败')
      }
    } else {
      ElMessage.error(res.message || '出场核销失败')
    }
  } catch (e) {
    console.error(e)
    ElMessage.error('核销请求失败')
  } finally {
    verifying.value = false
  }
}

// 加载停车场名称
const loadLotNames = async () => {
  try {
    const res = await getParkingLotsList()
    if (res.code === 200) {
      const map: Record<number, string> = {}
      for (const lot of res.data || []) {
        if (lot && lot.id != null) {
          map[lot.id] = lot.name
        }
      }
      lotNameMap.value = map
    }
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  loadLotNames()
})
</script>

<style scoped>
.verification-card {
  width: 200px;
  border: 2px solid transparent;
  transition: all 0.3s;
}

.verification-card:hover {
  border-color: #409eff;
}

.fee-summary {
  padding: 20px 0;
}
</style>
