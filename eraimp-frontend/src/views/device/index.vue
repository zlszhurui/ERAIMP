<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh, Edit, Delete } from '@element-plus/icons-vue'
import {
  getDevicesApi,
  addDeviceApi,
  updateDeviceApi,
  deleteDeviceApi
} from '@/api/device'
import type { Device, DeviceQuery } from '@/types/device'
import type { FormInstance, FormRules } from 'element-plus'

defineOptions({
  name: 'DevicePage'
})

// 查询参数
const queryParams = reactive<DeviceQuery>({
  pageNum: 1,
  pageSize: 10,
  deviceName: '',
  deviceType: '',
  status: '',
  protocolType: ''
})

// 表格数据
const tableData = ref<Device[]>([])
const total = ref(0)
const tableLoading = ref(false)

// 弹窗
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref<FormInstance>()
const isEdit = ref(false)

// 表单数据
const formData = reactive<Partial<Device>>({
  deviceCode: '',
  deviceName: '',
  deviceType: '',
  brand: '',
  model: '',
  serialNumber: '',
  ipAddress: '',
  port: undefined,
  protocolType: '',
  responsiblePerson: ''
})

const formRules: FormRules = {
  deviceCode: [{ required: true, message: '请输入设备编码', trigger: 'blur' }],
  deviceName: [{ required: true, message: '请输入设备名称', trigger: 'blur' }],
  deviceType: [{ required: true, message: '请选择设备类型', trigger: 'change' }],
  protocolType: [{ required: true, message: '请选择协议类型', trigger: 'change' }]
}

// 设备类型选项
const deviceTypeOptions = [
  { label: '机器人', value: 'robot' },
  { label: '无人机', value: 'drone' },
  { label: '摄像头', value: 'camera' },
  { label: '传感器', value: 'sensor' },
  { label: '控制器', value: 'controller' },
  { label: '网关', value: 'gateway' },
  { label: '其他', value: 'other' }
]

// 协议类型选项
const protocolTypeOptions = [
  { label: 'MQTT', value: 'mqtt' },
  { label: 'Modbus', value: 'modbus' },
  { label: 'HTTP', value: 'http' },
  { label: 'TCP', value: 'tcp' },
  { label: 'OPC UA', value: 'opcua' }
]

// 状态选项
const statusOptions = [
  { label: '在线', value: 'online' },
  { label: '离线', value: 'offline' },
  { label: '故障', value: 'fault' }
]

// 获取状态标签类型
const getStatusTag = (status: string) => {
  switch (status) {
    case 'online':
      return 'success'
    case 'offline':
      return 'info'
    case 'fault':
      return 'danger'
    default:
      return 'info'
  }
}

// 获取状态文本
const getStatusText = (status: string) => {
  switch (status) {
    case 'online':
      return '在线'
    case 'offline':
      return '离线'
    case 'fault':
      return '故障'
    default:
      return '未知'
  }
}

// 获取设备类型文本
const getDeviceTypeText = (type: string) => {
  const item = deviceTypeOptions.find((o) => o.value === type)
  return item ? item.label : type
}

// 获取协议类型文本
const getProtocolTypeText = (type: string) => {
  const item = protocolTypeOptions.find((o) => o.value === type)
  return item ? item.label : type
}

// 加载设备列表
const loadDevices = async () => {
  tableLoading.value = true
  try {
    const res = await getDevicesApi(queryParams)
    tableData.value = res.rows || []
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
  loadDevices()
}

// 重置
const handleReset = () => {
  queryParams.deviceName = ''
  queryParams.deviceType = ''
  queryParams.status = ''
  queryParams.protocolType = ''
  queryParams.pageNum = 1
  loadDevices()
}

// 打开新增弹窗
const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增设备'
  resetForm()
  dialogVisible.value = true
}

// 打开编辑弹窗
const handleEdit = (row: Record<string, any>) => {
  isEdit.value = true
  dialogTitle.value = '编辑设备'
  Object.assign(formData, row)
  dialogVisible.value = true
}

