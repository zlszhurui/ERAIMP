<script setup lang="ts">
</script>

<template>
  <div class="app-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>算法模型管理</span>
          <el-button type="primary" size="small" icon="Upload">上传模型</el-button>
        </div>
      </template>
      <el-empty description="暂无算法模型数据" />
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
