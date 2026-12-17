<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, Edit, Aim } from '@element-plus/icons-vue'
import {
  scoreCandidates,
  getWeightConfigs,
  updateWeight,
  getSchedulingRecords
} from '@/api/scheduling'
import type { FormInstance, FormRules } from 'element-plus'

defineOptions({
  name: 'SchedulingPage'
})

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

// 调度记录表格
const tableData = ref<Record<string, any>[]>([])
const total = ref(0)
const tableLoading = ref(false)

// 权重配置
const weightList = ref<Record<string, any>[]>([])
const weightLoading = ref(false)
const weightEditing = ref(false)

// 权重因子说明
const weightFactorLabels: Record<string, string> = {
  batteryWeight: '电量权重',
  distanceWeight: '距离权重',
  loadWeight: '负载权重',
  priorityWeight: '优先级权重',
  capabilityWeight: '能力匹配权重'
}

// 加载权重配置
const loadWeights = async () => {
  weightLoading.value = true
  try {
    const res = await getWeightConfigs()
    weightList.value = Array.isArray(res) ? res : (res.rows || res.list || [])
  } catch {
    // 错误已在拦截器中处理
  } finally {
    weightLoading.value = false
  }
}

// 编辑权重
const handleEditWeight = () => {
  weightEditing.value = true
}

// 保存权重
const handleSaveWeight = async () => {
  try {
    for (const w of weightList.value) {
      if (w.id) {
        await updateWeight(w.id, { ...w })
      }
    }
    ElMessage.success('保存成功')
    weightEditing.value = false
  } catch {
    // 错误已在拦截器中处理
  }
}

// 加载调度记录
const loadRecords = async () => {
  tableLoading.value = true
  try {
    const res = await getSchedulingRecords(queryParams)
    tableData.value = res.rows || res.list || []
    total.value = res.total || 0
  } catch {
    // 错误已在拦截器中处理
  } finally {
    tableLoading.value = false
  }
}

// 分页变化
const handlePageChange = (page: number) => {
  queryParams.pageNum = page
  loadRecords()
}

const handleSizeChange = (size: number) => {
  queryParams.pageSize = size
  queryParams.pageNum = 1
  loadRecords()
}

// ============ 候选评估弹窗 ============
const scoreDialogVisible = ref(false)
const scoreFormRef = ref<FormInstance>()
const scoreFormData = reactive<Record<string, any>>({
  taskId: undefined,
  targetX: undefined,
  targetY: undefined
})
const scoreResult = ref<Record<string, any> | null>(null)
const scoreLoading = ref(false)

const scoreFormRules: FormRules = {
  taskId: [{ required: true, message: '请输入任务ID', trigger: 'blur' }],
  targetX: [{ required: true, message: '请输入目标点X坐标', trigger: 'blur' }],
  targetY: [{ required: true, message: '请输入目标点Y坐标', trigger: 'blur' }]
}

// 打开候选评估弹窗
const handleScoreCandidates = () => {
  scoreFormData.taskId = undefined
  scoreFormData.targetX = undefined
  scoreFormData.targetY = undefined
  scoreResult.value = null
  scoreDialogVisible.value = true
}

// 执行评估
const handleScoreSubmit = async () => {
  if (!scoreFormRef.value) return
  await scoreFormRef.value.validate(async (valid) => {
    if (!valid) return
    scoreLoading.value = true
    try {
      const res = await scoreCandidates({
        taskId: scoreFormData.taskId,
        targetPoint: {
          x: scoreFormData.targetX,
          y: scoreFormData.targetY
        }
      })
      scoreResult.value = res
      ElMessage.success('评估完成')
    } catch {
      // 错误已在拦截器中处理
    } finally {
      scoreLoading.value = false
    }
  })
}

onMounted(() => {
  loadWeights()
  loadRecords()
})
</script>

