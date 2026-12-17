<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Fold, Expand, ArrowDown } from '@element-plus/icons-vue'
import { useAppStore } from '@/stores/app'
import { useUserStore } from '@/stores/user'
import { logoutApi } from '@/api/auth'

defineOptions({
  name: 'LayoutIndex'
})

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()
const userStore = useUserStore()

const sidebarWidth = computed(() => (appStore.sidebarCollapsed ? '64px' : '210px'))

const activeMenu = computed(() => route.path)

const breadcrumbTitle = computed(() => (route.meta.title as string) || '')

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await logoutApi()
    userStore.clearToken()
    ElMessage.success('退出登录成功')
    router.push('/login')
  } catch {
    // 用户取消
  }
}
</script>

<template>
  <el-container class="layout-container">
    <el-aside :width="sidebarWidth" class="layout-aside">
      <div class="logo-container">
        <img src="@/assets/logo.svg" alt="logo" class="logo-img" />
        <span v-show="!appStore.sidebarCollapsed" class="logo-text">智能硬件管控平台</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="appStore.sidebarCollapsed"
        router
        class="layout-menu"
      >
        <el-menu-item index="/dashboard">
          <el-icon><Odometer /></el-icon>
          <template #title>仪表盘</template>
        </el-menu-item>

        <el-menu-item index="/devices">
          <el-icon><Cpu /></el-icon>
          <template #title>设备管理</template>
        </el-menu-item>

        <el-menu-item index="/adapters">
          <el-icon><Connection /></el-icon>
          <template #title>适配器管理</template>
        </el-menu-item>

        <el-menu-item index="/robot-control">
          <el-icon><Monitor /></el-icon>
          <template #title>机器狗控制</template>
        </el-menu-item>

        <el-menu-item index="/task">
          <el-icon><Document /></el-icon>
          <template #title>任务管理</template>
        </el-menu-item>

        <el-menu-item index="/map">
          <el-icon><Location /></el-icon>
          <template #title>地图管理</template>
        </el-menu-item>

        <el-menu-item index="/scheduling">
          <el-icon><SetUp /></el-icon>
          <template #title>调度管理</template>
        </el-menu-item>

        <el-menu-item index="/alarm">
          <el-icon><Bell /></el-icon>
          <template #title>告警中心</template>
        </el-menu-item>

        <el-menu-item index="/resource">
          <el-icon><Files /></el-icon>
          <template #title>资源管理</template>
        </el-menu-item>

        <el-menu-item index="/algorithm">
          <el-icon><DataAnalysis /></el-icon>
          <template #title>算法管理</template>
        </el-menu-item>

        <el-sub-menu index="video">
          <template #title>
            <el-icon><VideoCamera /></el-icon>
            <span>视频监控</span>
          </template>
          <el-menu-item index="/video/stream">实时监控</el-menu-item>
          <el-menu-item index="/video/playback">视频回放</el-menu-item>
        </el-sub-menu>

        <el-menu-item index="/nlp">
          <el-icon><ChatDotRound /></el-icon>
          <template #title>智能交互</template>
        </el-menu-item>

        <el-sub-menu index="system">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>系统管理</span>
          </template>
          <el-menu-item index="/system/user">用户管理</el-menu-item>
          <el-menu-item index="/system/role">角色管理</el-menu-item>
          <el-menu-item index="/system/menu">菜单管理</el-menu-item>
          <el-menu-item index="/system/dict">字典管理</el-menu-item>
          <el-menu-item index="/system/config">系统配置</el-menu-item>
          <el-menu-item index="/system/audit-log">审计日志</el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="layout-header">
        <div class="header-left">
          <el-icon class="hamburger-icon" @click="appStore.toggleSidebar">
            <Fold v-if="!appStore.sidebarCollapsed" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="breadcrumbTitle">{{ breadcrumbTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleLogout">
            <span class="user-info">
              {{ userStore.userInfo?.nickname || userStore.userInfo?.username || '管理员' }}
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="layout-main">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.layout-container {
  height: 100vh;
}

.layout-aside {
  background-color: #304156;
  transition: width 0.3s;
  overflow: hidden;
}

.logo-container {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 50px;
  padding: 10px;
  background-color: #2b3a4d;
  overflow: hidden;
}

.logo-img {
  width: 32px;
  height: 32px;
  flex-shrink: 0;
}

.logo-text {
  color: #fff;
  font-size: 14px;
  font-weight: bold;
  margin-left: 10px;
  white-space: nowrap;
}

.layout-menu {
  border-right: none;
  background-color: #304156;
}

.layout-menu :deep(.el-menu-item) {
  color: #bfcbd9;
}

.layout-menu :deep(.el-menu-item:hover) {
  background-color: #263445;
}

.layout-menu :deep(.el-menu-item.is-active) {
  color: #409eff;
  background-color: #1f2d3d;
}

.layout-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background-color: #fff;
  border-bottom: 1px solid #e6e6e6;
  padding: 0 20px;
  height: 50px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 15px;
}

.hamburger-icon {
  font-size: 20px;
  cursor: pointer;
  color: #5a5a5a;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  color: #5a5a5a;
  font-size: 14px;
}

.layout-main {
  background-color: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
