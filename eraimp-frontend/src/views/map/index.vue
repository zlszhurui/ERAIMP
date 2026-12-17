<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh, Edit, Delete, View, RefreshRight, Location } from '@element-plus/icons-vue'
import {
  getMapList,
  createMap,
  updateMap,
  deleteMap,
  syncMap,
  getMapPoints,
  addMapPoint
} from '@/api/map'
import type { FormInstance, FormRules } from 'element-plus'

defineOptions({
  name: 'MapPage'
})

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  mapName: '',
  mapType: '',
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
  mapCode: '',
  mapName: '',
  mapType: '',
  width: undefined,
  height: undefined,
  resolution: undefined,
  version: '',
  status: ''
})

const formRules: FormRules = {
  mapCode: [{ required: true, message: '请输入地图编码', trigger: 'blur' }],
  mapName: [{ required: true, message: '请输入地图名称', trigger: 'blur' }],
  mapType: [{ required: true, message: '请选择地图类型', trigger: 'change' }]
}

// 地图类型选项
const mapTypeOptions = [
  { label: '栅格地图', value: 'grid' },
  { label: '矢量地图', value: 'vector' },
  { label: '拓扑地图', value: 'topology' },
  { label: '混合地图', value: 'hybrid' }
]

// 状态选项
const statusOptions = [
  { label: '编辑中', value: 'editing' },
  { label: '已同步', value: 'synced' },
  { label: '已发布', value: 'published' },
  { label: '已废弃', value: 'deprecated' }
]

// 获取状态标签类型
const getStatusTag = (status: string) => {
  switch (status) {
    case 'editing':
      return 'info'
    case 'synced':
      return 'warning'
    case 'published':
      return 'success'
    case 'deprecated':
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

// 获取地图类型文本
const getMapTypeText = (type: string) => {
  const item = mapTypeOptions.find((o) => o.value === type)
  return item ? item.label : type
}

// 加载地图列表
const loadMaps = async () => {
  tableLoading.value = true
  try {
    const res = await getMapList(queryParams)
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
  loadMaps()
}

// 重置
const handleReset = () => {
  queryParams.mapName = ''
  queryParams.mapType = ''
  queryParams.status = ''
  queryParams.pageNum = 1
  loadMaps()
}

// 重置表单
const resetForm = () => {
  formData.id = undefined
  formData.mapCode = ''
  formData.mapName = ''
  formData.mapType = ''
  formData.width = undefined
  formData.height = undefined
  formData.resolution = undefined
  formData.version = ''
  formData.status = ''
}

// 打开新增弹窗
const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增地图'
  resetForm()
  dialogVisible.value = true
}

// 打开编辑弹窗
const handleEdit = (row: Record<string, any>) => {
  isEdit.value = true
  dialogTitle.value = '编辑地图'
  Object.assign(formData, row)
  dialogVisible.value = true
}

// 查看详情
const handleView = (row: Record<string, any>) => {
  ElMessageBox.alert(
    `地图编码: ${row.mapCode}<br/>地图名称: ${row.mapName}<br/>类型: ${getMapTypeText(row.mapType)}<br/>宽: ${row.width}<br/>高: ${row.height}<br/>分辨率: ${row.resolution}<br/>版本: ${row.version}<br/>状态: ${getStatusText(row.status)}`,
    '地图详情',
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
        await updateMap(formData.id, formData)
        ElMessage.success('更新成功')
      } else {
        await createMap(formData)
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      loadMaps()
    } catch {
      // 错误已在拦截器中处理
    }
  })
}

// 删除地图
const handleDelete = (row: Record<string, any>) => {
  ElMessageBox.confirm(`确定要删除地图 "${row.mapName}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        await deleteMap(row.id)
        ElMessage.success('删除成功')
        loadMaps()
      } catch {
        // 错误已在拦截器中处理
      }
    })
    .catch(() => {
      // 取消删除
    })
}

// 同步地图
const handleSync = (row: Record<string, any>) => {
  ElMessageBox.confirm(`确定要同步地图 "${row.mapName}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        const res = await syncMap(row.id)
        ElMessage.success('同步成功')
        ElMessageBox.alert(
          `同步结果：<br/>${JSON.stringify(res, null, 2)}`,
          '同步结果',
          { dangerouslyUseHTMLString: true }
        )
        loadMaps()
      } catch {
        // 错误已在拦截器中处理
      }
    })
    .catch(() => {
      // 取消
    })
}

// 点位管理弹窗
const pointDialogVisible = ref(false)
const currentMapId = ref<number>()
const currentMapName = ref('')
const pointTableData = ref<Record<string, any>[]>([])
const pointLoading = ref(false)

// 打开点位管理
const handlePoints = async (row: Record<string, any>) => {
  currentMapId.value = row.id
  currentMapName.value = row.mapName
  pointDialogVisible.value = true
  await loadPoints()
}

// 加载点位列表
const loadPoints = async () => {
  if (!currentMapId.value) return
  pointLoading.value = true
  try {
    const res = await getMapPoints(currentMapId.value as number)
    pointTableData.value = res.rows || res.list || res || []
  } catch {
    // 错误已在拦截器中处理
  } finally {
    pointLoading.value = false
  }
}

// 新增点位弹窗
const pointFormVisible = ref(false)
const pointFormRef = ref<FormInstance>()
const pointFormData = reactive<Record<string, any>>({
  pointName: '',
  pointType: '',
  x: undefined,
  y: undefined,
  description: ''
})

