<script setup lang="ts">
import { useRoute } from 'vue-router'
const route = useRoute()
</script>

<template>
  <div class="app-container">
    <el-card shadow="never">
      <template #header>地图版本 (Map ID: {{ route.params.id }})</template>
      <el-empty description="地图版本页面开发中" />
    </el-card>
  </div>
</template>
