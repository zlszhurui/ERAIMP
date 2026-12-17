<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Delete, Search, Refresh } from '@element-plus/icons-vue'
import {
  getPathList,
  createPath,
  deletePath,
  getZoneList,
  createZone,
  deleteZone
} from '@/api/resource'
import type { FormInstance, FormRules } from 'element-plus'

defineOptions({
  name: 'ResourcePage'
})

// 当前标签页
const activeTab = ref('paths')

// ============ 路径管理 ============
const pathQueryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  pathName: ''
})

const pathTableData = ref<Record<string, any>[]>([])
const pathTotal = ref(0)
const pathLoading = ref(false)

// 路径新增弹窗
const pathDialogVisible = ref(false)
const pathFormRef = ref<FormInstance>()
const pathFormData = reactive<Record<string, any>>({
  pathName: '',
  pathType: '',
  startPoint: '',
  endPoint: '',
  description: ''
})

const pathFormRules: FormRules = {
  pathName: [{ required: true, message: '请输入路径名称', trigger: 'blur' }]
}

// 加载路径列表
const loadPaths = async () => {
  pathLoading.value = true
  try {
    const res = await getPathList(pathQueryParams)
    pathTableData.value = res.rows || res.list || []
    pathTotal.value = res.total || 0
  } catch {
    // 错误已在拦截器中处理
  } finally {
    pathLoading.value = false
  }
}

// 搜索路径
const handlePathSearch = () => {
  pathQueryParams.pageNum = 1
  loadPaths()
}

// 重置路径搜索
const handlePathReset = () => {
  pathQueryParams.pathName = ''
  pathQueryParams.pageNum = 1
  loadPaths()
}

// 新增路径弹窗
const handleAddPath = () => {
  pathFormData.pathName = ''
  pathFormData.pathType = ''
  pathFormData.startPoint = ''
  pathFormData.endPoint = ''
  pathFormData.description = ''
  pathDialogVisible.value = true
}

// 提交路径
const handlePathSubmit = async () => {
  if (!pathFormRef.value) return
  await pathFormRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      await createPath(pathFormData)
      ElMessage.success('新增路径成功')
      pathDialogVisible.value = false
      loadPaths()
    } catch {
      // 错误已在拦截器中处理
    }
  })
}

// 删除路径
const handleDeletePath = (row: Record<string, any>) => {
  ElMessageBox.confirm(`确定要删除路径 "${row.pathName}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        await deletePath(row.id)
        ElMessage.success('删除成功')
        loadPaths()
      } catch {
        // 错误已在拦截器中处理
      }
    })
    .catch(() => {
      // 取消
    })
}

// 路径分页
const handlePathPageChange = (page: number) => {
  pathQueryParams.pageNum = page
  loadPaths()
}

const handlePathSizeChange = (size: number) => {
  pathQueryParams.pageSize = size
  pathQueryParams.pageNum = 1
  loadPaths()
}

// ============ 禁行区域管理 ============
const zoneQueryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  zoneName: ''
})

const zoneTableData = ref<Record<string, any>[]>([])
const zoneTotal = ref(0)
const zoneLoading = ref(false)

// 区域新增弹窗
const zoneDialogVisible = ref(false)
const zoneFormRef = ref<FormInstance>()
const zoneFormData = reactive<Record<string, any>>({
  zoneName: '',
  zoneType: '',
  boundaryJson: '',
  description: ''
})

const zoneFormRules: FormRules = {
  zoneName: [{ required: true, message: '请输入区域名称', trigger: 'blur' }],
  boundaryJson: [{ required: true, message: '请输入边界坐标JSON', trigger: 'blur' }]
}

// 加载区域列表
const loadZones = async () => {
  zoneLoading.value = true
  try {
    const res = await getZoneList(zoneQueryParams)
    zoneTableData.value = res.rows || res.list || []
    zoneTotal.value = res.total || 0
  } catch {
    // 错误已在拦截器中处理
  } finally {
    zoneLoading.value = false
  }
}

// 搜索区域
const handleZoneSearch = () => {
  zoneQueryParams.pageNum = 1
  loadZones()
}

// 重置区域搜索
const handleZoneReset = () => {
  zoneQueryParams.zoneName = ''
  zoneQueryParams.pageNum = 1
  loadZones()
}

// 新增区域弹窗
const handleAddZone = () => {
  zoneFormData.zoneName = ''
  zoneFormData.zoneType = ''
  zoneFormData.boundaryJson = ''
  zoneFormData.description = ''
  zoneDialogVisible.value = true
}

// 提交区域
const handleZoneSubmit = async () => {
  if (!zoneFormRef.value) return
  await zoneFormRef.value.validate(async (valid) => {
    if (!valid) return
    // 验证 JSON 格式
    try {
      JSON.parse(zoneFormData.boundaryJson)
    } catch {
      ElMessage.error('边界坐标JSON格式不正确')
      return
    }
    try {
      await createZone({
        ...zoneFormData,
        boundary: JSON.parse(zoneFormData.boundaryJson)
      })
      ElMessage.success('新增区域成功')
      zoneDialogVisible.value = false
      loadZones()
    } catch {
      // 错误已在拦截器中处理
    }
  })
}

// 删除区域
const handleDeleteZone = (row: Record<string, any>) => {
  ElMessageBox.confirm(`确定要删除区域 "${row.zoneName}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        await deleteZone(row.id)
        ElMessage.success('删除成功')
        loadZones()
      } catch {
        // 错误已在拦截器中处理
      }
    })
    .catch(() => {
      // 取消
    })
}

