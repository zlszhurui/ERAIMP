<script setup lang="ts">
import { useRoute } from 'vue-router'
const route = useRoute()
</script>

<template>
  <div class="app-container">
    <el-card shadow="never">
      <template #header>DAG 任务编排 (ID: {{ route.params.id || '新建' }})</template>
      <el-empty description="DAG 编辑器开发中" />
    </el-card>
  </div>
</template>
