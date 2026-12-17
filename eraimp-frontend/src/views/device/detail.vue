<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getDeviceApi } from '@/api/device'
import { getTelemetryApi, createTelemetryWebSocket, type TelemetryData } from '@/api/telemetry'
import type { Device } from '@/types/device'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const device = ref<Device | null>(null)
const telemetries = ref<TelemetryData[]>([])

// 传感器实时数据
const realtimeData = reactive({
  battery: 0,
  actionState: 0,
  actionStateText: '空闲',
  imu: { x: 0, y: 0, z: 0, w: 1, angVelX: 0, angVelY: 0, angVelZ: 0, linAccX: 0, linAccY: 0, linAccZ: 0 },
  odom: { x: 0, y: 0, linearX: 0, angularZ: 0 },
  uwb: { distance: 0, angle: 0, sensor: '' },
  rtk: { lat: 0, lon: 0, alt: 0, status: -1 },
  touch: { head: false, back: false, side: false },
  taskStatus: { code: '', text: '' },
  heartbeat: { online: false, timestamp: 0 }
})

// WebSocket 连接
let ws: WebSocket | null = null

const statusType = computed(() => {
  const s = device.value?.status || 'offline'
  return s === 'online' ? 'success' : s === 'fault' ? 'danger' : 'info'
})

const statusText = computed(() => {
  const s = device.value?.status || 'offline'
  return s === 'online' ? '在线' : s === 'fault' ? '故障' : '离线'
})

const actionStateMap: Record<number, string> = { 0: '空闲', 1: '执行中', 2: '站立', 3: '趴下' }

function updateRealtime(t: TelemetryData) {
  const d = t.sensorData
  switch (t.sensorType) {
    case 'device_state':
      realtimeData.battery = d.battery_percent || d.battery || 0
      break
    case 'action_state':
      realtimeData.actionState = d.data || d.value || 0
      realtimeData.actionStateText = actionStateMap[realtimeData.actionState] || '未知'
      break
    case 'imu':
      realtimeData.imu.x = d.orientation?.x || 0
      realtimeData.imu.y = d.orientation?.y || 0
      realtimeData.imu.z = d.orientation?.z || 0
      realtimeData.imu.w = d.orientation?.w || 1
      realtimeData.imu.angVelX = d.angular_velocity?.x || 0
      realtimeData.imu.angVelY = d.angular_velocity?.y || 0
      realtimeData.imu.angVelZ = d.angular_velocity?.z || 0
      realtimeData.imu.linAccX = d.linear_acceleration?.x || 0
      realtimeData.imu.linAccY = d.linear_acceleration?.y || 0
      realtimeData.imu.linAccZ = d.linear_acceleration?.z || 0
      break
    case 'odom':
      realtimeData.odom.x = d.pose?.pose?.position?.x || 0
      realtimeData.odom.y = d.pose?.pose?.position?.y || 0
      realtimeData.odom.linearX = d.twist?.twist?.linear?.x || 0
      realtimeData.odom.angularZ = d.twist?.twist?.angular?.z || 0
      break
    case 'uwb':
      realtimeData.uwb.distance = d.twist?.linear?.z || d.distance || 0
      realtimeData.uwb.angle = d.twist?.angular?.z || d.angle || 0
      realtimeData.uwb.sensor = d.twist?.angular?.x === 0 ? '左耳' : d.twist?.angular?.x === 1 ? '右耳' : '前鼻'
      break
    case 'rtk':
      realtimeData.rtk.lat = d.latitude || 0
      realtimeData.rtk.lon = d.longitude || 0
      realtimeData.rtk.alt = d.altitude || 0
      realtimeData.rtk.status = d.status?.status || -1
      break
    case 'touch':
      realtimeData.touch.head = d.gpio_pin_1 || false
      realtimeData.touch.back = d.gpio_pin_2 || false
      realtimeData.touch.side = d.gpio_pin_3 || false
      break
    case 'task_status':
      realtimeData.taskStatus.code = d.data || ''
      break
    case 'heartbeat':
      realtimeData.heartbeat.online = d.ros2_available || false
      realtimeData.heartbeat.timestamp = d.timestamp || 0
      break
  }
}