// 区域分页
const handleZonePageChange = (page: number) => {
  zoneQueryParams.pageNum = page
  loadZones()
}

const handleZoneSizeChange = (size: number) => {
  zoneQueryParams.pageSize = size
  zoneQueryParams.pageNum = 1
  loadZones()
}

// 标签页切换
const handleTabChange = (tab: string | number) => {
  if (tab === 'zones' && zoneTableData.value.length === 0) {
    loadZones()
  }
}

onMounted(() => {
  loadPaths()
})
</script>

<template>
  <div class="app-container">
    <el-tabs v-model="activeTab" @tab-change="handleTabChange">
      <!-- 路径管理 -->
      <el-tab-pane label="路径管理" name="paths">
        <!-- 搜索栏 -->
        <el-card shadow="never" class="search-card">
          <el-form :inline="true" :model="pathQueryParams">
            <el-form-item label="路径名称">
              <el-input
                v-model="pathQueryParams.pathName"
                placeholder="请输入路径名称"
                clearable
                style="width: 180px"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :icon="Search" @click="handlePathSearch">搜索</el-button>
              <el-button :icon="Refresh" @click="handlePathReset">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 路径表格 -->
        <el-card shadow="never" class="table-card">
          <div class="table-toolbar">
            <el-button type="primary" :icon="Plus" @click="handleAddPath">新增路径</el-button>
          </div>
          <el-table
            v-loading="pathLoading"
            :data="pathTableData"
            border
            stripe
            style="width: 100%"
          >
            <el-table-column prop="pathName" label="路径名称" min-width="120" />
            <el-table-column prop="pathType" label="路径类型" min-width="100" />
            <el-table-column prop="startPoint" label="起点" min-width="100" />
            <el-table-column prop="endPoint" label="终点" min-width="100" />
            <el-table-column prop="description" label="描述" min-width="150" />
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button type="danger" :icon="Delete" size="small" link @click="handleDeletePath(row)">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <el-pagination
            v-model:current-page="pathQueryParams.pageNum"
            v-model:page-size="pathQueryParams.pageSize"
            :page-sizes="[10, 20, 50, 100]"
            :total="pathTotal"
            layout="total, sizes, prev, pager, next, jumper"
            class="pagination"
            @size-change="handlePathSizeChange"
            @current-change="handlePathPageChange"
          />
        </el-card>
      </el-tab-pane>

      <!-- 禁行区域管理 -->
      <el-tab-pane label="禁行区域" name="zones">
        <!-- 搜索栏 -->
        <el-card shadow="never" class="search-card">
          <el-form :inline="true" :model="zoneQueryParams">
            <el-form-item label="区域名称">
              <el-input
                v-model="zoneQueryParams.zoneName"
                placeholder="请输入区域名称"
                clearable
                style="width: 180px"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :icon="Search" @click="handleZoneSearch">搜索</el-button>
              <el-button :icon="Refresh" @click="handleZoneReset">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 区域表格 -->
        <el-card shadow="never" class="table-card">
          <div class="table-toolbar">
            <el-button type="primary" :icon="Plus" @click="handleAddZone">新增区域</el-button>
          </div>
          <el-table
            v-loading="zoneLoading"
            :data="zoneTableData"
            border
            stripe
            style="width: 100%"
          >
            <el-table-column prop="zoneName" label="区域名称" min-width="120" />
            <el-table-column prop="zoneType" label="区域类型" min-width="100" />
            <el-table-column label="边界坐标" min-width="250">
              <template #default="{ row }">
                <span>{{ JSON.stringify(row.boundary) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="描述" min-width="150" />
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button type="danger" :icon="Delete" size="small" link @click="handleDeleteZone(row)">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <el-pagination
            v-model:current-page="zoneQueryParams.pageNum"
            v-model:page-size="zoneQueryParams.pageSize"
            :page-sizes="[10, 20, 50, 100]"
            :total="zoneTotal"
            layout="total, sizes, prev, pager, next, jumper"
            class="pagination"
            @size-change="handleZoneSizeChange"
            @current-change="handleZonePageChange"
          />
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <!-- 新增路径弹窗 -->
    <el-dialog
      v-model="pathDialogVisible"
      title="新增路径"
      width="500px"
      destroy-on-close
    >
      <el-form
        ref="pathFormRef"
        :model="pathFormData"
        :rules="pathFormRules"
        label-width="100px"
      >
        <el-form-item label="路径名称" prop="pathName">
          <el-input v-model="pathFormData.pathName" placeholder="请输入路径名称" />
        </el-form-item>
        <el-form-item label="路径类型" prop="pathType">
          <el-input v-model="pathFormData.pathType" placeholder="请输入路径类型" />
        </el-form-item>
        <el-form-item label="起点" prop="startPoint">
          <el-input v-model="pathFormData.startPoint" placeholder="请输入起点" />
        </el-form-item>
        <el-form-item label="终点" prop="endPoint">
          <el-input v-model="pathFormData.endPoint" placeholder="请输入终点" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="pathFormData.description"
            type="textarea"
            :rows="3"
            placeholder="请输入描述"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pathDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handlePathSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 新增区域弹窗 -->
    <el-dialog
      v-model="zoneDialogVisible"
      title="新增禁行区域"
      width="550px"
      destroy-on-close
    >
      <el-form
        ref="zoneFormRef"
        :model="zoneFormData"
        :rules="zoneFormRules"
        label-width="100px"
      >
        <el-form-item label="区域名称" prop="zoneName">
          <el-input v-model="zoneFormData.zoneName" placeholder="请输入区域名称" />
        </el-form-item>
        <el-form-item label="区域类型" prop="zoneType">
          <el-input v-model="zoneFormData.zoneType" placeholder="请输入区域类型" />
        </el-form-item>
        <el-form-item label="边界坐标" prop="boundaryJson">
          <el-input
            v-model="zoneFormData.boundaryJson"
            type="textarea"
            :rows="6"
            placeholder='请输入边界坐标JSON，例如：[[0,0],[100,0],[100,100],[0,100]]'
          />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="zoneFormData.description"
            type="textarea"
            :rows="3"
            placeholder="请输入描述"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="zoneDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleZoneSubmit">确定</el-button>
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
