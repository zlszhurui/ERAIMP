<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  getDevicesApi
} from '@/api/device'
import {
  getRobotHealthApi,
  getRobotStatusApi,
  getRobotBatteryApi,
  getRobotLocationApi,
  controlActionApi,
  joystickApi,
  ttsApi,
  navigateApi,
  cancelNavigationApi,
  startSlamApi,
  completeSlamApi,
  cancelSlamApi,
  startPatrolApi,
  stopPatrolApi,
  setRgbLightApi,
  setHeadlightApi
} from '@/api/robot'
import type { Device } from '@/types/device'

defineOptions({ name: 'RobotControl' })

const route = useRoute()
const loading = ref(false)
const devices = ref<Device[]>([])
const selectedDeviceId = ref<number | undefined>()

// 状态数据
const robotState = reactive({
  online: false,
  battery: 0,
  charging: false,
  posX: 0,
  posY: 0,
  posTheta: 0,
  actionState: '',
  temperature: 0,
  uptime: ''
})

// TTS
const ttsText = ref('')

// 导航
const navTarget = reactive({ x: 0, y: 0, theta: 0, mapId: '' })

// SLAM
const slamMapId = ref('')

// 灯光
const rgbColor = ref('#00ff00')
const rgbBrightness = ref(50)
const headlightBrightness = ref(0)

// 方向摇杆
const joystick = reactive({ x: 0, y: 0 })
const joystickActive = ref(false)

const deviceId = computed(() => {
  if (selectedDeviceId.value) return selectedDeviceId.value
  const id = route.params.id || route.query.deviceId
  return id ? Number(id) : undefined
})

const robotActions = [
  { cmd: 'stand', label: '站立', icon: '🧍', color: '#409EFF' },
  { cmd: 'sit', label: '趴下', icon: '🦮', color: '#67C23A' },
  { cmd: 'sit_down', label: '坐下', icon: '🐕', color: '#E6A23C' },
  { cmd: 'stop', label: '停止', icon: '⏹️', color: '#F56C6C' },
  { cmd: 'emergency_stop', label: '急停', icon: '🛑', color: '#F56C6C' },
  { cmd: 'greet', label: '打招呼', icon: '👋', color: '#409EFF' },
  { cmd: 'dance', label: '舞蹈1', icon: '💃', color: '#9B59B6' },
  { cmd: 'dance2', label: '舞蹈2', icon: '🕺', color: '#9B59B6' },
  { cmd: 'stretch', label: '伸懒腰', icon: '🤸', color: '#3498DB' },
  { cmd: 'finger_heart', label: '比心', icon: '💕', color: '#E91E63' },
  { cmd: 'happy', label: '开心', icon: '😊', color: '#FF9800' },
  { cmd: 'jump_forward', label: '前跳', icon: '🦘', color: '#FF5722' },
  { cmd: 'leap', label: '扑人', icon: '🤗', color: '#795548' },
  { cmd: 'stand_erect', label: '直立', icon: '🧍', color: '#607D8B' },
  { cmd: 'walk_upside_down', label: '倒立', icon: '🤸', color: '#7B68EE' },
  { cmd: 'follow_me', label: '跟随模式', icon: '👣', color: '#00BCD4' },
  { cmd: 'trip_start', label: '自主出行', icon: '🚶', color: '#009688' }
]

const batteryColor = computed(() => {
  if (robotState.battery > 50) return '#67C23A'
  if (robotState.battery > 20) return '#E6A23C'
  return '#F56C6C'
})

const loadDevices = async () => {
  try {
    const res = await getDevicesApi({ pageNum: 1, pageSize: 100, deviceType: 'robot' } as any)
    devices.value = res.rows || []
    if (!deviceId.value && devices.value.length > 0) {
      selectedDeviceId.value = devices.value[0].id
    }
  } catch {
    // handled
  }
}

const refreshStatus = async () => {
  if (!deviceId.value) return
  try {
    const [health, status, battery, location] = await Promise.all([
      getRobotHealthApi(deviceId.value).catch(() => null),
      getRobotStatusApi(deviceId.value).catch(() => null),
      getRobotBatteryApi(deviceId.value).catch(() => null),
      getRobotLocationApi(deviceId.value).catch(() => null)
    ])

    if (health) {
      robotState.online = (health as any)?.data?.status === 1 || (health as any)?.data?.status === 'HEALTHY'
    }
    if (battery?.data?.data) {
      const b = (battery as any).data.data
      robotState.battery = b.battery_percent || b.percent || b.level || 0
      robotState.charging = b.charging || b.is_charging || false
    }
    if (location?.data?.data) {
      const loc = (location as any).data.data
      robotState.posX = loc.x || 0
      robotState.posY = loc.y || 0
      robotState.posTheta = loc.theta || 0
    }
    if (status?.data?.data) {
      const s = (status as any).data.data
      robotState.actionState = s.action_state || s.state || ''
    }
  } catch {
    // handled
  }
}

