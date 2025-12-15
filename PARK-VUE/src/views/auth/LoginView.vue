<template>
  <div class="login-container flex justify-center items-center h-screen bg-gray-100">
    <el-card class="w-96">
      <template #header>
        <h2 class="text-center text-xl font-bold">智能停车后台管理系统</h2>
      </template>
      <el-form :model="form" label-width="0">
        <el-form-item>
          <el-input v-model="form.username" placeholder="用户名" :prefix-icon="User" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" placeholder="密码" :prefix-icon="Lock" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="w-full" @click="handleLogin" :loading="loading">登录</el-button>
        </el-form-item>
        <div class="text-center text-sm">
          还没有账号？
          <el-link type="primary" @click="$router.push('/register')">去注册</el-link>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { User, Lock } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const form = ref({
  username: '',
  password: ''
})
const loading = ref(false)

const handleLogin = async () => {
  if (!form.value.username || !form.value.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  
  loading.value = true
  try {
    const success = await userStore.login(form.value)
    if (success) {
      ElMessage.success('登录成功')
      const defaultPath = userStore.roles.includes('operator') ? '/operator-dashboard' : '/dashboard'
      const redirect = (route.query.redirect as string) || defaultPath
      router.push(redirect)
    } else {
      ElMessage.error('登录失败')
    }
  } catch (error) {
    // Error handled in request interceptor
  } finally {
    loading.value = false
  }
}
</script>
