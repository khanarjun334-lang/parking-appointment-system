<template>
  <div>
    <div class="flex justify-between items-center mb-4">
      <h2 class="text-2xl font-bold">订单列表</h2>
      <div class="space-x-2">
        <el-button type="primary" @click="goQrVerify">二维码核销</el-button>
        <el-button type="success" @click="handleExport">导出 Excel</el-button>
        <el-button type="warning" :disabled="selectedRows.length === 0" @click="handleBatchCancel">批量取消</el-button>
        <el-button type="danger" :disabled="selectedRows.length === 0" @click="handleBatchDelete">批量删除</el-button>
      </div>
    </div>
    <el-card class="mb-4">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="订单号">
          <el-input v-model="searchForm.orderNo" placeholder="订单号" clearable />
        </el-form-item>
        <el-form-item label="车牌号">
          <el-input v-model="searchForm.vehiclePlate" placeholder="车牌号" clearable />
        </el-form-item>
        <el-form-item label="停车场ID">
          <el-input v-model="searchForm.lotId" placeholder="停车场ID" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="状态" clearable>
            <el-option label="待支付" value="PENDING" />
            <el-option label="已支付" value="PAID" />
            <el-option label="进行中" value="active" />
            <el-option label="已完成" value="completed" />
            <el-option label="已取消" value="cancelled" />
            <el-option label="超时" value="timeout" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    <el-card>
      <el-table :data="tableData" style="width: 100%" v-loading="loading" @selection-change="onSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="vehiclePlate" label="车牌号" />
        <el-table-column label="停车场">
          <template #default="scope">
            {{ getLotName(scope.row.lotId) }}
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" />
        <el-table-column prop="endTime" label="结束时间" />
        <el-table-column prop="payAmount" label="实付金额" />
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag>{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" />
        <el-table-column label="操作" width="120">
            <template #default="scope">
                <el-button size="small" type="danger" v-if="scope.row.status === 'PENDING' || scope.row.status === 'active'" @click="handleCancel(scope.row)">取消</el-button>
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
import { ref, onMounted, onActivated } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import * as XLSX from 'xlsx'
import { saveAs } from 'file-saver'
import { getOrdersPage, cancelOrder, deleteOrder } from '@/api/order'
import { getParkingLotsList } from '@/api/parking'
import type { Reservation } from '@/types'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref<Reservation[]>([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const selectedRows = ref<Reservation[]>([])
const route = useRoute()
const router = useRouter()
const searchForm = ref<{ orderNo?: string; vehiclePlate?: string; status?: string; lotId?: string | number }>({})
const lotNameMap = ref<Record<number, string>>({})

const consumeOrdersRefreshFlag = () => {
  const v = sessionStorage.getItem('orders_need_refresh')
  if (v) sessionStorage.removeItem('orders_need_refresh')
  return !!v
}

const getLotName = (lotId?: number) => {
  if (lotId == null) return ''
  return lotNameMap.value[lotId] || String(lotId)
}

const loadData = async () => {
  loading.value = true
  try {
    const params: any = { current: currentPage.value, size: pageSize.value }
    if (searchForm.value.orderNo) params.orderNo = searchForm.value.orderNo
    if (searchForm.value.vehiclePlate) params.vehiclePlate = searchForm.value.vehiclePlate
    if (searchForm.value.lotId) params.lotId = Number(searchForm.value.lotId)
    if (searchForm.value.status) params.status = searchForm.value.status
    const res = await getOrdersPage(params)
    if (res.code === 200) {
      tableData.value = res.data.records
      total.value = res.data.total
    }
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  const lotIdFromQuery = route.query.lotId as string | undefined
  searchForm.value = lotIdFromQuery ? { lotId: lotIdFromQuery } : {}
  currentPage.value = 1
  loadData()
}

const handleSizeChange = (val: number) => {
  pageSize.value = val
  loadData()
}

const handleCurrentChange = (val: number) => {
  currentPage.value = val
  loadData()
}

const onSelectionChange = (rows: Reservation[]) => {
  selectedRows.value = rows
}

const handleCancel = (row: Reservation) => {
    ElMessageBox.prompt('请输入取消原因', '取消订单', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
    }).then(async ({ value }) => {
        try {
            const res = await cancelOrder(row.orderNo, value)
            if (res.code === 200) {
                ElMessage.success('订单已取消')
                loadData()
            } else {
                ElMessage.error(res.message || '取消失败')
            }
        } catch (e) {
            console.error(e)
        }
    }).catch(() => {})
}

const handleBatchCancel = async () => {
  const candidates = selectedRows.value.filter((x) => x.status === 'PENDING' || x.status === 'active')
  if (candidates.length === 0) return
  await ElMessageBox.confirm('确定取消选中的订单吗？', '提示', { type: 'warning' })
  for (const row of candidates) {
    try {
      await cancelOrder(row.orderNo, '批量取消')
    } catch (e) {}
  }
  ElMessage.success('批量取消成功')
  loadData()
}

const handleBatchDelete = async () => {
  if (selectedRows.value.length === 0) return
  await ElMessageBox.confirm('确定删除选中的订单吗？', '提示', { type: 'warning' })
  for (const row of selectedRows.value) {
    try {
      await deleteOrder(row.id)
    } catch (e) {}
  }
  ElMessage.success('删除成功')
  loadData()
}

const handleExport = () => {
  const data = tableData.value.map((x) => ({
    订单号: x.orderNo,
    车牌号: x.vehiclePlate,
    停车场: getLotName(x.lotId),
    开始时间: x.startTime,
    结束时间: x.endTime,
    总金额: x.totalAmount,
    优惠金额: x.discountAmount,
    实付金额: x.payAmount,
    状态: x.status,
    创建时间: x.createdAt
  }))
  const ws = XLSX.utils.json_to_sheet(data)
  const wb = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(wb, ws, 'Orders')
  const wbout = XLSX.write(wb, { bookType: 'xlsx', type: 'array' })
  saveAs(new Blob([wbout], { type: 'application/octet-stream' }), 'orders.xlsx')
}

const goQrVerify = () => {
  router.push('/qrcode/verify')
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

onMounted(() => {
  const lotIdFromQuery = route.query.lotId as string | undefined
  if (lotIdFromQuery) {
    searchForm.value.lotId = lotIdFromQuery
  }
  consumeOrdersRefreshFlag()
  loadLotNames()
  loadData()
})

onActivated(() => {
  if (consumeOrdersRefreshFlag()) {
    loadData()
  }
})
</script>
