<template>
  <div class="w-full h-full relative">
    <div id="map-marker-container" class="w-full h-full bg-gray-100"></div>
    <div v-if="loading" class="absolute inset-0 flex items-center justify-center bg-gray-100 bg-opacity-75 z-20">
      <span class="text-gray-500">地图加载中...</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, watch, onUnmounted } from 'vue'
import AMapLoader from '@amap/amap-jsapi-loader'
import { ElMessage } from 'element-plus'

interface MarkerPoint {
  id: number;
  lng: number;
  lat: number;
  title: string;
  status: number; // 1: enabled, 0: disabled
}

const props = defineProps({
  center: {
    type: Array as () => number[],
    default: () => [109.119254, 21.473343]
  },
  zoom: {
    type: Number,
    default: 10
  },
  markers: {
    type: Array as () => MarkerPoint[],
    default: () => []
  }
})

const loading = ref(true)
let map: any = null
let markerInstances: any[] = []

onMounted(() => {
  initMap()
})

onUnmounted(() => {
  if (map) {
    map.destroy()
  }
})

watch(() => props.markers, () => {
  if (map) {
    updateMarkers()
  }
}, { deep: true })

const initMap = () => {
  (window as any)._AMapSecurityConfig = {
    securityJsCode: import.meta.env.VITE_AMAP_SECURITY_KEY,
  }

  AMapLoader.load({
    key: import.meta.env.VITE_AMAP_KEY,
    version: '2.0',
    plugins: ['AMap.ToolBar', 'AMap.Scale', 'AMap.MarkerClusterer'],
  })
    .then((AMap) => {
      loading.value = false
      map = new AMap.Map('map-marker-container', {
        viewMode: '3D',
        zoom: props.zoom,
        center: props.center,
      })

      map.addControl(new AMap.ToolBar())
      map.addControl(new AMap.Scale())

      updateMarkers()
    })
    .catch((e) => {
      loading.value = false
      console.error(e)
      ElMessage.error('地图加载失败')
    })
}

const updateMarkers = () => {
  if (!map || !window.AMap) return

  // Clear existing markers
  map.remove(markerInstances)
  markerInstances = []

  props.markers.forEach(point => {
    if (!point.lng || !point.lat) return

    const marker = new window.AMap.Marker({
      position: [point.lng, point.lat],
      title: point.title,
      // Different icon for enabled/disabled could be added here
      content: `<div class="custom-marker" style="
        background-color: ${point.status === 1 ? '#67C23A' : '#909399'};
        width: 24px; 
        height: 24px; 
        border-radius: 50%; 
        border: 2px solid white; 
        box-shadow: 0 2px 4px rgba(0,0,0,0.3);
        display: flex;
        align-items: center;
        justify-content: center;
        color: white;
        font-size: 12px;
        cursor: pointer;
      ">P</div>`,
      offset: new window.AMap.Pixel(-12, -12)
    })

    // Info Window
    const infoWindow = new window.AMap.InfoWindow({
      content: `
        <div style="padding: 4px;">
          <h4 style="font-weight: bold; margin-bottom: 4px;">${point.title}</h4>
          <div style="font-size: 12px; color: #666;">
            状态: ${point.status === 1 ? '<span style="color: #67C23A">运营中</span>' : '<span style="color: #909399">暂停/审核中</span>'}
          </div>
        </div>
      `,
      offset: new window.AMap.Pixel(0, -15)
    })

    marker.on('click', () => {
      infoWindow.open(map, marker.getPosition())
    })

    marker.setMap(map)
    markerInstances.push(marker)
  })
  
  // Auto fit view to show all markers
  if (markerInstances.length > 0) {
    map.setFitView(markerInstances)
  }
}
</script>
