<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh, Edit, Delete, Upload, Download } from '@element-plus/icons-vue'
import {
  getAdaptersApi,
  addAdapterApi,
  updateAdapterApi,
  deleteAdapterApi,
  downloadAdapterFileApi,
  updateAdapterStatusApi
} from '@/api/adapter'
import type { Adapter, AdapterQuery } from '@/types/adapter'
import type { FormInstance, FormRules, UploadInstance } from 'element-plus'

defineOptions({ name: 'AdapterPage' })

const queryParams = reactive<AdapterQuery>({
  pageNum: 1,
  pageSize: 10,
  adapterName: '',
  manufacturer: '',
  robotModel: '',
  protocolType: '',
  status: ''
})

const tableData = ref<Adapter[]>([])
const total = ref(0)
const tableLoading = ref(false)

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref<FormInstance>()
const isEdit = ref(false)

const formData = reactive<Partial<Adapter>>({
  adapterCode: '',
  adapterName: '',
  manufacturer: '',
  robotModel: '',
  protocolType: '',
  adapterType: 'all',
  version: '1.0.0',
  entryClass: '',
  configSchema: '',
  description: ''
})

const formRules: FormRules = {
  adapterCode: [{ required: true, message: '请输入适配器编码', trigger: 'blur' }],
  adapterName: [{ required: true, message: '请输入适配器名称', trigger: 'blur' }],
  manufacturer: [{ required: true, message: '请输入厂家', trigger: 'blur' }],
  robotModel: [{ required: true, message: '请输入机器人型号', trigger: 'blur' }],
  protocolType: [{ required: true, message: '请选择协议类型', trigger: 'change' }],
  adapterType: [{ required: true, message: '请选择适配器类型', trigger: 'change' }]
}

const manufacturerOptions = [
  { label: '中移科创', value: '中移科创' },
  { label: '宇树科技', value: '宇树科技' },
  { label: '云深处', value: '云深处' },
  { label: '朗驰', value: '朗驰' },
  { label: '高科', value: '高科' },
  { label: '其他', value: '其他' }
]

const protocolTypeOptions = [
  { label: 'RobDog (ROS2+MQTT)', value: 'robdog' },
  { label: 'MQTT', value: 'mqtt' },
  { label: 'ROS2', value: 'ros2' },
  { label: 'Modbus TCP', value: 'modbus' },
  { label: 'HTTP', value: 'http' },
  { label: 'TCP', value: 'tcp' }
]

const adapterTypeOptions = [
  { label: '全协议', value: 'all' },
  { label: '遥测采集', value: 'telemetry' },
  { label: '动作控制', value: 'control' },
  { label: '状态监控', value: 'status' }
]

const statusOptions = [
  { label: '已启用', value: 'enabled' },
  { label: '已禁用', value: 'disabled' },
  { label: '测试中', value: 'testing' }
]

function getStatusTag(status: string) {
  switch (status) {
    case 'enabled': return 'success'
    case 'disabled': return 'info'
    case 'testing': return 'warning'
    default: return 'info'
  }
}

function getStatusText(status: string) {
  switch (status) {
    case 'enabled': return '已启用'
    case 'disabled': return '已禁用'
    case 'testing': return '测试中'
    default: return '未知'
  }
}

function getProtocolText(type: string) {
  const item = protocolTypeOptions.find(o => o.value === type)
  return item ? item.label : type
}

function getAdapterTypeText(type: string) {
  const item = adapterTypeOptions.find(o => o.value === type)
  return item ? item.label : type
}

function formatFileSize(bytes?: number) {
  if (!bytes || bytes === 0) return '-'
  const units = ['B', 'KB', 'MB', 'GB']
  let i = 0
  let size = bytes
  while (size >= 1024 && i < units.length - 1) {
    size /= 1024
    i++
  }
  return size.toFixed(1) + ' ' + units[i]
}