const handleAction = async (cmd: string) => {
  if (!deviceId.value) return ElMessage.warning('请先选择设备')
  loading.value = true
  try {
    const params = cmd === 'follow_me' || cmd === 'trip_start' ? { mode: 'on' } : {}
    await controlActionApi(deviceId.value, cmd, params)
    ElMessage.success(`执行: ${cmd}`)
  } catch {
    // handled
  } finally {
    loading.value = false
  }
}

const handleJoystick = async (x: number, y: number) => {
  if (!deviceId.value) return
  try {
    await joystickApi(deviceId.value, x, y)
  } catch {
    // handled
  }
}

// 摇杆控制
const handleJoystickStart = () => { joystickActive.value = true }
const handleJoystickEnd = async () => {
  joystickActive.value = false
  joystick.x = 0
  joystick.y = 0
  if (deviceId.value) {
    try { await joystickApi(deviceId.value, 0, 0) } catch {}
  }
}

let joystickThrottle: any = null
const handleJoystickMove = (event: MouseEvent | TouchEvent) => {
  if (!joystickActive.value) return
  const target = event.currentTarget as HTMLElement
  const rect = target.getBoundingClientRect()
  const cx = rect.left + rect.width / 2
  const cy = rect.top + rect.height / 2
  const clientX = 'touches' in event ? event.touches[0].clientX : (event as MouseEvent).clientX
  const clientY = 'touches' in event ? event.touches[0].clientY : (event as MouseEvent).clientY
  let dx = (clientX - cx) / (rect.width / 2)
  let dy = (clientY - cy) / (rect.height / 2)
  const mag = Math.sqrt(dx * dx + dy * dy)
  if (mag > 1) { dx /= mag; dy /= mag }
  joystick.x = Math.round(dx * 100) / 100
  joystick.y = Math.round(-dy * 100) / 100

  clearTimeout(joystickThrottle)
  joystickThrottle = setTimeout(() => handleJoystick(joystick.x, joystick.y), 100)
}

const handleTts = async () => {
  if (!deviceId.value || !ttsText.value.trim()) return
  try {
    await ttsApi(deviceId.value, ttsText.value)
    ElMessage.success('语音播报已发送')
    ttsText.value = ''
  } catch {}
}

const handleNavigate = async () => {
  if (!deviceId.value) return
  try {
    await navigateApi(deviceId.value, navTarget.mapId, { x: navTarget.x, y: navTarget.y, theta: navTarget.theta })
    ElMessage.success('导航任务已下发')
  } catch {}
}

const handleCancelNav = async () => {
  if (!deviceId.value) return
  try {
    await cancelNavigationApi(deviceId.value)
    ElMessage.success('导航已取消')
  } catch {}
}

const handleSlam = async (action: 'start' | 'complete' | 'cancel') => {
  if (!deviceId.value) return
  try {
    if (action === 'start') {
      await startSlamApi(deviceId.value, slamMapId.value)
      ElMessage.success('建图已开始')
    } else if (action === 'complete') {
      await completeSlamApi(deviceId.value, slamMapId.value)
      ElMessage.success('建图已完成')
    } else {
      await cancelSlamApi(deviceId.value)
      ElMessage.success('建图已取消')
    }
  } catch {}
}

const handlePatrol = async (action: 'start' | 'stop') => {
  if (!deviceId.value) return
  try {
    if (action === 'start') { await startPatrolApi(deviceId.value); ElMessage.success('巡逻已启动') }
    else { await stopPatrolApi(deviceId.value); ElMessage.success('巡逻已停止') }
  } catch {}
}

const handleRgbLight = async () => {
  if (!deviceId.value) return
  try {
    const hex = rgbColor.value.replace('#', '')
    const r = parseInt(hex.substring(0, 2), 16)
    const g = parseInt(hex.substring(2, 4), 16)
    const b = parseInt(hex.substring(4, 6), 16)
    await setRgbLightApi(deviceId.value, { mode: 'custom', color: [r, g, b], brightness: rgbBrightness.value })
    ElMessage.success('RGB灯光已设置')
  } catch {}
}

const handleHeadlight = async () => {
  if (!deviceId.value) return
  try {
    await setHeadlightApi(deviceId.value, headlightBrightness.value)
    ElMessage.success('照明灯已设置')
  } catch {}
}

let statusTimer: ReturnType<typeof setInterval> | null = null

