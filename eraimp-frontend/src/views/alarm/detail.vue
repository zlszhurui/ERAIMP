<script setup lang="ts">
import { useRoute, useRouter } from 'vue-router'
const route = useRoute()
const router = useRouter()
</script>

<template>
  <div class="app-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>告警详情 (ID: {{ route.params.id }})</span>
          <el-button size="small" @click="router.back()">返回</el-button>
        </div>
      </template>
      <el-empty description="告警详情页面开发中" />
    </el-card>
  </div>
</template>

<style scoped>
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
</style>