async function loadDevice() {
  const id = Number(route.params.id)
  if (!id) return
  loading.value = true
  try {
    device.value = await getDeviceApi(id)
    // 加载历史遥测数据
    const code = device.value?.deviceCode || String(id)
    telemetries.value = await getTelemetryApi(code, 20)
    telemetries.value.forEach(updateRealtime)
  } catch (e: any) {
    ElMessage.error('加载设备信息失败: ' + (e.message || e))
  } finally {
    loading.value = false
  }
}

function connectWebSocket() {
  const deviceId = String(route.params.id)
  if (!deviceId) return
  try {
    ws = createTelemetryWebSocket(deviceId)
    ws.onmessage = (event) => {
      try {
        const data: TelemetryData = JSON.parse(event.data)
        updateRealtime(data)
        telemetries.value.unshift(data)
        if (telemetries.value.length > 100) {
          telemetries.value = telemetries.value.slice(0, 100)
        }
      } catch (e) {
        console.error('WebSocket parse error:', e)
      }
    }
    ws.onerror = () => console.warn('WebSocket error')
    ws.onclose = () => console.info('WebSocket closed')
  } catch (e) {
    console.warn('WebSocket connect failed:', e)
  }
}

const rtkStatusMap: Record<number, string> = { [-1]: '无定位', 0: '米级', 1: '分米级', 2: '厘米级' }

const imuRoll = computed(() => {
  const { x, y, z, w } = realtimeData.imu
  return Math.atan2(2 * (w * x + y * z), 1 - 2 * (x * x + y * y)) * 180 / Math.PI
})
const imuPitch = computed(() => {
  const { x, y, z, w } = realtimeData.imu
  return Math.asin(2 * (w * y - z * x)) * 180 / Math.PI
})
const imuYaw = computed(() => {
  const { x, y, z, w } = realtimeData.imu
  return Math.atan2(2 * (w * z + x * y), 1 - 2 * (y * y + z * z)) * 180 / Math.PI
})

onMounted(() => {
  loadDevice()
  connectWebSocket()
})

onUnmounted(() => {
  if (ws) {
    ws.close()
    ws = null
  }
})
</script>

