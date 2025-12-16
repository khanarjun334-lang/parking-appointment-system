<template>
  <div class="w-full h-full relative">
    <div id="map-container" class="w-full h-full bg-gray-100"></div>
    
    <!-- Search Box (only when not readonly) -->
    <div v-if="!readonly" class="absolute top-2 left-2 z-10 w-64">
      <el-input 
        id="map-search-input"
        v-model="searchKeyword" 
        placeholder="搜索地点..." 
        clearable
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      <div id="search-result-panel" class="absolute top-full left-0 w-full bg-white shadow mt-1 max-h-60 overflow-auto hidden"></div>
    </div>

    <div v-if="loading" class="absolute inset-0 flex items-center justify-center bg-gray-100 bg-opacity-75 z-20">
      <span class="text-gray-500">地图加载中...</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, watch, onUnmounted } from 'vue'
import AMapLoader from '@amap/amap-jsapi-loader'
import { Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const props = defineProps({
  center: {
    type: Array as () => number[], // [lng, lat]
    default: () => [109.119254, 21.473343] // Default Beihai
  },
  zoom: {
    type: Number,
    default: 13
  },
  readonly: {
    type: Boolean,
    default: true
  }
})

const emits = defineEmits(['select'])

const loading = ref(true)
const searchKeyword = ref('')
let map: any = null
let marker: any = null
let geocoder: any = null
let autoComplete: any = null
let placeSearch: any = null

onMounted(() => {
  initMap()
})

onUnmounted(() => {
  if (map) {
    map.destroy()
  }
})

// Watch for center changes to update marker
watch(() => props.center, (newVal) => {
  if (map && newVal && newVal.length === 2) {
    updateMarker(newVal)
    map.setCenter(newVal)
  }
})

const initMap = () => {
  // Configure Security Key
  (window as any)._AMapSecurityConfig = {
    securityJsCode: import.meta.env.VITE_AMAP_SECURITY_KEY,
  }

  AMapLoader.load({
    key: import.meta.env.VITE_AMAP_KEY,
    version: '2.0',
    plugins: ['AMap.Geocoder', 'AMap.AutoComplete', 'AMap.PlaceSearch', 'AMap.ToolBar', 'AMap.Scale'],
  })
    .then((AMap) => {
      loading.value = false
      map = new AMap.Map('map-container', {
        viewMode: '3D',
        zoom: props.zoom,
        center: props.center,
      })

      map.addControl(new AMap.ToolBar())
      map.addControl(new AMap.Scale())

      // Initial marker if center is provided and valid (not 0,0 usually)
      if (props.center && props.center[0] !== 0) {
        updateMarker(props.center)
      }

      if (!props.readonly) {
        // Click listener
        map.on('click', (e: any) => {
          const lng = e.lnglat.getLng()
          const lat = e.lnglat.getLat()
          handleSelect([lng, lat])
        })

        // Geocoder
        geocoder = new AMap.Geocoder({
          city: '全国'
        })

        // Search
        initSearch(AMap)
      }
    })
    .catch((e) => {
      loading.value = false
      console.error(e)
      ElMessage.error('地图加载失败')
    })
}

const updateMarker = (position: any) => {
  if (!map) return
  
  if (marker) {
    marker.setPosition(position)
  } else {
    marker = new (window as any).AMap.Marker({
      position: position,
      map: map
    })
  }
}

const handleSelect = (position: number[]) => {
  updateMarker(position)
  
  // Reverse Geocoding
  if (geocoder) {
    geocoder.getAddress(position, (status: string, result: any) => {
      if (status === 'complete' && result.regeocode) {
        const address = result.regeocode.formattedAddress
        emits('select', { lng: position[0], lat: position[1], address })
      } else {
        emits('select', { lng: position[0], lat: position[1], address: '' })
      }
    })
  } else {
    emits('select', { lng: position[0], lat: position[1], address: '' })
  }
}

const initSearch = (AMap: any) => {
  const autoOptions = {
    input: 'map-search-input'
  }
  autoComplete = new AMap.AutoComplete(autoOptions)
  
  autoComplete.on('select', (e: any) => {
    // e.poi contains location info
    if (e.poi.location) {
      const lng = e.poi.location.lng
      const lat = e.poi.location.lat
      map.setCenter([lng, lat])
      handleSelect([lng, lat])
    } else {
        // Sometimes location is missing, try placeSearch
        placeSearch = new AMap.PlaceSearch({
            map: map
        })
        placeSearch.search(e.poi.name)
    }
  })
}
</script>

<style scoped>
:deep(.el-input__wrapper) {
  box-shadow: 0 2px 6px rgba(0,0,0,0.1);
}
</style>
