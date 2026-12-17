<script setup lang="ts">
import { useRoute } from 'vue-router'
const route = useRoute()
</script>

<template>
  <div class="app-container">
    <el-card shadow="never">
      <template #header>地图编辑器 (ID: {{ route.params.id || '新建' }})</template>
      <el-empty description="地图编辑器开发中" />
    </el-card>
  </div>
</template>