<template>
  <div class="app-container">
    <!-- 顶部信息栏 -->
    <el-card shadow="never" v-loading="loading">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <el-button size="small" icon="ArrowLeft" @click="router.back()">返回</el-button>
            <span class="device-title">{{ device?.deviceName || '设备详情' }}</span>
            <el-tag :type="statusType" size="small">{{ statusText }}</el-tag>
          </div>
          <div class="header-right">
            <el-tag type="info" size="small">{{ device?.deviceCode }}</el-tag>
            <el-tag type="info" size="small">{{ device?.deviceType }}</el-tag>
            <el-tag v-if="device?.subType" size="small">{{ device.subType }}</el-tag>
          </div>
        </div>
      </template>

      <!-- 基本信息栅格 -->
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="info-item">
            <div class="info-label">设备型号</div>
            <div class="info-value">{{ device?.brand }} {{ device?.model || '-' }}</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="info-item">
            <div class="info-label">序列号</div>
            <div class="info-value">{{ device?.serialNumber || '-' }}</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="info-item">
            <div class="info-label">IP 地址</div>
            <div class="info-value">{{ device?.ipAddress || '-' }}:{{ device?.port || '-' }}</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="info-item">
            <div class="info-label">协议类型</div>
            <div class="info-value">{{ device?.protocolType || '-' }}</div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 实时数据区 -->
    <el-row :gutter="16" class="mt-16">
      <!-- 电量 + 动作状态 -->
      <el-col :span="6">
        <el-card shadow="hover" class="metric-card">
          <template #header><span class="card-title">设备状态</span></template>
          <div class="battery-section">
            <el-progress
              :percentage="realtimeData.battery"
              :color="realtimeData.battery < 20 ? '#CF222E' : realtimeData.battery < 50 ? '#BF8700' : '#1A7F37'"
              :stroke-width="20"
              :text-inside="true"
            />
            <div class="battery-text">{{ realtimeData.battery }}%</div>
          </div>
          <el-divider />
          <div class="action-state">
            <span>动作状态:</span>
            <el-tag :type="realtimeData.actionState === 1 ? 'warning' : 'success'" size="small">
              {{ realtimeData.actionStateText }}
            </el-tag>
          </div>
          <div class="bridge-status">
            <span>Bridge:</span>
            <el-tag :type="realtimeData.heartbeat.online ? 'success' : 'danger'" size="small">
              {{ realtimeData.heartbeat.online ? '在线' : '离线' }}
            </el-tag>
          </div>
        </el-card>
      </el-col>

      <!-- IMU 姿态 -->
      <el-col :span="6">
        <el-card shadow="hover" class="metric-card">
          <template #header><span class="card-title">IMU 姿态</span></template>
          <div class="imu-grid">
            <div class="imu-item">
              <span class="imu-label">Roll</span>
              <span class="imu-value">{{ imuRoll.toFixed(1) }}°</span>
            </div>
            <div class="imu-item">
              <span class="imu-label">Pitch</span>
              <span class="imu-value">{{ imuPitch.toFixed(1) }}°</span>
            </div>
            <div class="imu-item">
              <span class="imu-label">Yaw</span>
              <span class="imu-value">{{ imuYaw.toFixed(1) }}°</span>
            </div>
          </div>
          <el-divider />
          <div class="imu-raw">
            <div>角速度: X={{ realtimeData.imu.angVelX.toFixed(3) }} Y={{ realtimeData.imu.angVelY.toFixed(3) }} Z={{ realtimeData.imu.angVelZ.toFixed(3) }}</div>
            <div>加速度: Z={{ realtimeData.imu.linAccZ.toFixed(2) }} m/s²</div>
          </div>
        </el-card>
      </el-col>

      <!-- 里程计 -->
      <el-col :span="6">
        <el-card shadow="hover" class="metric-card">
          <template #header><span class="card-title">里程计</span></template>
          <div class="odom-grid">
            <div class="odom-item">
              <span class="odom-label">X</span>
              <span class="odom-value">{{ realtimeData.odom.x.toFixed(2) }} m</span>
            </div>
            <div class="odom-item">
              <span class="odom-label">Y</span>
              <span class="odom-value">{{ realtimeData.odom.y.toFixed(2) }} m</span>
            </div>
            <div class="odom-item">
              <span class="odom-label">线速度</span>
              <span class="odom-value">{{ realtimeData.odom.linearX.toFixed(2) }} m/s</span>
            </div>
            <div class="odom-item">
              <span class="odom-label">角速度</span>
              <span class="odom-value">{{ realtimeData.odom.angularZ.toFixed(3) }} rad/s</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- UWB + RTK -->
      <el-col :span="6">
        <el-card shadow="hover" class="metric-card">
          <template #header><span class="card-title">定位数据</span></template>
          <div class="uwb-section">
            <div class="uwb-title">UWB 定位</div>
            <div>距离: {{ realtimeData.uwb.distance.toFixed(2) }} m</div>
            <div>角度: {{ realtimeData.uwb.angle.toFixed(1) }}°</div>
            <div>传感器: {{ realtimeData.uwb.sensor }}</div>
          </div>
          <el-divider />
          <div class="rtk-section">
            <div class="uwb-title">RTK 卫星定位</div>
            <div>纬度: {{ realtimeData.rtk.lat.toFixed(6) }}</div>
            <div>经度: {{ realtimeData.rtk.lon.toFixed(6) }}</div>
            <div>高度: {{ realtimeData.rtk.alt.toFixed(1) }} m</div>
            <div>精度: <el-tag size="small" :type="realtimeData.rtk.status >= 2 ? 'success' : realtimeData.rtk.status >= 0 ? 'warning' : 'info'">{{ rtkStatusMap[realtimeData.rtk.status] || '未知' }}</el-tag></div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 触摸传感器 + 状态机 -->
    <el-row :gutter="16" class="mt-16">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header><span class="card-title">触摸传感器</span></template>
          <el-row :gutter="20">
            <el-col :span="8">
              <div class="touch-zone" :class="{ active: realtimeData.touch.head }">
                <el-icon size="32"><svg viewBox="0 0 24 24" fill="currentColor"><circle cx="12" cy="12" r="10"/></svg></el-icon>
                <div>头部</div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="touch-zone" :class="{ active: realtimeData.touch.back }">
                <el-icon size="32"><svg viewBox="0 0 24 24" fill="currentColor"><circle cx="12" cy="12" r="10"/></svg></el-icon>
                <div>背部</div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="touch-zone" :class="{ active: realtimeData.touch.side }">
                <el-icon size="32"><svg viewBox="0 0 24 24" fill="currentColor"><circle cx="12" cy="12" r="10"/></svg></el-icon>
                <div>侧面</div>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header><span class="card-title">状态机 & 实时事件</span></template>
          <div v-if="realtimeData.taskStatus.code" class="task-status-display">
            <el-tag type="warning">状态码: {{ realtimeData.taskStatus.code }}</el-tag>
          </div>
          <el-table :data="telemetries.slice(0, 8)" size="small" border max-height="200">
            <el-table-column label="时间" prop="createdAt" width="160" />
            <el-table-column label="类型" prop="sensorType" width="120" />
            <el-table-column label="数据" show-overflow-tooltip>
              <template #default="scope">
                <span style="font-size: 12px; color: #6B7585;">{{ JSON.stringify(scope.row.sensorData).substring(0, 80) }}...</span>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.card-header { display: flex; align-items: center; justify-content: space-between; }
