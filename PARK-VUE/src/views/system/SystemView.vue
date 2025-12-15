<template>
  <div>
    <h2 class="text-2xl font-bold mb-4">系统设置</h2>
    <el-tabs v-model="active" @tab-change="onTabChange">
      <el-tab-pane label="权限管理" name="permissions" />
      <el-tab-pane label="角色与权限" name="roles" />
      <el-tab-pane label="运营商" name="operators" />
      <el-tab-pane label="审计日志" name="audit" />
    </el-tabs>
    <div class="mt-4">
      <router-view />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
const active = ref<'permissions' | 'roles' | 'operators' | 'audit'>('permissions')

watch(
  () => route.name,
  (name) => {
    if (name === 'system-permissions') active.value = 'permissions'
    else if (name === 'system-roles') active.value = 'roles'
    else if (name === 'system-operators') active.value = 'operators'
    else if (name === 'system-audit') active.value = 'audit'
  },
  { immediate: true }
)

const onTabChange = (name: string) => {
  router.push(`/system/${name}`)
}
</script>
