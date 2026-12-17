import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    meta: { requiresAuth: true },
    children: [
      // ==================== 仪表盘 ====================
      {
        path: '/dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '仪表盘', icon: 'Odometer' }
      },
      {
        path: '/dashboard/charts',
        name: 'DashboardCharts',
        component: () => import('@/views/dashboard/charts.vue'),
        meta: { title: '数据大屏', icon: 'DataLine', hidden: true }
      },

      // ==================== 设备管理 ====================
      {
        path: '/devices',
        name: 'Devices',
        component: () => import('@/views/device/index.vue'),
        meta: { title: '设备管理', icon: 'Cpu' }
      },
      {
        path: '/devices/detail/:id',
        name: 'DeviceDetail',
        component: () => import('@/views/device/detail.vue'),
        meta: { title: '设备详情', hidden: true }
      },
      {
        path: '/devices/enroll',
        name: 'DeviceEnroll',
        component: () => import('@/views/device/enroll.vue'),
        meta: { title: '一键接入', hidden: true }
      },

      // ==================== 适配器管理 ====================
      {
        path: '/adapters',
        name: 'Adapters',
        component: () => import('@/views/adapter/index.vue'),
        meta: { title: '适配器管理', icon: 'Connection' }
      },

      // ==================== 机器狗控制 ====================
      {
        path: '/robot-control',
        name: 'RobotControl',
        component: () => import('@/views/robot/control.vue'),
        meta: { title: '机器狗控制', icon: 'Monitor' }
      },

      // ==================== 任务管理 ====================
      {
        path: '/task',
        name: 'Task',
        component: () => import('@/views/task/index.vue'),
        meta: { title: '任务管理', icon: 'Document' }
      },
      {
        path: '/task/orchestrate/:id?',
        name: 'TaskOrchestrate',
        component: () => import('@/views/task/orchestrate.vue'),
        meta: { title: 'DAG编排', hidden: true }
      },
      {
        path: '/task/template',
        name: 'TaskTemplate',
        component: () => import('@/views/task/template.vue'),
        meta: { title: '任务模板', hidden: true }
      },
      {
        path: '/task/simulation/:id',
        name: 'TaskSimulation',
        component: () => import('@/views/task/simulation.vue'),
        meta: { title: '仿真推演', hidden: true }
      },

      // ==================== 地图管理 ====================
      {
        path: '/map',
        name: 'Map',
        component: () => import('@/views/map/index.vue'),
        meta: { title: '地图管理', icon: 'Location' }
      },
      {
        path: '/map/editor/:id?',
        name: 'MapEditor',
        component: () => import('@/views/map/editor.vue'),
        meta: { title: '地图编辑器', hidden: true }
      },
      {
        path: '/map/version/:id',
        name: 'MapVersion',
        component: () => import('@/views/map/version.vue'),
        meta: { title: '地图版本', hidden: true }
      },

      // ==================== 告警管理 ====================
      {
        path: '/alarm',
        name: 'Alarm',
        component: () => import('@/views/alarm/index.vue'),
        meta: { title: '告警中心', icon: 'Bell' }
      },
      {
        path: '/alarm/detail/:id',
        name: 'AlarmDetail',
        component: () => import('@/views/alarm/detail.vue'),
        meta: { title: '告警详情', hidden: true }
      },

      // ==================== 调度管理 ====================
      {
        path: '/scheduling',
        name: 'Scheduling',
        component: () => import('@/views/scheduling/index.vue'),
        meta: { title: '调度管理', icon: 'SetUp' }
      },
      {
        path: '/scheduling/record',
        name: 'SchedulingRecord',
        component: () => import('@/views/scheduling/record.vue'),
        meta: { title: '调度记录', hidden: true }
      },

      // ==================== 资源管理 ====================
      {
        path: '/resource',
        name: 'Resource',
        component: () => import('@/views/resource/index.vue'),
        meta: { title: '资源管理', icon: 'Files' }
      },

      // ==================== 算法管理 ====================
      {
        path: '/algorithm',
        name: 'Algorithm',
        component: () => import('@/views/algorithm/index.vue'),
        meta: { title: '算法管理', icon: 'Cpu' }
      },
      {
        path: '/algorithm/deploy/:id',
        name: 'AlgorithmDeploy',
        component: () => import('@/views/algorithm/deploy.vue'),
        meta: { title: '算法部署', hidden: true }
      },
      {
        path: '/algorithm/test/:id',
        name: 'AlgorithmTest',
        component: () => import('@/views/algorithm/test.vue'),
        meta: { title: '算法测试', hidden: true }
      },

      // ==================== 视频监控 ====================
      {
        path: '/video/stream',
        name: 'VideoStream',
        component: () => import('@/views/video/stream.vue'),
        meta: { title: '实时监控', icon: 'VideoCamera' }
      },
      {
        path: '/video/playback',
        name: 'VideoPlayback',
        component: () => import('@/views/video/playback.vue'),
        meta: { title: '视频回放', icon: 'VideoPlay', hidden: true }
      },

      // ==================== 智能交互 ====================
      {
        path: '/nlp',
        name: 'Nlp',
        component: () => import('@/views/nlp/index.vue'),
        meta: { title: '智能交互', icon: 'ChatDotRound' }
      },

      // ==================== 系统管理 ====================
      {
        path: '/system/user',
        name: 'SystemUser',
        component: () => import('@/views/system/user/index.vue'),
        meta: { title: '用户管理', icon: 'User' }
      },
      {
        path: '/system/role',
        name: 'SystemRole',
        component: () => import('@/views/system/role/index.vue'),
        meta: { title: '角色管理', icon: 'UserFilled' }
      },
      {
        path: '/system/menu',
        name: 'SystemMenu',
        component: () => import('@/views/system/menu/index.vue'),
        meta: { title: '菜单管理', icon: 'Menu' }
      },
      {
        path: '/system/dict',
        name: 'SystemDict',
        component: () => import('@/views/system/dict/index.vue'),
        meta: { title: '字典类型', icon: 'Notebook' }
      },
      {
        path: '/system/dict/data/:dictType',
        name: 'SystemDictData',
        component: () => import('@/views/system/dict/data/index.vue'),
        meta: { title: '字典数据', hidden: true }
      },
      {
        path: '/system/config',
        name: 'SystemConfig',
        component: () => import('@/views/system/config/index.vue'),
        meta: { title: '系统配置', icon: 'Setting' }
      },
      {
        path: '/system/audit-log',
        name: 'SystemAuditLog',
        component: () => import('@/views/system/audit-log/index.vue'),
        meta: { title: '审计日志', icon: 'Document' }
      }
    ]
  },
  // ==================== 错误页 ====================
  {
    path: '/401',
    name: 'Unauthorized',
    component: () => import('@/views/error/401.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/500',
    name: 'ServerError',
    component: () => import('@/views/error/500.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: { requiresAuth: false }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else if (to.path === '/login' && token) {
    next('/')
  } else {
    next()
  }
})

export default router