.header-left { display: flex; align-items: center; gap: 8px; }
.header-right { display: flex; gap: 6px; }
.device-title { font-size: 16px; font-weight: 600; }
.info-item { padding: 8px 0; }
.info-label { font-size: 12px; color: #9DA6B5; margin-bottom: 4px; }
.info-value { font-size: 15px; font-weight: 600; }
.mt-16 { margin-top: 16px; }
.metric-card { height: 100%; }
.card-title { font-weight: 600; font-size: 14px; }
.battery-section { text-align: center; padding: 8px 0; }
.battery-text { margin-top: 8px; font-size: 24px; font-weight: 700; }
.action-state, .bridge-status { display: flex; justify-content: space-between; align-items: center; margin-top: 8px; font-size: 13px; }
.imu-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 8px; }
.imu-item { text-align: center; }
.imu-label { display: block; font-size: 12px; color: #9DA6B5; }
.imu-value { display: block; font-size: 18px; font-weight: 700; color: #0969DA; }
.imu-raw { font-size: 12px; color: #6B7585; line-height: 1.8; }
.odom-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 8px; }
.odom-item { padding: 4px 8px; background: #F6F8FA; border-radius: 6px; }
.odom-label { display: block; font-size: 12px; color: #9DA6B5; }
.odom-value { display: block; font-size: 16px; font-weight: 600; }
.uwb-title { font-weight: 600; margin-bottom: 4px; }
.uwb-section, .rtk-section { font-size: 13px; line-height: 1.8; }
.touch-zone { text-align: center; padding: 16px; border: 2px solid #D5DDE6; border-radius: 12px; transition: all 0.3s; }
.touch-zone.active { border-color: #1A7F37; background: #DCF4E5; color: #1A7F37; }
.task-status-display { margin-bottom: 8px; }
</style>
