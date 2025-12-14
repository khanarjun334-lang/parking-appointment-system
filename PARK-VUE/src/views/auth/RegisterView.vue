<template>
  <div class="register-container flex justify-center items-center h-screen bg-gray-100">
    <el-card class="w-96">
      <template #header>
        <h2 class="text-center text-xl font-bold">注册账号</h2>
      </template>
      <el-form :model="form" label-width="0">
        <el-form-item>
          <el-input v-model="form.username" placeholder="用户名" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" placeholder="密码" show-password />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.mobile" placeholder="手机号(可选)" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.registrationCode" placeholder="注册码(可选)" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="w-full" @click="handleRegister" :loading="loading">注册</el-button>
        </el-form-item>
        <div class="text-center text-sm">
          已有账号？
          <el-link type="primary" @click="$router.push('/login')">去登录</el-link>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { register } from '@/api/user'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const router = useRouter()
const form = ref({
  username: '',
  password: '',
  mobile: '',
  registrationCode: ''
})
const loading = ref(false)

const handleRegister = async () => {
  if (!form.value.username || !form.value.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    const res = await register(form.value)
    if (res.code === 200) {
      ElMessage.success('注册成功，请登录')
      router.push('/login')
    } else {
      ElMessage.error(res.message || '注册失败')
    }
  } catch (error) {
    // 错误在拦截器中统一处理
  } finally {
    loading.value = false
  }
}
</script>