const loadAdapters = async () => {
  tableLoading.value = true
  try {
    const res = await getAdaptersApi(queryParams)
    tableData.value = res.rows || []
    total.value = res.total || 0
  } catch {
    // handled by interceptor
  } finally {
    tableLoading.value = false
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  loadAdapters()
}

const handleReset = () => {
  queryParams.adapterName = ''
  queryParams.manufacturer = ''
  queryParams.robotModel = ''
  queryParams.protocolType = ''
  queryParams.status = ''
  queryParams.pageNum = 1
  loadAdapters()
}

const resetForm = () => {
  formData.id = undefined
  formData.adapterCode = ''
  formData.adapterName = ''
  formData.manufacturer = ''
  formData.robotModel = ''
  formData.protocolType = ''
  formData.adapterType = 'all'
  formData.version = '1.0.0'
  formData.entryClass = ''
  formData.configSchema = ''
  formData.description = ''
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增适配器'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row: Adapter) => {
  isEdit.value = true
  dialogTitle.value = '编辑适配器'
  Object.assign(formData, row)
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      if (isEdit.value && formData.id) {
        await updateAdapterApi(formData.id, formData)
        ElMessage.success('更新成功')
      } else {
        await addAdapterApi(formData)
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      loadAdapters()
    } catch {
      // handled by interceptor
    }
  })
}

const handleDelete = (row: Adapter) => {
  ElMessageBox.confirm(`确定要删除适配器 "${row.adapterName}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteAdapterApi(row.id!)
      ElMessage.success('删除成功')
      loadAdapters()
    } catch {
      // handled
    }
  }).catch(() => {})
}

const handleStatusChange = async (row: Adapter, status: string) => {
  try {
    await updateAdapterStatusApi(row.id!, status)
    ElMessage.success('状态更新成功')
    loadAdapters()
  } catch {
    // handled
  }
}

// 文件上传
const uploadVisible = ref(false)
const uploadAdapterId = ref<number>(0)
const uploadAdapterName = ref('')
const uploadRef = ref<UploadInstance>()

const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${localStorage.getItem('token') || ''}`
}))

const handleUpload = (row: Adapter) => {
  uploadAdapterId.value = row.id!
  uploadAdapterName.value = row.adapterName
  uploadVisible.value = true
}

const handleUploadSuccess = () => {
  ElMessage.success('文件上传成功')
  uploadVisible.value = false
  loadAdapters()
}

const handleDownload = (row: Adapter) => {
  if (!row.fileName) {
    ElMessage.warning('该适配器未上传文件')
    return
  }
  const token = localStorage.getItem('token')
  const xhr = new XMLHttpRequest()
  xhr.open('GET', downloadAdapterFileApi(row.id!), true)
  xhr.responseType = 'blob'
  if (token) {
    xhr.setRequestHeader('Authorization', `Bearer ${token}`)
  }
  xhr.onload = () => {
    if (xhr.status === 200) {
      const blob = xhr.response
      const url = window.URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = row.fileName || 'adapter-file'
      document.body.appendChild(a)
      a.click()
      document.body.removeChild(a)
      window.URL.revokeObjectURL(url)
    } else {
      ElMessage.error('下载失败')
    }
  }
  xhr.send()
}

const handlePageChange = (page: number) => {
  queryParams.pageNum = page
  loadAdapters()
}

const handleSizeChange = (size: number) => {
  queryParams.pageSize = size
  queryParams.pageNum = 1
  loadAdapters()
}

onMounted(() => {
  loadAdapters()
})
</script>