<template>
  <div class="app-container">
    <!-- 权重配置卡片 -->
    <el-card shadow="never" class="weight-card">
      <template #header>
        <div class="card-header">
          <span>权重配置</span>
          <div>
            <el-button
              v-if="!weightEditing"
              type="primary"
              :icon="Edit"
              size="small"
              @click="handleEditWeight"
            >
              编辑
            </el-button>
            <template v-else>
              <el-button size="small" @click="weightEditing = false">取消</el-button>
              <el-button type="primary" size="small" @click="handleSaveWeight">保存</el-button>
            </template>
          </div>
        </div>
      </template>

      <el-row v-loading="weightLoading" :gutter="20">
        <el-col v-for="item in weightList" :key="item.id" :span="4" :offset="0">
          <div class="weight-item">
            <div class="weight-label">
              {{ weightFactorLabels[item.factorKey] || item.factorKey || item.name }}
            </div>
            <el-input-number
              v-if="weightEditing"
              v-model="item.weight"
              :min="0"
              :max="1"
              :step="0.05"
              style="width: 100%"
            />
            <div v-else class="weight-value">{{ item.weight }}</div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 调度记录表格 -->
    <el-card shadow="never" class="table-card">
      <div class="table-toolbar">
        <el-button type="primary" :icon="Aim" @click="handleScoreCandidates">候选评估</el-button>
        <el-button :icon="Refresh" @click="loadRecords">刷新</el-button>
      </div>
      <el-table
        v-loading="tableLoading"
        :data="tableData"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column prop="taskId" label="任务ID" min-width="80" />
        <el-table-column prop="deviceId" label="设备" min-width="100" />
        <el-table-column prop="totalScore" label="总分" min-width="80" />
        <el-table-column prop="batteryScore" label="电量分" min-width="80" />
        <el-table-column prop="distanceScore" label="距离分" min-width="80" />
        <el-table-column prop="loadScore" label="负载分" min-width="80" />
        <el-table-column prop="priorityScore" label="优先级分" min-width="80" />
        <el-table-column prop="capabilityScore" label="能力分" min-width="80" />
        <el-table-column label="是否选中" min-width="80">
          <template #default="{ row }">
            <el-tag :type="row.selected ? 'success' : 'info'">
              {{ row.selected ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="时间" min-width="160" />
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

    <!-- 候选评估弹窗 -->
    <el-dialog
      v-model="scoreDialogVisible"
      title="候选评估"
      width="600px"
      destroy-on-close
    >
      <el-form
        ref="scoreFormRef"
        :model="scoreFormData"
        :rules="scoreFormRules"
        label-width="120px"
      >
        <el-form-item label="任务ID" prop="taskId">
          <el-input-number v-model="scoreFormData.taskId" :min="1" placeholder="任务ID" style="width: 100%" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="目标点X坐标" prop="targetX">
              <el-input-number v-model="scoreFormData.targetX" :step="0.01" placeholder="X坐标" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="目标点Y坐标" prop="targetY">
              <el-input-number v-model="scoreFormData.targetY" :step="0.01" placeholder="Y坐标" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <el-divider v-if="scoreResult" content-position="left">评估结果</el-divider>
      <div v-if="scoreResult">
        <el-table :data="scoreResult.candidates || scoreResult.list || [scoreResult]" border stripe>
          <el-table-column prop="deviceId" label="设备ID" min-width="100" />
          <el-table-column prop="totalScore" label="总分" min-width="80" />
          <el-table-column prop="batteryScore" label="电量分" min-width="80" />
          <el-table-column prop="distanceScore" label="距离分" min-width="80" />
          <el-table-column prop="loadScore" label="负载分" min-width="80" />
          <el-table-column prop="priorityScore" label="优先级分" min-width="80" />
          <el-table-column prop="capabilityScore" label="能力分" min-width="80" />
        </el-table>
      </div>

      <template #footer>
        <el-button @click="scoreDialogVisible = false">关闭</el-button>
        <el-button type="primary" :loading="scoreLoading" @click="handleScoreSubmit">评估</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.weight-card {
  margin-bottom: 20px;
}

.table-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.weight-item {
  text-align: center;
  padding: 10px 5px;
}

.weight-label {
  font-size: 13px;
  color: #606266;
  margin-bottom: 8px;
}

.weight-value {
  font-size: 20px;
  font-weight: bold;
  color: #409eff;
}

.table-toolbar {
  margin-bottom: 16px;
}

.pagination {
  margin-top: 20px;
  justify-content: flex-end;
}
</style>
