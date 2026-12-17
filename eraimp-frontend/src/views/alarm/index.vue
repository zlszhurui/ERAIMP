<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Check, CircleCheck } from '@element-plus/icons-vue'
import {
  getAlarmList,
  acknowledgeAlarm,
  resolveAlarm,
  getAlarmRules,
  createAlarmRule
} from '@/api/alarm'
import type { FormInstance, FormRules } from 'element-plus'

defineOptions({
  name: 'AlarmPage'
})

// 当前标签页
const activeTab = ref('alarms')

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  alarmType: '',
  level: '',
  status: ''
})

// 表格数据
const tableData = ref<Record<string, any>[]>([])
const total = ref(0)
const tableLoading = ref(false)

// 告警类型选项
const alarmTypeOptions = [
  { label: '设备故障', value: 'device_fault' },
  { label: '电量低', value: 'low_battery' },
  { label: '温度异常', value: 'temperature' },
  { label: '位置异常', value: 'position' },
  { label: '通信中断', value: 'communication' },
  { label: '任务异常', value: 'task' },
  { label: '其他', value: 'other' }
]

// 级别选项
const levelOptions = [
  { label: '紧急', value: 'critical' },
  { label: '严重', value: 'major' },
  { label: '一般', value: 'minor' },
  { label: '提示', value: 'info' }
]

// 状态选项
const statusOptions = [
  { label: '未处理', value: 'active' },
  { label: '已确认', value: 'acknowledged' },
  { label: '已解决', value: 'resolved' }
]

// 获取级别标签类型
const getLevelTag = (level: string) => {
  switch (level) {
    case 'critical':
      return 'danger'
    case 'major':
      return 'warning'
    case 'minor':
      return 'info'
    case 'info':
      return 'success'
    default:
      return 'info'
  }
}

// 获取级别文本
const getLevelText = (level: string) => {
  const item = levelOptions.find((o) => o.value === level)
  return item ? item.label : level
}

// 获取状态标签类型
const getStatusTag = (status: string) => {
  switch (status) {
    case 'active':
      return 'danger'
    case 'acknowledged':
      return 'warning'
    case 'resolved':
      return 'success'
    default:
      return 'info'
  }
}

// 获取状态文本
const getStatusText = (status: string) => {
  const item = statusOptions.find((o) => o.value === status)
  return item ? item.label : '未知'
}

// 获取告警类型文本
const getAlarmTypeText = (type: string) => {
  const item = alarmTypeOptions.find((o) => o.value === type)
  return item ? item.label : type
}

// 加载告警列表
const loadAlarms = async () => {
  tableLoading.value = true
  try {
    const res = await getAlarmList(queryParams)
    tableData.value = res.rows || res.list || []
    total.value = res.total || 0
  } catch {
    // 错误已在拦截器中处理
  } finally {
    tableLoading.value = false
  }
}

// 搜索
const handleSearch = () => {
  queryParams.pageNum = 1
  loadAlarms()
}

// 重置
const handleReset = () => {
  queryParams.alarmType = ''
  queryParams.level = ''
  queryParams.status = ''
  queryParams.pageNum = 1
  loadAlarms()
}

// 确认告警
const handleAcknowledge = (row: Record<string, any>) => {
  ElMessageBox.confirm(`确定要确认告警 "${row.title}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        await acknowledgeAlarm(row.id)
        ElMessage.success('确认成功')
        loadAlarms()
      } catch {
        // 错误已在拦截器中处理
      }
    })
    .catch(() => {
      // 取消
    })
}

// 解决告警
const handleResolve = (row: Record<string, any>) => {
  ElMessageBox.confirm(`确定要解决告警 "${row.title}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        await resolveAlarm(row.id)
        ElMessage.success('解决成功')
        loadAlarms()
      } catch {
        // 错误已在拦截器中处理
      }
    })
    .catch(() => {
      // 取消
    })
}

// 分页变化
const handlePageChange = (page: number) => {
  queryParams.pageNum = page
  loadAlarms()
}

const handleSizeChange = (size: number) => {
  queryParams.pageSize = size
  queryParams.pageNum = 1
  loadAlarms()
}

// ============ 告警规则 ============
const ruleTableData = ref<Record<string, any>[]>([])
const ruleLoading = ref(false)

// 新增规则弹窗
const ruleDialogVisible = ref(false)
const ruleFormRef = ref<FormInstance>()
const ruleFormData = reactive<Record<string, any>>({
  ruleName: '',
  alarmType: '',
  level: '',
  condition: '',
  threshold: undefined,
  description: ''
})

const ruleFormRules: FormRules = {
  ruleName: [{ required: true, message: '请输入规则名称', trigger: 'blur' }],
  alarmType: [{ required: true, message: '请选择告警类型', trigger: 'change' }],
  level: [{ required: true, message: '请选择级别', trigger: 'change' }]
}

// 加载告警规则
const loadRules = async () => {
  ruleLoading.value = true
  try {
    const res = await getAlarmRules()
    ruleTableData.value = res.rows || res.list || res || []
  } catch {
    // 错误已在拦截器中处理
  } finally {
    ruleLoading.value = false
  }
}

// 打开新增规则弹窗
const handleAddRule = () => {
  ruleFormData.ruleName = ''
  ruleFormData.alarmType = ''
  ruleFormData.level = ''
  ruleFormData.condition = ''
  ruleFormData.threshold = undefined
  ruleFormData.description = ''
  ruleDialogVisible.value = true
}

