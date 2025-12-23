<template>
  <div class="common-layout h-screen flex">
    <el-container class="h-full">
      <el-aside width="200px" class="bg-slate-800 text-white flex flex-col transition-all duration-300">
        <div class="h-16 flex items-center justify-center font-bold text-xl border-b border-slate-700">
          PARK VUE
        </div>
        <el-menu
          router
          :default-active="$route.path"
          background-color="#1e293b"
          text-color="#fff"
          active-text-color="#409EFF"
          class="border-none flex-1"
        >
          <el-menu-item v-if="!isOperator" index="/dashboard">
            <el-icon><Odometer /></el-icon>
            <span>控制台</span>
          </el-menu-item>
          <el-menu-item v-else index="/operator/dashboard">
            <el-icon><Odometer /></el-icon>
            <span>运营看板</span>
          </el-menu-item>
          <el-sub-menu v-if="!isOperator" index="/parking">
            <template #title>
              <el-icon><Location /></el-icon>
              <span>停车场管理</span>
            </template>
            <el-menu-item index="/parking/list">停车场列表</el-menu-item>
            <el-menu-item index="/parking/approval">审核申请</el-menu-item>
          </el-sub-menu>
          <el-menu-item index="/orders">
            <el-icon><List /></el-icon>
            <span>订单管理</span>
          </el-menu-item>
          <el-menu-item index="/verification">
            <el-icon><Checked /></el-icon>
            <span>停车核销</span>
          </el-menu-item>
          <el-menu-item v-if="!isOperator" index="/users">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          <el-sub-menu v-if="!isOperator" index="/marketing">
            <template #title>
              <el-icon><Present /></el-icon>
              <span>营销管理</span>
            </template>
            <el-menu-item index="/marketing/coupons">优惠券</el-menu-item>
            <el-menu-item index="/marketing/rules">计费规则</el-menu-item>
          </el-sub-menu>
          <el-sub-menu index="/finance">
            <template #title>
              <el-icon><Wallet /></el-icon>
              <span>财务管理</span>
            </template>
            <el-menu-item v-if="!isOperator" index="/finance/accounts">账户管理</el-menu-item>
            <el-menu-item index="/finance/settlements">分账记录</el-menu-item>
          </el-sub-menu>
          <el-sub-menu v-if="!isOperator" index="/system">
            <template #title>
              <el-icon><Setting /></el-icon>
              <span>系统设置</span>
            </template>
            <el-menu-item index="/system/operators">运营商管理</el-menu-item>
            <el-menu-item index="/system/roles">角色权限</el-menu-item>
            <el-menu-item index="/system/permissions">权限管理</el-menu-item>
            <el-menu-item index="/system/audit">审计日志</el-menu-item>
          </el-sub-menu>
        </el-menu>
      </el-aside>
      <el-container>
        <el-header class="bg-white border-b flex items-center justify-between px-4">
          <div class="flex items-center">
            <el-breadcrumb separator="/">
              <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
              <el-breadcrumb-item>{{ $route.name }}</el-breadcrumb-item>
            </el-breadcrumb>
          </div>
          <div class="flex items-center gap-4">
            <el-dropdown>
              <span class="el-dropdown-link flex items-center cursor-pointer">
                {{ userTitle }} <el-icon class="el-icon--right"><arrow-down /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item>个人资料</el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>
        <el-main class="bg-gray-50 p-4">
          <router-view v-slot="{ Component }">
            <transition name="fade" mode="out-in">
              <component :is="Component" />
            </transition>
          </router-view>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { Odometer, Location, List, User, Present, Setting, ArrowDown, Wallet, Checked } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const isOperator = userStore.hasRole('operator')
const userTitle = isOperator ? (userStore.userInfo?.nickname || '运营商管理员') : (userStore.userInfo?.nickname || '系统管理员')

const handleLogout = async () => {
  await userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
