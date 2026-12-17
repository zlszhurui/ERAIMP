<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh, Edit, Delete, View, Promotion, Cpu } from '@element-plus/icons-vue'
import {
  getTaskList,
  createTask,
  updateTask,
  deleteTask,
  publishTask,
  startSimulation
} from '@/api/task'
import type { FormInstance, FormRules } from 'element-plus'

defineOptions({
  name: 'TaskPage'
})

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  taskName: '',
  taskType: '',
  status: ''
})

// 表格数据
const tableData = ref<Record<string, any>[]>([])
const total = ref(0)
const tableLoading = ref(false)

// 新增/编辑弹窗
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref<FormInstance>()
const isEdit = ref(false)

// 表单数据
const formData = reactive<Record<string, any>>({
  id: undefined,
  taskCode: '',
  taskName: '',
  taskType: '',
  dagJson: '',
  description: ''
})

const formRules: FormRules = {
  taskName: [{ required: true, message: '请输入任务名称', trigger: 'blur' }],
  taskType: [{ required: true, message: '请选择任务类型', trigger: 'change' }]
}

// 任务类型选项
const taskTypeOptions = [
  { label: '巡逻', value: 'patrol' },
  { label: '运输', value: 'transport' },
  { label: '清洁', value: 'cleaning' },
  { label: '安防', value: 'security' },
  { label: '检测', value: 'inspection' },
  { label: '其他', value: 'other' }
]

// 状态选项
const statusOptions = [
  { label: '草稿', value: 'draft' },
  { label: '已发布', value: 'published' },
  { label: '执行中', value: 'running' },
  { label: '已完成', value: 'completed' },
  { label: '已取消', value: 'cancelled' }
]

// 获取状态标签类型
const getStatusTag = (status: string) => {
  switch (status) {
    case 'draft':
      return 'info'
    case 'published':
      return 'success'
    case 'running':
      return 'warning'
    case 'completed':
      return 'success'
    case 'cancelled':
      return 'danger'
    default:
      return 'info'
  }
}

// 获取状态文本
const getStatusText = (status: string) => {
  const item = statusOptions.find((o) => o.value === status)
  return item ? item.label : '未知'
}

// 获取任务类型文本
const getTaskTypeText = (type: string) => {
  const item = taskTypeOptions.find((o) => o.value === type)
  return item ? item.label : type
}

// 加载任务列表
const loadTasks = async () => {
  tableLoading.value = true
  try {
    const res = await getTaskList(queryParams)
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
  loadTasks()
}

// 重置
const handleReset = () => {
  queryParams.taskName = ''
  queryParams.taskType = ''
  queryParams.status = ''
  queryParams.pageNum = 1
  loadTasks()
}

// 重置表单
const resetForm = () => {
  formData.id = undefined
  formData.taskCode = ''
  formData.taskName = ''
  formData.taskType = ''
  formData.dagJson = ''
  formData.description = ''
}

// 打开新增弹窗
const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增任务'
  resetForm()
  dialogVisible.value = true
}

// 打开编辑弹窗
const handleEdit = (row: Record<string, any>) => {
  isEdit.value = true
  dialogTitle.value = '编辑任务'
  Object.assign(formData, row)
  dialogVisible.value = true
}

// 查看详情
const handleView = (row: Record<string, any>) => {
  ElMessageBox.alert(
    `任务编码: ${row.taskCode}<br/>任务名称: ${row.taskName}<br/>类型: ${getTaskTypeText(row.taskType)}<br/>状态: ${getStatusText(row.status)}<br/>描述: ${row.description || '无'}`,
    '任务详情',
    { dangerouslyUseHTMLString: true }
  )
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      if (isEdit.value && formData.id) {
        await updateTask(formData.id, formData)
        ElMessage.success('更新成功')
      } else {
        await createTask(formData)
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      loadTasks()
    } catch {
      // 错误已在拦截器中处理
    }
  })
}

// 删除任务
const handleDelete = (row: Record<string, any>) => {
  ElMessageBox.confirm(`确定要删除任务 "${row.taskName}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        await deleteTask(row.id)
        ElMessage.success('删除成功')
        loadTasks()
      } catch {
        // 错误已在拦截器中处理
      }
    })
    .catch(() => {
      // 取消删除
    })
}

// 发布任务
const handlePublish = (row: Record<string, any>) => {
  ElMessageBox.confirm(`确定要发布任务 "${row.taskName}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        await publishTask(row.id)
        ElMessage.success('发布成功')
        loadTasks()
      } catch {
        // 错误已在拦截器中处理
      }
    })
    .catch(() => {
      // 取消
    })
}

// 仿真弹窗
const simDialogVisible = ref(false)
const simFormRef = ref<FormInstance>()
const simFormData = reactive({
  taskId: undefined as number | undefined,
  deviceId: '',
  speed: 1
})
const simResult = ref<Record<string, any> | null>(null)
const simLoading = ref(false)

