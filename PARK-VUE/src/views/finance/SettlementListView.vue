<template>
  <div>
    <div class="flex justify-between items-center mb-4">
      <h2 class="text-2xl font-bold">分账记录</h2>
      <el-button type="success" @click="handleExport">导出 Excel</el-button>
    </div>
    
    <!-- 汇总卡片 -->
    <div class="grid grid-cols-4 gap-4 mb-4">
      <el-card shadow="hover">
        <div class="text-gray-500 text-sm">订单总金额</div>
        <div class="text-2xl font-bold text-blue-600">¥{{ summary.totalAmount?.toFixed(2) || '0.00' }}</div>
      </el-card>
      <el-card shadow="hover">
        <div class="text-gray-500 text-sm">平台服务费</div>
        <div class="text-2xl font-bold text-orange-600">¥{{ summary.totalPlatformFee?.toFixed(2) || '0.00' }}</div>
      </el-card>
      <el-card shadow="hover">
        <div class="text-gray-500 text-sm">运营商所得</div>
        <div class="text-2xl font-bold text-green-600">¥{{ summary.totalOperatorAmount?.toFixed(2) || '0.00' }}</div>
      </el-card>
      <el-card shadow="hover">
        <div class="text-gray-500 text-sm">分账笔数</div>
        <div class="text-2xl font-bold text-purple-600">{{ summary.settlementCount || 0 }}</div>
      </el-card>
    </div>

    <el-card class="mb-4">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="运营商ID">
          <el-input v-model="searchForm.operatorId" placeholder="运营商ID" clearable type="number" />
        </el-form-item>
        <el-form-item label="开始日期">
          <el-date-picker v-model="searchForm.startDate" type="date" format="YYYY-MM-DD" value-format="YYYY-MM-DD" placeholder="开始日期" />
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker v-model="searchForm.endDate" type="date" format="YYYY-MM-DD" value-format="YYYY-MM-DD" placeholder="结束日期" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="状态" clearable>
            <el-option label="待处理" value="pending" />
            <el-option label="已完成" value="completed" />
            <el-option label="失败" value="failed" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="settlementNo" label="分账单号" width="180" />
        <el-table-column prop="operatorId" label="运营商ID" width="100" />
        <el-table-column prop="settleDate" label="结算日期" width="120" />
        <el-table-column prop="orderCount" label="订单数" width="80" />
        <el-table-column label="订单总金额" width="120">
          <template #default="scope">
            <span class="text-blue-600">¥{{ scope.row.totalAmount?.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="平台服务费" width="120">
          <template #default="scope">
            <span class="text-orange-600">¥{{ scope.row.platformFee?.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="运营商所得" width="120">
          <template #default="scope">
            <span class="text-green-600">¥{{ scope.row.operatorAmount?.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="160" />
        <el-table-column prop="completedAt" label="完成时间" width="160" />
        <el-table-column prop="failReason" label="失败原因" min-width="150">
          <template #default="scope">
            <span v-if="scope.row.failReason" class="text-red-500">{{ scope.row.failReason }}</span>
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>
      </el-table>
      <div class="mt-4 flex justify-end">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import * as XLSX from 'xlsx'
import { saveAs } from 'file-saver'
import { getSettlementsPage, getSettlementSummary } from '@/api/marketing'
import type { Settlement, SettlementSummaryVO } from '@/types'

const loading = ref(false)
const tableData = ref<Settlement[]>([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const summary = ref<SettlementSummaryVO>({
  totalAmount: 0,
  totalPlatformFee: 0,
  totalOperatorAmount: 0,
  orderCount: 0,
  settlementCount: 0
})

const searchForm = ref<{
  operatorId?: number;
  startDate?: string;
  endDate?: string;
  status?: string;
}>({})

const getStatusType = (status: string) => {
  switch (status) {
    case 'completed': return 'success'
    case 'pending': return 'warning'
    case 'failed': return 'danger'
    default: return 'info'
  }
}

const getStatusText = (status: string) => {
  switch (status) {
    case 'completed': return '已完成'
    case 'pending': return '待处理'
    case 'failed': return '失败'
    default: return status
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { current: currentPage.value, size: pageSize.value }
    if (searchForm.value.operatorId) params.operatorId = searchForm.value.operatorId
    if (searchForm.value.startDate) params.startDate = searchForm.value.startDate
    if (searchForm.value.endDate) params.endDate = searchForm.value.endDate
    if (searchForm.value.status) params.status = searchForm.value.status
    
    const res = await getSettlementsPage(params)
    if (res.code === 200) {
      tableData.value = res.data.records
      total.value = res.data.total
    }
  } finally {
    loading.value = false
  }
}

const loadSummary = async () => {
  try {
    const params: any = {}
    if (searchForm.value.operatorId) params.operatorId = searchForm.value.operatorId
    if (searchForm.value.startDate) params.startDate = searchForm.value.startDate
    if (searchForm.value.endDate) params.endDate = searchForm.value.endDate
    
    const res = await getSettlementSummary(params)
    if (res.code === 200) {
      summary.value = res.data
    }
  } catch (e) {
    console.error('Failed to load summary', e)
  }
}

const resetSearch = () => {
  searchForm.value = {}
  currentPage.value = 1
  loadData()
  loadSummary()
}

const handleSizeChange = (val: number) => {
  pageSize.value = val
  loadData()
}

const handleCurrentChange = (val: number) => {
  currentPage.value = val
  loadData()
}

const handleExport = () => {
  const data = tableData.value.map((x) => ({
    ID: x.id,
    分账单号: x.settlementNo,
    运营商ID: x.operatorId,
    结算日期: x.settleDate,
    订单数: x.orderCount,
    订单总金额: x.totalAmount,
    平台服务费: x.platformFee,
    运营商所得: x.operatorAmount,
    状态: getStatusText(x.status),
    创建时间: x.createdAt,
    完成时间: x.completedAt || '',
    失败原因: x.failReason || ''
  }))
  const ws = XLSX.utils.json_to_sheet(data)
  const wb = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(wb, ws, 'Settlements')
  const wbout = XLSX.write(wb, { bookType: 'xlsx', type: 'array' })
  saveAs(new Blob([wbout], { type: 'application/octet-stream' }), 'settlements.xlsx')
}

watch(() => [searchForm.value.startDate, searchForm.value.endDate, searchForm.value.operatorId], () => {
  loadSummary()
}, { deep: true })

onMounted(() => {
  loadData()
  loadSummary()
})
</script>