<template>
  <div class="app-container">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="适配器名称">
          <el-input v-model="queryParams.adapterName" placeholder="请输入名称" clearable style="width: 160px" />
        </el-form-item>
        <el-form-item label="厂家">
          <el-select v-model="queryParams.manufacturer" placeholder="请选择" clearable style="width: 130px">
            <el-option v-for="item in manufacturerOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="协议类型">
          <el-select v-model="queryParams.protocolType" placeholder="请选择" clearable style="width: 140px">
            <el-option v-for="item in protocolTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 100px">
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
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
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增适配器</el-button>
      </div>
      <el-table v-loading="tableLoading" :data="tableData" border stripe style="width: 100%">
        <el-table-column prop="adapterCode" label="适配器编码" min-width="140" />
        <el-table-column prop="adapterName" label="适配器名称" min-width="160" />
        <el-table-column prop="manufacturer" label="厂家" min-width="100" />
        <el-table-column prop="robotModel" label="机器人型号" min-width="100" />
        <el-table-column label="协议类型" min-width="130">
          <template #default="{ row }">
            {{ getProtocolText(row.protocolType) }}
          </template>
        </el-table-column>
        <el-table-column label="适配类型" min-width="90">
          <template #default="{ row }">
            {{ getAdapterTypeText(row.adapterType) }}
          </template>
        </el-table-column>
        <el-table-column prop="version" label="版本" width="80" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-dropdown @command="(cmd: string) => handleStatusChange(row as Adapter, cmd)" trigger="click">
              <el-tag :type="getStatusTag(row.status)" style="cursor: pointer">
                {{ getStatusText(row.status) }}
              </el-tag>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="enabled">启用</el-dropdown-item>
                  <el-dropdown-item command="disabled">禁用</el-dropdown-item>
                  <el-dropdown-item command="testing">测试中</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
        <el-table-column label="文件" width="120">
          <template #default="{ row }">
            <span v-if="row.fileName" style="font-size: 12px; color: #6B7585">
              {{ formatFileSize(row.fileSize) }}
            </span>
            <span v-else style="color: #9DA6B5">未上传</span>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" min-width="160" />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" :icon="Edit" size="small" link @click="handleEdit(row as Adapter)">编辑</el-button>
            <el-button type="success" :icon="Upload" size="small" link @click="handleUpload(row as Adapter)">上传</el-button>
            <el-button type="warning" :icon="Download" size="small" link @click="handleDownload(row as Adapter)" :disabled="!row.fileName">下载</el-button>
            <el-button type="danger" :icon="Delete" size="small" link @click="handleDelete(row as Adapter)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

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
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="680px" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="适配器编码" prop="adapterCode">
              <el-input v-model="formData.adapterCode" placeholder="如 robdog-cm-m2s" :disabled="isEdit" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="适配器名称" prop="adapterName">
              <el-input v-model="formData.adapterName" placeholder="请输入名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="厂家" prop="manufacturer">
              <el-select v-model="formData.manufacturer" placeholder="请选择" style="width: 100%" filterable allow-create>
                <el-option v-for="item in manufacturerOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="机器人型号" prop="robotModel">
              <el-input v-model="formData.robotModel" placeholder="如 CM-M2-S" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="协议类型" prop="protocolType">
              <el-select v-model="formData.protocolType" placeholder="请选择" style="width: 100%">
                <el-option v-for="item in protocolTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="适配类型" prop="adapterType">
              <el-select v-model="formData.adapterType" placeholder="请选择" style="width: 100%">
                <el-option v-for="item in adapterTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="版本" prop="version">
              <el-input v-model="formData.version" placeholder="1.0.0" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="入口类" prop="entryClass">
              <el-input v-model="formData.entryClass" placeholder="com.eraimp.adapter.xxx.XxxAdapter" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="配置Schema" prop="configSchema">
              <el-input v-model="formData.configSchema" type="textarea" :rows="3" placeholder='{"properties":{"key":{"type":"string"}}}' />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="描述" prop="description">
              <el-input v-model="formData.description" type="textarea" :rows="2" placeholder="适配器功能描述" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 文件上传弹窗 -->
    <el-dialog v-model="uploadVisible" title="上传适配器文件" width="500px" destroy-on-close>
      <el-alert :title="`正在为「${uploadAdapterName}」上传适配器文件`" type="info" :closable="false" style="margin-bottom: 16px" />
      <el-upload
        ref="uploadRef"
        :action="`/api/v1/adapters/${uploadAdapterId}/upload`"
        :headers="uploadHeaders"
        :on-success="handleUploadSuccess"
        :limit="1"
        drag
      >
        <el-icon class="el-icon--upload"><Upload /></el-icon>
        <div class="el-upload__text">拖拽文件到此处 或 <em>点击上传</em></div>
        <template #tip>
          <div class="el-upload__tip">支持 .jar / .py / .zip 文件，最大 100MB</div>
        </template>
      </el-upload>
    </el-dialog>
  </div>
</template>

<style scoped>
.search-card { margin-bottom: 20px; }
.table-card { margin-bottom: 20px; }
.table-toolbar { margin-bottom: 16px; }
.pagination { margin-top: 20px; justify-content: flex-end; }
</style>