const simFormRules: FormRules = {
  deviceId: [{ required: true, message: '请输入设备ID', trigger: 'blur' }],
  speed: [{ required: true, message: '请输入倍速', trigger: 'blur' }]
}

// 打开仿真弹窗
const handleSimulate = (row: Record<string, any>) => {
  simFormData.taskId = row.id
  simFormData.deviceId = ''
  simFormData.speed = 1
  simResult.value = null
  simDialogVisible.value = true
}

// 执行仿真
const handleSimSubmit = async () => {
  if (!simFormRef.value) return
  await simFormRef.value.validate(async (valid) => {
    if (!valid) return
    simLoading.value = true
    try {
      const res = await startSimulation({
        taskId: simFormData.taskId,
        deviceId: simFormData.deviceId,
        speed: simFormData.speed
      })
      simResult.value = res
      ElMessage.success('仿真完成')
    } catch {
      // 错误已在拦截器中处理
    } finally {
      simLoading.value = false
    }
  })
}

// 分页变化
const handlePageChange = (page: number) => {
  queryParams.pageNum = page
  loadTasks()
}

const handleSizeChange = (size: number) => {
  queryParams.pageSize = size
  queryParams.pageNum = 1
  loadTasks()
}

onMounted(() => {
  loadTasks()
})
</script>

<template>
  <div class="app-container">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="任务名称">
          <el-input
            v-model="queryParams.taskName"
            placeholder="请输入任务名称"
            clearable
            style="width: 180px"
          />
        </el-form-item>
        <el-form-item label="任务类型">
          <el-select
            v-model="queryParams.taskType"
            placeholder="请选择任务类型"
            clearable
            style="width: 150px"
          >
            <el-option
              v-for="item in taskTypeOptions"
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
      <div class="table-toolbar">
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增任务</el-button>
      </div>
      <el-table
        v-loading="tableLoading"
        :data="tableData"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column prop="taskCode" label="任务编码" min-width="120" />
        <el-table-column prop="taskName" label="任务名称" min-width="120" />
        <el-table-column label="任务类型" min-width="100">
          <template #default="{ row }">
            {{ getTaskTypeText(row.taskType) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" min-width="90">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" min-width="160" />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" :icon="View" size="small" link @click="handleView(row)">
              查看
            </el-button>
            <el-button type="primary" :icon="Edit" size="small" link @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button type="danger" :icon="Delete" size="small" link @click="handleDelete(row)">
              删除
            </el-button>
            <el-button
              v-if="row.status === 'draft'"
              type="success"
              :icon="Promotion"
              size="small"
              link
              @click="handlePublish(row)"
            >
              发布
            </el-button>
            <el-button type="warning" :icon="Cpu" size="small" link @click="handleSimulate(row)">
              仿真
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

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="任务名称" prop="taskName">
          <el-input v-model="formData.taskName" placeholder="请输入任务名称" />
        </el-form-item>
        <el-form-item label="任务类型" prop="taskType">
          <el-select v-model="formData.taskType" placeholder="请选择任务类型" style="width: 100%">
            <el-option
              v-for="item in taskTypeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="DAG JSON" prop="dagJson">
          <el-input
            v-model="formData.dagJson"
            type="textarea"
            :rows="8"
            placeholder="请输入DAG JSON"
          />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            placeholder="请输入描述"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 仿真弹窗 -->
    <el-dialog
      v-model="simDialogVisible"
      title="任务仿真"
      width="550px"
      destroy-on-close
    >
      <el-form
        ref="simFormRef"
        :model="simFormData"
        :rules="simFormRules"
        label-width="100px"
      >
        <el-form-item label="设备ID" prop="deviceId">
          <el-input v-model="simFormData.deviceId" placeholder="请输入设备ID" />
        </el-form-item>
        <el-form-item label="倍速" prop="speed">
          <el-input-number
            v-model="simFormData.speed"
            :min="0.1"
            :max="10"
            :step="0.1"
            placeholder="倍速"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>

      <el-divider v-if="simResult" content-position="left">仿真结果</el-divider>
      <el-descriptions v-if="simResult" :column="1" border>
        <el-descriptions-item label="仿真ID">{{ simResult.id || simResult.simulationId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ simResult.status || '-' }}</el-descriptions-item>
        <el-descriptions-item label="耗时">{{ simResult.duration ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="结果摘要">{{ simResult.summary || simResult.result || '-' }}</el-descriptions-item>
      </el-descriptions>

      <template #footer>
        <el-button @click="simDialogVisible = false">关闭</el-button>
        <el-button type="primary" :loading="simLoading" @click="handleSimSubmit">执行仿真</el-button>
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