onMounted(async () => {
  await loadDevices()
  if (deviceId.value) refreshStatus()
  statusTimer = setInterval(refreshStatus, 5000)
})

onUnmounted(() => {
  if (statusTimer) clearInterval(statusTimer)
})
</script>

<template>
  <div class="robot-control-page">
    <!-- 顶部设备选择 -->
    <el-card shadow="never" class="header-card">
      <div class="header-row">
        <el-select v-model="selectedDeviceId" placeholder="选择机器狗" style="width: 240px" @change="refreshStatus">
          <el-option v-for="d in devices" :key="d.id" :label="d.deviceName + ' (' + d.deviceCode + ')'" :value="d.id" />
        </el-select>
        <el-tag :type="robotState.online ? 'success' : 'danger'" size="large">
          {{ robotState.online ? '在线' : '离线' }}
        </el-tag>
        <el-button :icon="'Refresh'" @click="refreshStatus" circle />
      </div>
    </el-card>

    <el-row :gutter="16" v-loading="loading">
      <!-- 左侧：状态面板 -->
      <el-col :span="6">
        <el-card shadow="never" class="status-card">
          <template #header><span>机器人状态</span></template>
          <div class="status-list">
            <div class="status-item">
              <span class="label">电量</span>
              <div class="value-row">
                <el-progress :percentage="robotState.battery" :color="batteryColor" :stroke-width="16" :text-inside="true" style="flex: 1" />
                <el-tag v-if="robotState.charging" type="success" size="small">充电中</el-tag>
              </div>
            </div>
            <el-divider />
            <div class="status-item">
              <span class="label">位置 X</span>
              <span class="value">{{ robotState.posX.toFixed(2) }} m</span>
            </div>
            <div class="status-item">
              <span class="label">位置 Y</span>
              <span class="value">{{ robotState.posY.toFixed(2) }} m</span>
            </div>
            <div class="status-item">
              <span class="label">朝向</span>
              <span class="value">{{ (robotState.posTheta * 180 / Math.PI).toFixed(1) }}°</span>
            </div>
            <el-divider />
            <div class="status-item">
              <span class="label">动作状态</span>
              <el-tag size="small">{{ robotState.actionState || '空闲' }}</el-tag>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 中间：摇杆 + 动作 -->
      <el-col :span="12">
        <el-card shadow="never" class="control-card">
          <template #header><span>运动控制</span></template>

          <!-- 方向摇杆 -->
          <div class="joystick-section">
            <div class="joystick-area"
              @mousedown="handleJoystickStart"
              @mouseup="handleJoystickEnd"
              @mouseleave="handleJoystickEnd"
              @mousemove="handleJoystickMove"
              @touchstart.prevent="handleJoystickStart"
              @touchend.prevent="handleJoystickEnd"
              @touchmove.prevent="handleJoystickMove"
            >
              <div class="joystick-base">
                <div class="joystick-knob" :style="{ left: `${50 + joystick.x * 45}%`, top: `${50 - joystick.y * 45}%` }" />
                <div class="joystick-cross" />
              </div>
            </div>
            <div class="joystick-info">
              <div>X: {{ (joystick.x * 100).toFixed(0) }}</div>
              <div>Y: {{ (joystick.y * 100).toFixed(0) }}</div>
            </div>
          </div>

          <!-- 快速方向按钮 -->
          <div class="quick-direction">
            <el-button type="primary" size="large" @click="handleAction('move_forward')">前进</el-button>
            <el-button type="primary" size="large" @click="handleAction('turn_left')">左转</el-button>
            <el-button type="danger" size="large" @click="handleAction('stop')">停止</el-button>
            <el-button type="primary" size="large" @click="handleAction('turn_right')">右转</el-button>
            <el-button type="primary" size="large" @click="handleAction('move_backward')">后退</el-button>
          </div>

          <el-divider />

          <!-- 动作技能 -->
          <div class="action-grid">
            <el-button v-for="action in robotActions" :key="action.cmd"
              :style="{ borderColor: action.color, color: action.color }"
              size="large"
              @click="handleAction(action.cmd)"
            >
              <span class="action-icon">{{ action.icon }}</span>
              <span>{{ action.label }}</span>
            </el-button>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：语音+导航+灯光 -->
      <el-col :span="6">
        <!-- 语音播报 -->
        <el-card shadow="never" class="side-card">
          <template #header><span>语音播报</span></template>
          <el-input v-model="ttsText" type="textarea" :rows="2" placeholder="输入播报文本" />
          <el-button type="primary" style="margin-top: 8px; width: 100%" @click="handleTts">播报</el-button>
        </el-card>

        <!-- 导航控制 -->
        <el-card shadow="never" class="side-card">
          <template #header><span>导航控制</span></template>
          <el-input v-model="navTarget.mapId" placeholder="地图ID" style="margin-bottom: 8px" />
          <el-input v-model.number="navTarget.x" placeholder="目标X" style="margin-bottom: 8px" />
          <el-input v-model.number="navTarget.y" placeholder="目标Y" style="margin-bottom: 8px" />
          <el-input v-model.number="navTarget.theta" placeholder="目标朝向(弧度)" style="margin-bottom: 8px" />
          <div style="display: flex; gap: 8px">
            <el-button type="primary" @click="handleNavigate" style="flex: 1">导航</el-button>
            <el-button type="warning" @click="handleCancelNav">取消</el-button>
          </div>
        </el-card>

        <!-- SLAM建图 -->
        <el-card shadow="never" class="side-card">
          <template #header><span>SLAM建图</span></template>
          <el-input v-model="slamMapId" placeholder="地图ID" style="margin-bottom: 8px" />
          <div style="display: flex; gap: 8px">
            <el-button type="success" @click="handleSlam('start')" style="flex: 1">开始建图</el-button>
            <el-button type="primary" @click="handleSlam('complete')" style="flex: 1">完成</el-button>
            <el-button type="danger" @click="handleSlam('cancel')">取消</el-button>
          </div>
        </el-card>

        <!-- 巡逻 -->
        <el-card shadow="never" class="side-card">
          <template #header><span>巡逻</span></template>
          <div style="display: flex; gap: 8px">
            <el-button type="success" @click="handlePatrol('start')" style="flex: 1">启动巡逻</el-button>
            <el-button type="danger" @click="handlePatrol('stop')" style="flex: 1">停止</el-button>
          </div>
        </el-card>

        <!-- 灯光控制 -->
        <el-card shadow="never" class="side-card">
          <template #header><span>外设控制</span></template>
          <div style="margin-bottom: 12px">
            <div style="margin-bottom: 4px; font-size: 13px; color: #606266">RGB灯</div>
            <div style="display: flex; gap: 8px; align-items: center">
              <el-color-picker v-model="rgbColor" size="small" />
              <el-slider v-model="rgbBrightness" :min="0" :max="100" style="flex: 1" />
            </div>
            <el-button type="primary" size="small" style="margin-top: 4px; width: 100%" @click="handleRgbLight">应用</el-button>
          </div>
          <div>
            <div style="margin-bottom: 4px; font-size: 13px; color: #606266">照明灯</div>
            <div style="display: flex; gap: 8px; align-items: center">
              <el-slider v-model="headlightBrightness" :min="0" :max="100" style="flex: 1" />
              <el-button type="primary" size="small" @click="handleHeadlight">设置</el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.robot-control-page { padding: 0; }
