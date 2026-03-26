<template>
  <div class="device-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>设备管理</span>
          <el-button type="primary" @click="handleAdd">新增设备</el-button>
        </div>
      </template>

      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-form :inline="true" :model="queryParams">
          <el-form-item label="设备名称">
            <el-input v-model="queryParams.deviceName" placeholder="请输入设备名称" clearable />
          </el-form-item>
          <el-form-item label="设备类型">
            <el-select v-model="queryParams.typeId" placeholder="请选择类型" clearable style="width: 150px">
              <el-option v-for="type in deviceTypes" :key="type.typeId" :label="type.typeName" :value="type.typeId" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 120px">
              <el-option label="正常" value="正常" />
              <el-option label="借用中" value="借用中" />
              <el-option label="维修中" value="维修中" />
              <el-option label="报废" value="报废" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleQuery">查询</el-button>
            <el-button @click="resetQuery">重置</el-button>
            <el-button type="success" @click="handleExport">导出 Excel</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 表格 -->
      <el-table :data="deviceList" v-loading="loading" border style="width: 100%">
        <el-table-column prop="deviceId" label="ID" width="80" />
        <el-table-column label="图片" width="100">
          <template #default="{ row }">
            <el-image 
              style="width: 50px; height: 50px" 
              :src="row.image || '/placeholder.png'" 
              :preview-src-list="[row.image]"
              preview-teleported
            />
          </template>
        </el-table-column>
        <el-table-column prop="deviceName" label="设备名称" />
        <el-table-column prop="deviceType.typeName" label="类型" />
        <el-table-column prop="model" label="型号" />
        <el-table-column prop="lab.labName" label="所属实验室" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="queryParams.page"
          v-model:page-size="queryParams.size"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 设备弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '新增设备' : '编辑设备'"
      width="600px"
    >
      <el-form :model="deviceForm" :rules="deviceRules" ref="deviceFormRef" label-width="100px">
        <el-form-item label="设备名称" prop="deviceName">
          <el-input v-model="deviceForm.deviceName" />
        </el-form-item>
        <el-form-item label="设备图片">
          <el-upload
            class="avatar-uploader"
            action="/api/admin/upload"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :headers="uploadHeaders"
          >
            <img v-if="deviceForm.image" :src="deviceForm.image" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="设备类型" prop="typeId">
          <el-select v-model="deviceForm.typeId" placeholder="请选择类型">
            <el-option v-for="type in deviceTypes" :key="type.typeId" :label="type.typeName" :value="type.typeId" />
          </el-select>
        </el-form-item>
        <el-form-item label="设备型号" prop="model">
          <el-input v-model="deviceForm.model" />
        </el-form-item>
        <el-form-item label="实验室" prop="labId">
          <el-select v-model="deviceForm.labId" placeholder="请选择实验室">
            <el-option v-for="lab in labs" :key="lab.labId" :label="lab.labName" :value="lab.labId" />
          </el-select>
        </el-form-item>
        <el-form-item label="设备描述" prop="description">
          <el-input v-model="deviceForm.description" type="textarea" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="deviceForm.status">
            <el-radio label="正常">正常</el-radio>
            <el-radio label="借用中">借用中</el-radio>
            <el-radio label="维修中">维修中</el-radio>
            <el-radio label="报废">报废</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as XLSX from 'xlsx'
import deviceApi from '@/api/modules/device'

// 数据和 API
const loading = ref(false)
const deviceList = ref([])
const total = ref(0)
const deviceTypes = ref([])
const labs = ref([])
const dialogVisible = ref(false)
const dialogType = ref('add')
const deviceFormRef = ref(null)

const queryParams = reactive({
  page: 1,
  size: 10,
  deviceName: '',
  typeId: null,
  status: null
})

const deviceForm = reactive({
  deviceId: null,
  deviceName: '',
  image: '',
  typeId: null,
  model: '',
  labId: null,
  description: '',
  status: '正常'
})

const deviceRules = {
  deviceName: [{ required: true, message: '请输入设备名称', trigger: 'blur' }],
  typeId: [{ required: true, message: '请选择类型', trigger: 'change' }],
  labId: [{ required: true, message: '请选择实验室', trigger: 'change' }]
}

