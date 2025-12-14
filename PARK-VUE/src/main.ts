import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import 'element-plus/theme-chalk/dark/css-vars.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

import App from './App.vue'
import router from './router'

import './assets/main.css'
import './assets/tailwind.css'

const app = createApp(App)

app.use(createPinia())
app.use(router)
app.use(ElementPlus)

// Register all icons globally
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.config.errorHandler = (err) => {
  console.error(err)
  ElMessage.error('页面出现错误，请重试或联系管理员')
}
window.addEventListener('unhandledrejection', (event: PromiseRejectionEvent) => {
  console.error(event.reason)
  const msg = (event.reason && (event.reason.message || event.reason.msg)) || '请求异常，请稍后重试'
  ElMessage.error(msg)
})

app.mount('#app')
