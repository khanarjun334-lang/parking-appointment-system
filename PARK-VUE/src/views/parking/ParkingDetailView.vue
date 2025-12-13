<template>
  <div>
    <h2 class="text-2xl font-bold mb-4">停车场详情</h2>
    <!-- Map integration will go here -->
    <div class="h-96 mb-4 rounded overflow-hidden shadow">
      <MapContainer />
    </div>
  </div>
</template>

<script setup lang="ts">
import MapContainer from '@/components/common/MapContainer.vue'
</script>