.header-card { margin-bottom: 16px; }
.header-row { display: flex; align-items: center; gap: 16px; }
.status-card { height: 100%; }
.status-list { display: flex; flex-direction: column; gap: 4px; }
.status-item { display: flex; justify-content: space-between; align-items: center; padding: 4px 0; }
.status-item .label { color: #909399; font-size: 13px; }
.status-item .value { font-weight: 600; font-size: 14px; }
.value-row { display: flex; align-items: center; gap: 8px; width: 100%; }

.control-card { margin-bottom: 16px; }
.joystick-section { display: flex; flex-direction: column; align-items: center; margin-bottom: 16px; }
.joystick-area { width: 200px; height: 200px; cursor: pointer; user-select: none; }
.joystick-base { width: 200px; height: 200px; border-radius: 50%; background: radial-gradient(circle, #f0f0f0, #d0d0d0); border: 2px solid #c0c0c0; position: relative; }
.joystick-knob { width: 60px; height: 60px; border-radius: 50%; background: linear-gradient(135deg, #409EFF, #337ecc); position: absolute; transform: translate(-50%, -50%); box-shadow: 0 4px 12px rgba(64, 158, 255, 0.4); transition: left 0.05s, top 0.05s; }
.joystick-cross { position: absolute; top: 50%; left: 50%; transform: translate(-50%, -50%); width: 80%; height: 1px; background: #ccc; }
.joystick-cross::after { content: ''; position: absolute; top: -100px; left: 100px; width: 1px; height: 200px; background: #ccc; }
.joystick-info { margin-top: 8px; display: flex; gap: 24px; font-size: 14px; color: #909399; }

.quick-direction { display: grid; grid-template-columns: repeat(5, 1fr); gap: 8px; margin-bottom: 16px; }
.action-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 8px; }
.action-grid .el-button { display: flex; flex-direction: column; align-items: center; gap: 4px; height: 72px; }
.action-icon { font-size: 24px; }

.side-card { margin-bottom: 16px; }
</style>
