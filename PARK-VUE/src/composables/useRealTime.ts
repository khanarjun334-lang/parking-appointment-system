import { ref, onMounted, onUnmounted } from 'vue'

export function useRealTime<T>(fetchFn: () => Promise<T>, interval = 5000) {
  const data = ref<T | null>(null)
  let timer: any = null

  const fetchData = async () => {
    try {
      const result = await fetchFn()
      data.value = result as any
    } catch (e) {
      console.error('Real-time fetch error', e)
    }
  }

  onMounted(() => {
    fetchData()
    timer = setInterval(fetchData, interval)
  })

  onUnmounted(() => {
    if (timer) clearInterval(timer)
  })

  return { data, fetchData }
}
