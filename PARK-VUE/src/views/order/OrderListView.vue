<template>
  <div>
    <h2 class="text-2xl font-bold mb-4">订单列表</h2>
    <el-card>
      <el-table :data="tableData" style="width: 100%" v-loading="loading">
        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column prop="vehiclePlate" label="车牌号" />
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
          :page-sizes="[10, 20, 50]"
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
import { ref, onMounted } from 'vue'
import { getOrdersPage, cancelOrder } from '@/api/order'
import type { Reservation } from '@/types'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref<Reservation[]>([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const loadData = async () => {
  loading.value = true
  try {
    const res = await getOrdersPage({
      current: currentPage.value,
      size: pageSize.value
    })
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

const handleSizeChange = (val: number) => {
  pageSize.value = val
  loadData()
}

const handleCurrentChange = (val: number) => {
  currentPage.value = val
  loadData()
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

onMounted(() => {
  loadData()
})
</script>