// 提交规则
const handleRuleSubmit = async () => {
  if (!ruleFormRef.value) return
  await ruleFormRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      await createAlarmRule(ruleFormData)
      ElMessage.success('新增规则成功')
      ruleDialogVisible.value = false
      loadRules()
    } catch {
      // 错误已在拦截器中处理
    }
  })
}

// 标签页切换
const handleTabChange = (tab: string | number) => {
  if (tab === 'rules' && ruleTableData.value.length === 0) {
    loadRules()
  }
}

onMounted(() => {
  loadAlarms()
})
</script>

<template>
  <div class="app-container">
    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <!-- 告警列表 -->
      <el-tab-pane label="告警列表" name="alarms">
        <!-- 搜索栏 -->
        <el-card shadow="never" class="search-card">
          <el-form :inline="true" :model="queryParams">
            <el-form-item label="告警类型">
              <el-select
                v-model="queryParams.alarmType"
                placeholder="请选择告警类型"
                clearable
                style="width: 150px"
              >
                <el-option
                  v-for="item in alarmTypeOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="级别">
              <el-select
                v-model="queryParams.level"
                placeholder="请选择级别"
                clearable
                style="width: 120px"
              >
                <el-option
                  v-for="item in levelOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="状态">
              <el-select
                v-model="queryParams.status"
                placeholder="请选择状态"
                clearable
                style="width: 120px"
              >
                <el-option
                  v-for="item in statusOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
              <el-button :icon="Refresh" @click="handleReset">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 表格 -->
        <el-card shadow="never" class="table-card">
          <el-table
            v-loading="tableLoading"
            :data="tableData"
            border
            stripe
            style="width: 100%"
          >
            <el-table-column prop="title" label="标题" min-width="150" />
            <el-table-column label="类型" min-width="100">
              <template #default="{ row }">
                {{ getAlarmTypeText(row.alarmType) }}
              </template>
            </el-table-column>
            <el-table-column label="级别" min-width="80">
              <template #default="{ row }">
                <el-tag :type="getLevelTag(row.level)">
                  {{ getLevelText(row.level) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="deviceName" label="设备" min-width="120" />
            <el-table-column label="状态" min-width="90">
              <template #default="{ row }">
                <el-tag :type="getStatusTag(row.status)">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="triggerTime" label="触发时间" min-width="160" />
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button
                  v-if="row.status === 'active'"
                  type="warning"
                  :icon="Check"
                  size="small"
                  link
                  @click="handleAcknowledge(row)"
                >
                  确认
                </el-button>
                <el-button
                  v-if="row.status !== 'resolved'"
                  type="success"
                  :icon="CircleCheck"
                  size="small"
                  link
                  @click="handleResolve(row)"
                >
                  解决
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 分页 -->
          <el-pagination
            v-model:current-page="queryParams.pageNum"
            v-model:page-size="queryParams.pageSize"
            :page-sizes="[10, 20, 50, 100]"
            :total="total"
            layout="total, sizes, prev, pager, next, jumper"
            class="pagination"
            @size-change="handleSizeChange"
            @current-change="handlePageChange"
          />
        </el-card>
      </el-tab-pane>

      <!-- 告警规则 -->
      <el-tab-pane label="告警规则" name="rules">
        <el-card shadow="never" class="table-card">
          <div class="table-toolbar">
            <el-button type="primary" @click="handleAddRule">新增规则</el-button>
          </div>
          <el-table
            v-loading="ruleLoading"
            :data="ruleTableData"
            border
            stripe
            style="width: 100%"
          >
            <el-table-column prop="ruleName" label="规则名称" min-width="120" />
            <el-table-column label="告警类型" min-width="100">
              <template #default="{ row }">
                {{ getAlarmTypeText(row.alarmType) }}
              </template>
            </el-table-column>
            <el-table-column label="级别" min-width="80">
              <template #default="{ row }">
                <el-tag :type="getLevelTag(row.level)">
                  {{ getLevelText(row.level) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="condition" label="条件" min-width="150" />
            <el-table-column prop="threshold" label="阈值" min-width="80" />
            <el-table-column prop="description" label="描述" min-width="150" />
          </el-table>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <!-- 新增规则弹窗 -->
    <el-dialog
      v-model="ruleDialogVisible"
      title="新增告警规则"
      width="550px"
      destroy-on-close
    >
      <el-form
        ref="ruleFormRef"
        :model="ruleFormData"
        :rules="ruleFormRules"
        label-width="100px"
      >
        <el-form-item label="规则名称" prop="ruleName">
          <el-input v-model="ruleFormData.ruleName" placeholder="请输入规则名称" />
        </el-form-item>
        <el-form-item label="告警类型" prop="alarmType">
          <el-select v-model="ruleFormData.alarmType" placeholder="请选择告警类型" style="width: 100%">
            <el-option
              v-for="item in alarmTypeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="级别" prop="level">
          <el-select v-model="ruleFormData.level" placeholder="请选择级别" style="width: 100%">
            <el-option
              v-for="item in levelOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="条件" prop="condition">
          <el-input v-model="ruleFormData.condition" placeholder="请输入条件表达式" />
        </el-form-item>
        <el-form-item label="阈值" prop="threshold">
          <el-input-number v-model="ruleFormData.threshold" :step="0.01" placeholder="阈值" style="width: 100%" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="ruleFormData.description"
            type="textarea"
            :rows="3"
            placeholder="请输入描述"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="ruleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleRuleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.search-card {
  margin-bottom: 20px;
}

.table-card {
  margin-bottom: 20px;
}

.table-toolbar {
  margin-bottom: 16px;
}

.pagination {
  margin-top: 20px;
  justify-content: flex-end;
}
</style>