// 重置表单
const resetForm = () => {
  formData.id = undefined
  formData.deviceCode = ''
  formData.deviceName = ''
  formData.deviceType = ''
  formData.brand = ''
  formData.model = ''
  formData.serialNumber = ''
  formData.ipAddress = ''
  formData.port = undefined
  formData.protocolType = ''
  formData.responsiblePerson = ''
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      if (isEdit.value && formData.id) {
        await updateDeviceApi(formData.id, formData)
        ElMessage.success('更新成功')
      } else {
        await addDeviceApi(formData)
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      loadDevices()
    } catch {
      // 错误已在拦截器中处理
    }
  })
}

// 删除设备
const handleDelete = (row: Record<string, any>) => {
  ElMessageBox.confirm(`确定要删除设备 "${row.deviceName}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        await deleteDeviceApi(row.id)
        ElMessage.success('删除成功')
        loadDevices()
      } catch {
        // 错误已在拦截器中处理
      }
    })
    .catch(() => {
      // 取消删除
    })
}

// 分页变化
const handlePageChange = (page: number) => {
  queryParams.pageNum = page
  loadDevices()
}

const handleSizeChange = (size: number) => {
  queryParams.pageSize = size
  queryParams.pageNum = 1
  loadDevices()
}

onMounted(() => {
  loadDevices()
})
</script>

<template>
  <div class="app-container">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="设备名称">
          <el-input
            v-model="queryParams.deviceName"
            placeholder="请输入设备名称"
            clearable
            style="width: 180px"
          />
        </el-form-item>
        <el-form-item label="设备类型">
          <el-select
            v-model="queryParams.deviceType"
            placeholder="请选择设备类型"
            clearable
            style="width: 150px"
          >
            <el-option
              v-for="item in deviceTypeOptions"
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
        <el-form-item label="协议类型">
          <el-select
            v-model="queryParams.protocolType"
            placeholder="请选择协议类型"
            clearable
            style="width: 150px"
          >
            <el-option
              v-for="item in protocolTypeOptions"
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
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增设备</el-button>
      </div>
      <el-table
        v-loading="tableLoading"
        :data="tableData"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column prop="deviceCode" label="设备编码" min-width="120" />
        <el-table-column prop="deviceName" label="设备名称" min-width="120" />
        <el-table-column label="设备类型" min-width="100">
          <template #default="{ row }">
            {{ getDeviceTypeText(row.deviceType) }}
          </template>
        </el-table-column>
        <el-table-column label="协议类型" min-width="100">
          <template #default="{ row }">
            {{ getProtocolTypeText(row.protocolType) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" min-width="80">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="电量" min-width="80">
          <template #default="{ row }">
            <span v-if="row.batteryLevel !== null && row.batteryLevel !== undefined">
              {{ row.batteryLevel }}%
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="responsiblePerson" label="负责人" min-width="100" />
        <el-table-column prop="createdAt" label="创建时间" min-width="160" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" :icon="Edit" size="small" link @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button type="danger" :icon="Delete" size="small" link @click="handleDelete(row)">
              删除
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
            <el-form-item label="设备编码" prop="deviceCode">
              <el-input v-model="formData.deviceCode" placeholder="请输入设备编码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="设备名称" prop="deviceName">
              <el-input v-model="formData.deviceName" placeholder="请输入设备名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="设备类型" prop="deviceType">
              <el-select v-model="formData.deviceType" placeholder="请选择设备类型" style="width: 100%">
                <el-option
                  v-for="item in deviceTypeOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="协议类型" prop="protocolType">
              <el-select v-model="formData.protocolType" placeholder="请选择协议类型" style="width: 100%">
                <el-option
                  v-for="item in protocolTypeOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="品牌" prop="brand">
              <el-input v-model="formData.brand" placeholder="请输入品牌" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="型号" prop="model">
              <el-input v-model="formData.model" placeholder="请输入型号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="序列号" prop="serialNumber">
              <el-input v-model="formData.serialNumber" placeholder="请输入序列号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="负责人" prop="responsiblePerson">
              <el-input v-model="formData.responsiblePerson" placeholder="请输入负责人" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="IP地址" prop="ipAddress">
              <el-input v-model="formData.ipAddress" placeholder="请输入IP地址" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="端口" prop="port">
              <el-input-number v-model="formData.port" :min="1" :max="65535" placeholder="端口" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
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
