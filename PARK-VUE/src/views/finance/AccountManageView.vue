<template>
  <div class="account-manage">
    <!-- 账户概览卡片 - 使用Element浅色背景 -->
    <div class="overview-cards">
      <el-row :gutter="16">
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card" style="background: #ecf5ff; border-color: #b3d8ff;">
            <div class="stat-content">
              <div class="stat-label" style="color: #409eff;">平台账户余额</div>
              <div class="stat-value" style="color: #409eff;">¥{{ formatMoney(overview.platformBalance) }}</div>
              <div class="stat-sub">&nbsp;</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card" style="background: #fdf6ec; border-color: #f5dab1;">
            <div class="stat-content">
              <div class="stat-label" style="color: #e6a23c;">运营商账户总额</div>
              <div class="stat-value" style="color: #e6a23c;">¥{{ formatMoney(overview.totalOperatorBalance) }}</div>
              <div class="stat-sub">共 {{ overview.operatorCount }} 家运营商</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card" style="background: #f0f9eb; border-color: #c2e7b0;">
            <div class="stat-content">
              <div class="stat-label" style="color: #67c23a;">用户充值总额</div>
              <div class="stat-value" style="color: #67c23a;">¥{{ formatMoney(overview.totalUserRecharge) }}</div>
              <div class="stat-sub">共 {{ overview.rechargeCount }} 笔</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card" style="background: #fef0f0; border-color: #fbc4c4;">
            <div class="stat-content">
              <div class="stat-label" style="color: #f56c6c;">平台冻结金额</div>
              <div class="stat-value" style="color: #f56c6c;">¥{{ formatMoney(overview.platformFrozenAmount) }}</div>
              <div class="stat-sub">&nbsp;</div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 标签页 -->
    <el-card shadow="never">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <!-- 用户充值记录 -->
        <el-tab-pane label="用户交易记录" name="userTransactions">
          <div class="filter-bar">
            <el-select v-model="userFilter.type" placeholder="交易类型" clearable style="width: 120px" @change="loadUserTransactions">
              <el-option label="全部" value="" />
              <el-option label="充值" value="recharge" />
              <el-option label="支付" value="payment" />
              <el-option label="退款" value="refund" />
              <el-option label="补缴" value="surcharge" />
            </el-select>
            <el-input v-model="userFilter.userId" placeholder="用户ID" clearable style="width: 120px" @change="loadUserTransactions" />
            <el-button type="primary" @click="loadUserTransactions">搜索</el-button>
          </div>
          <el-table :data="userTransactions" v-loading="loading" stripe>
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="userId" label="用户ID" width="80" />
            <el-table-column prop="transType" label="类型" width="80">
              <template #default="{ row }">
                <el-tag size="small" :type="getTransTypeTag(row.transType)">{{ getTransTypeLabel(row.transType) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="amount" label="金额" width="100">
              <template #default="{ row }">
                <span :style="{ color: row.amount >= 0 ? '#67c23a' : '#f56c6c' }">
                  {{ row.amount >= 0 ? '+' : '' }}¥{{ formatMoney(row.amount) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="balanceBefore" label="交易前" width="100">
              <template #default="{ row }">¥{{ formatMoney(row.balanceBefore) }}</template>
            </el-table-column>
            <el-table-column prop="balanceAfter" label="交易后" width="100">
              <template #default="{ row }">¥{{ formatMoney(row.balanceAfter) }}</template>
            </el-table-column>
            <el-table-column prop="channel" label="渠道" width="80" />
            <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
            <el-table-column prop="createdAt" label="时间" width="160" />
          </el-table>
          <div class="pagination-wrap">
            <el-pagination
              v-model:current-page="userPagination.current"
              v-model:page-size="userPagination.size"
              :total="userPagination.total"
              :page-sizes="[10, 20, 50]"
              layout="total, sizes, prev, pager, next"
              @size-change="loadUserTransactions"
              @current-change="loadUserTransactions"
            />
          </div>
        </el-tab-pane>

        <!-- 平台账户流水 -->
        <el-tab-pane label="平台账户流水" name="platformTransactions">
          <el-table :data="platformTransactions" v-loading="loading" stripe>
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="transType" label="类型" width="120">
              <template #default="{ row }">
                <el-tag size="small" :type="getPlatformTransTypeTag(row.transType)">{{ row.transType }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="amount" label="金额" width="120">
              <template #default="{ row }">
                <span :style="{ color: row.amount >= 0 ? '#67c23a' : '#f56c6c' }">
                  {{ row.amount >= 0 ? '+' : '' }}¥{{ formatMoney(row.amount) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="balanceAfter" label="余额" width="120">
              <template #default="{ row }">¥{{ formatMoney(row.balanceAfter) }}</template>
            </el-table-column>
            <el-table-column prop="orderNo" label="订单号" width="180" show-overflow-tooltip />
            <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
            <el-table-column prop="createdAt" label="时间" width="160" />
          </el-table>
          <div class="pagination-wrap">
            <el-pagination
              v-model:current-page="platformPagination.current"
              v-model:page-size="platformPagination.size"
              :total="platformPagination.total"
              :page-sizes="[10, 20, 50]"
              layout="total, sizes, prev, pager, next"
              @size-change="loadPlatformTransactions"
              @current-change="loadPlatformTransactions"
            />
          </div>
        </el-tab-pane>

        <!-- 运营商账户 -->
        <el-tab-pane label="运营商账户" name="operatorAccounts">
          <el-table :data="operatorAccounts" v-loading="loading" stripe>
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="operatorName" label="运营商" min-width="180" />
            <el-table-column prop="balance" label="账户余额" width="130">
              <template #default="{ row }">
                <span style="color: #67c23a; font-weight: 500">¥{{ formatMoney(row.balance) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="frozenAmount" label="冻结金额" width="120">
              <template #default="{ row }">¥{{ formatMoney(row.frozenAmount) }}</template>
            </el-table-column>
            <el-table-column prop="settlementRatio" label="分账比例" width="100">
              <template #default="{ row }">{{ (row.settlementRatio * 100).toFixed(0) }}%</template>
            </el-table-column>
            <el-table-column prop="updatedAt" label="更新时间" width="160" />
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="viewOperatorTransactions(row)">查看流水</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination-wrap">
            <el-pagination
              v-model:current-page="operatorPagination.current"
              v-model:page-size="operatorPagination.size"
              :total="operatorPagination.total"
              :page-sizes="[10, 20, 50]"
              layout="total, sizes, prev, pager, next"
              @size-change="loadOperatorAccounts"
              @current-change="loadOperatorAccounts"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 运营商流水弹窗 -->
    <el-dialog v-model="operatorDialogVisible" :title="`${currentOperator?.operatorName} - 账户流水`" width="800px">
      <el-table :data="operatorTransactions" v-loading="operatorLoading" stripe max-height="400">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="transType" label="类型" width="120" />
        <el-table-column prop="amount" label="金额" width="120">
          <template #default="{ row }">
            <span :style="{ color: row.amount >= 0 ? '#67c23a' : '#f56c6c' }">
              {{ row.amount >= 0 ? '+' : '' }}¥{{ formatMoney(row.amount) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="balanceAfter" label="余额" width="120">
          <template #default="{ row }">¥{{ formatMoney(row.balanceAfter) }}</template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
        <el-table-column prop="createdAt" label="时间" width="160" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import {
  getAccountOverview,
  getUserTransactions,
  getPlatformTransactions,
  getOperatorAccounts,
  getOperatorTransactions,
  type AccountOverview,
  type UserTransaction,
  type AccountTransaction,
  type OperatorAccount
} from '@/api/account'

const loading = ref(false)
const activeTab = ref('userTransactions')

const overview = reactive<AccountOverview>({
  platformBalance: 0,
  platformFrozenAmount: 0,
  totalOperatorBalance: 0,
  operatorCount: 0,
  totalUserRecharge: 0,
  rechargeCount: 0
})

const userTransactions = ref<UserTransaction[]>([])
const userFilter = reactive({ type: '', userId: '' })
const userPagination = reactive({ current: 1, size: 10, total: 0 })

const platformTransactions = ref<AccountTransaction[]>([])
const platformPagination = reactive({ current: 1, size: 10, total: 0 })

const operatorAccounts = ref<OperatorAccount[]>([])
const operatorPagination = reactive({ current: 1, size: 10, total: 0 })

const operatorDialogVisible = ref(false)
const operatorLoading = ref(false)
const currentOperator = ref<OperatorAccount | null>(null)
const operatorTransactions = ref<AccountTransaction[]>([])

const formatMoney = (value: number) => (value || 0).toFixed(2)

const getTransTypeLabel = (type: string) => {
  const map: Record<string, string> = { recharge: '充值', payment: '支付', refund: '退款', surcharge: '补缴' }
  return map[type] || type
}

const getTransTypeTag = (type: string) => {
  const map: Record<string, string> = { recharge: 'success', payment: 'warning', refund: 'info', surcharge: 'danger' }
  return map[type] || ''
}

const getPlatformTransTypeTag = (type: string) => {
  if (type.includes('payment') || type.includes('入账')) return 'success'
  if (type.includes('settlement') || type.includes('分账')) return 'warning'
  return ''
}

const loadOverview = async () => {
  try {
    const res = await getAccountOverview()
    if (res.data.code === 200) Object.assign(overview, res.data.data)
  } catch (e) { console.error('加载概览失败', e) }
}

const loadUserTransactions = async () => {
  loading.value = true
  try {
    const res = await getUserTransactions({
      current: userPagination.current,
      size: userPagination.size,
      type: userFilter.type || undefined,
      userId: userFilter.userId ? Number(userFilter.userId) : undefined
    })
    if (res.data.code === 200) {
      userTransactions.value = res.data.data.records
      userPagination.total = res.data.data.total
    }
  } catch (e) { console.error('加载失败', e) }
  finally { loading.value = false }
}

const loadPlatformTransactions = async () => {
  loading.value = true
  try {
    const res = await getPlatformTransactions({ current: platformPagination.current, size: platformPagination.size })
    if (res.data.code === 200) {
      platformTransactions.value = res.data.data.records
      platformPagination.total = res.data.data.total
    }
  } catch (e) { console.error('加载失败', e) }
  finally { loading.value = false }
}

const loadOperatorAccounts = async () => {
  loading.value = true
  try {
    const res = await getOperatorAccounts({ current: operatorPagination.current, size: operatorPagination.size })
    if (res.data.code === 200) {
      operatorAccounts.value = res.data.data.records
      operatorPagination.total = res.data.data.total
    }
  } catch (e) { console.error('加载失败', e) }
  finally { loading.value = false }
}

const viewOperatorTransactions = async (operator: OperatorAccount) => {
  currentOperator.value = operator
  operatorDialogVisible.value = true
  operatorLoading.value = true
  try {
    const res = await getOperatorTransactions(operator.operatorId, { current: 1, size: 50 })
    if (res.data.code === 200) operatorTransactions.value = res.data.data.records
  } catch (e) { console.error('加载失败', e) }
  finally { operatorLoading.value = false }
}

const handleTabChange = (tab: string) => {
  if (tab === 'userTransactions') loadUserTransactions()
  else if (tab === 'platformTransactions') loadPlatformTransactions()
  else if (tab === 'operatorAccounts') loadOperatorAccounts()
}

onMounted(() => { loadOverview(); loadUserTransactions() })
</script>

<style scoped>
.account-manage { padding: 20px; }
.overview-cards { margin-bottom: 20px; }
.stat-card { border-radius: 8px; }
.stat-card :deep(.el-card__body) { padding: 16px 20px; }
.stat-content { text-align: center; min-height: 80px; display: flex; flex-direction: column; justify-content: center; }
.stat-label { font-size: 14px; margin-bottom: 8px; }
.stat-value { font-size: 28px; font-weight: 600; }
.stat-sub { font-size: 12px; color: #909399; margin-top: 4px; height: 18px; }
.filter-bar { display: flex; gap: 12px; margin-bottom: 16px; }
.pagination-wrap { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
