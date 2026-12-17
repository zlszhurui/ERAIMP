<script setup lang="ts">
import { useRoute } from 'vue-router'
const route = useRoute()
</script>

<template>
  <div class="app-container">
    <el-card shadow="never">
      <template #header>仿真推演 (Task ID: {{ route.params.id }})</template>
      <el-empty description="仿真推演页面开发中" />
    </el-card>
  </div>
</template>