const uploadHeaders = {
  Authorization: `Bearer ${localStorage.getItem('token')}`
}

const getList = async () => {
  loading.value = true
  try {
    const res = await deviceApi.getList({
      page: queryParams.page - 1,
      size: queryParams.size,
      deviceName: queryParams.deviceName || null,
      typeId: queryParams.typeId || null,
      status: queryParams.status || null
    })
    if (res.code === 200) {
      deviceList.value = res.data.content
      total.value = res.data.totalElements
    }
  } catch (error) {
    console.error('获取设备列表失败:', error)
    ElMessage.error('获取设备列表失败')
  } finally {
    loading.value = false
  }
}

const getOptions = async () => {
  try {
    const [typesRes, labsRes] = await Promise.all([
      deviceApi.getTypes(),
      deviceApi.getLabs()
    ])
    if (typesRes.code === 200) deviceTypes.value = typesRes.data
    if (labsRes.code === 200) labs.value = labsRes.data
  } catch (error) {
    console.error('获取选项数据失败:', error)
  }
}

const handleQuery = () => {
  queryParams.page = 1
  getList()
}

const resetQuery = () => {
  Object.assign(queryParams, { page: 1, size: 10, deviceName: '', typeId: null, status: null })
  getList()
}

const handleAdd = () => {
  dialogType.value = 'add'
  Object.assign(deviceForm, { deviceId: null, deviceName: '', image: '', typeId: null, model: '', labId: null, description: '', status: '正常' })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogType.value = 'edit'
  Object.assign(deviceForm, row)
  deviceForm.typeId = row.deviceType?.typeId
  deviceForm.labId = row.lab?.labId
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该设备吗？', '提示', { type: 'warning' }).then(async () => {
    try {
      const res = await deviceApi.delete(row.deviceId)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        getList()
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

const handleUploadSuccess = (res) => {
  deviceForm.image = res.data.url
}

const submitForm = async () => {
  if (!deviceFormRef.value) return
  await deviceFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const data = {
          ...deviceForm,
          deviceType: { typeId: deviceForm.typeId },
          lab: { labId: deviceForm.labId }
        }
        
        let res
        if (dialogType.value === 'add') {
          res = await deviceApi.add(data)
        } else {
          res = await deviceApi.update(deviceForm.deviceId, data)
        }

        if (res.code === 200) {
          ElMessage.success(dialogType.value === 'add' ? '新增成功' : '修改成功')
          dialogVisible.value = false
          getList()
        } else {
          ElMessage.error(res.msg || '保存失败')
        }
      } catch (error) {
        console.error('保存设备失败:', error)
        ElMessage.error('保存失败')
      }
    }
  })
}

const handleExport = () => {
  const data = deviceList.value.map(item => ({
    'ID': item.deviceId,
    '设备名称': item.deviceName,
    '类型': item.deviceType.typeName,
    '型号': item.model,
    '实验室': item.lab.labName,
    '状态': getStatusLabel(item.status)
  }))
  const ws = XLSX.utils.json_to_sheet(data)
  const wb = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(wb, ws, '设备列表')
  XLSX.writeFile(wb, '设备列表.xlsx')
}

const getStatusLabel = (status) => {
  return status || '未知'
}

const getStatusType = (status) => {
  const map = {
    '正常': 'success',
    '借用中': 'warning',
    '维修中': 'danger',
    '报废': 'info'
  }
  return map[status] || ''
}

const handleSizeChange = (val) => {
  queryParams.size = val
  getList()
}

const handleCurrentChange = (val) => {
  queryParams.page = val
  getList()
}

onMounted(() => {
  getList()
  getOptions()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.search-bar {
  margin-bottom: 20px;
}
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
.avatar-uploader .avatar {
  width: 100px;
  height: 100px;
  display: block;
}
.avatar-uploader :deep(.el-upload) {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}
.avatar-uploader :deep(.el-upload:hover) {
  border-color: var(--el-color-primary);
}
.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 100px;
  height: 100px;
  text-align: center;
  line-height: 100px;
}
</style>
