<script setup lang="ts">
import { ref } from 'vue'

defineOptions({
  name: 'DashboardPage'
})

const stats = ref({
  total: 128,
  online: 96,
  offline: 32,
  alerts: 5
})

const statCards = ref([
  { title: '设备总数', value: 128, icon: 'Cpu', color: '#409EFF' },
  { title: '在线设备', value: 96, icon: 'Connection', color: '#67C23A' },
  { title: '离线设备', value: 32, icon: 'SwitchButton', color: '#F56C6C' },
  { title: '今日告警', value: 5, icon: 'Warning', color: '#E6A23C' }
])
</script>

<template>
  <div class="app-container">
    <el-row :gutter="20">
      <el-col v-for="card in statCards" :key="card.title" :xs="24" :sm="12" :lg="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-card-body">
            <div class="stat-icon" :style="{ backgroundColor: card.color }">
              <el-icon :size="28">
                <component :is="card.icon" />
              </el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ card.value }}</div>
              <div class="stat-title">{{ card.title }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card shadow="never">
          <template #header>
            <span>系统概览</span>
          </template>
          <el-descriptions :column="3" border>
            <el-descriptions-item label="平台名称">智能硬件管控平台</el-descriptions-item>
            <el-descriptions-item label="版本号">v1.0.0</el-descriptions-item>
            <el-descriptions-item label="运行状态">
              <el-tag type="success">正常运行</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="设备总数">{{ stats.total }}</el-descriptions-item>
            <el-descriptions-item label="在线率">{{ ((stats.online / stats.total) * 100).toFixed(1) }}%</el-descriptions-item>
            <el-descriptions-item label="今日告警">{{ stats.alerts }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.stat-card {
  margin-bottom: 20px;
}

.stat-card-body {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 56px;
  height: 56px;
  border-radius: 8px;
  color: #fff;
  flex-shrink: 0;
}

.stat-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.stat-title {
  font-size: 14px;
  color: #909399;
}
</style>