const pointFormRules: FormRules = {
  pointName: [{ required: true, message: '请输入点位名称', trigger: 'blur' }],
  x: [{ required: true, message: '请输入X坐标', trigger: 'blur' }],
  y: [{ required: true, message: '请输入Y坐标', trigger: 'blur' }]
}

const handleAddPoint = () => {
  pointFormData.pointName = ''
  pointFormData.pointType = ''
  pointFormData.x = undefined
  pointFormData.y = undefined
  pointFormData.description = ''
  pointFormVisible.value = true
}

const handlePointSubmit = async () => {
  if (!pointFormRef.value || !currentMapId.value) return
  await pointFormRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      await addMapPoint(currentMapId.value as number, pointFormData)
      ElMessage.success('新增点位成功')
      pointFormVisible.value = false
      loadPoints()
    } catch {
      // 错误已在拦截器中处理
    }
  })
}

// 分页变化
const handlePageChange = (page: number) => {
  queryParams.pageNum = page
  loadMaps()
}

const handleSizeChange = (size: number) => {
  queryParams.pageSize = size
  queryParams.pageNum = 1
  loadMaps()
}

onMounted(() => {
  loadMaps()
})
</script>

<template>
  <div class="app-container">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="地图名称">
          <el-input
            v-model="queryParams.mapName"
            placeholder="请输入地图名称"
            clearable
            style="width: 180px"
          />
        </el-form-item>
        <el-form-item label="地图类型">
          <el-select
            v-model="queryParams.mapType"
            placeholder="请选择地图类型"
            clearable
            style="width: 150px"
          >
            <el-option
              v-for="item in mapTypeOptions"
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
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增地图</el-button>
      </div>
      <el-table
        v-loading="tableLoading"
        :data="tableData"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column prop="mapCode" label="地图编码" min-width="120" />
        <el-table-column prop="mapName" label="地图名称" min-width="120" />
        <el-table-column label="地图类型" min-width="100">
          <template #default="{ row }">
            {{ getMapTypeText(row.mapType) }}
          </template>
        </el-table-column>
        <el-table-column label="宽高" min-width="100">
          <template #default="{ row }">
            {{ row.width }} x {{ row.height }}
          </template>
        </el-table-column>
        <el-table-column prop="resolution" label="分辨率" min-width="100" />
        <el-table-column prop="version" label="版本" min-width="80" />
        <el-table-column label="状态" min-width="90">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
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
            <el-button type="warning" :icon="RefreshRight" size="small" link @click="handleSync(row)">
              同步
            </el-button>
            <el-button type="info" :icon="Location" size="small" link @click="handlePoints(row)">
              点位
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
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="地图编码" prop="mapCode">
              <el-input v-model="formData.mapCode" placeholder="请输入地图编码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="地图名称" prop="mapName">
              <el-input v-model="formData.mapName" placeholder="请输入地图名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="地图类型" prop="mapType">
              <el-select v-model="formData.mapType" placeholder="请选择地图类型" style="width: 100%">
                <el-option
                  v-for="item in mapTypeOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="版本" prop="version">
              <el-input v-model="formData.version" placeholder="请输入版本" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="宽度" prop="width">
              <el-input-number v-model="formData.width" :min="0" placeholder="宽度" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="高度" prop="height">
              <el-input-number v-model="formData.height" :min="0" placeholder="高度" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="分辨率" prop="resolution">
              <el-input-number v-model="formData.resolution" :min="0" :step="0.01" placeholder="分辨率" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 点位管理弹窗 -->
    <el-dialog
      v-model="pointDialogVisible"
      :title="`点位管理 - ${currentMapName}`"
      width="800px"
      destroy-on-close
    >
      <div class="table-toolbar">
        <el-button type="primary" :icon="Plus" @click="handleAddPoint">新增点位</el-button>
      </div>
      <el-table
        v-loading="pointLoading"
        :data="pointTableData"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column prop="pointName" label="点位名称" min-width="120" />
        <el-table-column prop="pointType" label="点位类型" min-width="100" />
        <el-table-column prop="x" label="X坐标" min-width="80" />
        <el-table-column prop="y" label="Y坐标" min-width="80" />
        <el-table-column prop="description" label="描述" min-width="150" />
      </el-table>

      <!-- 新增点位表单弹窗 -->
      <el-dialog
        v-model="pointFormVisible"
        title="新增点位"
        width="500px"
        append-to-body
        destroy-on-close
      >
        <el-form
          ref="pointFormRef"
          :model="pointFormData"
          :rules="pointFormRules"
          label-width="100px"
        >
          <el-form-item label="点位名称" prop="pointName">
            <el-input v-model="pointFormData.pointName" placeholder="请输入点位名称" />
          </el-form-item>
          <el-form-item label="点位类型" prop="pointType">
            <el-input v-model="pointFormData.pointType" placeholder="请输入点位类型" />
          </el-form-item>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="X坐标" prop="x">
                <el-input-number v-model="pointFormData.x" :step="0.01" placeholder="X坐标" style="width: 100%" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="Y坐标" prop="y">
                <el-input-number v-model="pointFormData.y" :step="0.01" placeholder="Y坐标" style="width: 100%" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="描述" prop="description">
            <el-input
              v-model="pointFormData.description"
              type="textarea"
              :rows="2"
              placeholder="请输入描述"
            />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="pointFormVisible = false">取消</el-button>
          <el-button type="primary" @click="handlePointSubmit">确定</el-button>
        </template>
      </el-dialog>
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
