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

          <el-form-item label="设备分类">
            <el-select v-model="queryParams.deviceTypeCategory" placeholder="请选择分类" clearable style="width: 150px">
              <el-option label="固定设备" value="fixed" />
              <el-option label="国资设备" value="state" />
              <el-option label="仪器仪表" value="instrument" />
              <el-option label="易耗品" value="consumables" />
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
        <el-table-column prop="deviceCode" label="编号" width="80" />
        <el-table-column label="图片" width="100">
          <template #default="{ row }">
            <el-image 
              style="width: 50px; height: 50px" 
              :src="row.imageUrl || '/placeholder.png'" 
              :preview-src-list="[row.imageUrl]"
              preview-teleported
            />
          </template>
        </el-table-column>
        <el-table-column prop="deviceName" label="设备名称" />
        <el-table-column label="类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getCategoryType(row.deviceTypeCategory)">{{ getCategoryLabel(row.deviceTypeCategory) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="model" label="型号" />
        <el-table-column prop="lab.labName" label="所属实验室" />
        <el-table-column prop="managerName" label="管理员" />
        <el-table-column label="库存" width="80">
          <template #default="{ row }">
            {{ row.stock || 0 }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
            <el-button size="small" type="primary" @click="handleStock(row)">库存管理</el-button>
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
        <el-form-item label="设备编号" prop="deviceCode">
          <el-input v-model="deviceForm.deviceCode" placeholder="请输入设备编号" />
        </el-form-item>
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
            <img v-if="deviceForm.imageUrl" :src="deviceForm.imageUrl" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="设备型号" prop="model">
          <el-input v-model="deviceForm.model" />
        </el-form-item>
        <el-form-item label="实验室" prop="labId">
          <el-select v-model="deviceForm.labId" placeholder="请选择实验室" @change="handleLabChange">
            <el-option v-for="lab in labs" :key="lab.labId" :label="lab.labName" :value="lab.labId" />
          </el-select>
        </el-form-item>
        <el-form-item label="管理者" prop="managerId" v-if="deviceForm.labId">
          <el-select v-model="deviceForm.managerId" placeholder="请选择管理者">
            <el-option v-for="user in labManagers" :key="user.userId" :label="user.realName" :value="user.userId" />
          </el-select>
        </el-form-item>
        <el-form-item label="设备描述" prop="remark">
          <el-input v-model="deviceForm.remark" type="textarea" />
        </el-form-item>
        <el-form-item label="购置日期" prop="purchaseDate">
          <el-date-picker
            v-model="deviceForm.purchaseDate"
            type="date"
            placeholder="选择购置日期"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="启用日期" prop="enableDate">
          <el-date-picker
            v-model="deviceForm.enableDate"
            type="date"
            placeholder="选择启用日期"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="设备分类" prop="deviceTypeCategory">
          <el-select v-model="deviceForm.deviceTypeCategory" placeholder="请选择设备分类">
            <el-option label="固定设备" value="fixed" />
            <el-option label="国资设备" value="state" />
            <el-option label="仪器仪表" value="instrument" />
            <el-option label="易耗品" value="consumables" />
          </el-select>
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input v-model.number="deviceForm.stock" placeholder="请输入库存数量" type="number" min="0" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="deviceForm.status">
            <el-radio :value="'正常'">正常</el-radio>
            <el-radio :value="'借用中'">借用中</el-radio>
            <el-radio :value="'维修中'">维修中</el-radio>
            <el-radio :value="'报废'">报废</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>

    <!-- 库存管理弹窗 -->
    <el-dialog
      v-model="stockDialogVisible"
      title="库存管理"
      width="400px"
    >
      <el-form :model="stockForm" ref="stockFormRef" label-width="100px">
        <el-form-item label="设备名称">
          <el-input v-model="stockForm.deviceName" disabled />
        </el-form-item>
        <el-form-item label="当前库存">
          <el-input v-model.number="stockForm.currentStock" disabled />
        </el-form-item>
        <el-form-item label="操作类型" prop="operationType">
          <el-radio-group v-model="stockForm.operationType">
            <el-radio value="in">入库</el-radio>
            <el-radio value="out">出库</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input-number v-model="stockForm.quantity" :min="1" :max="999999" style="width: 100%" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="stockForm.remark" type="textarea" placeholder="请输入备注信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="stockDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitStockForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as XLSX from 'xlsx'
import deviceApi from '@/api/modules/device'

const route = useRoute()

// 数据和 API
const loading = ref(false)
const deviceList = ref([])
const total = ref(0)
const labs = ref([])
const labManagers = ref([])
const dialogVisible = ref(false)
const dialogType = ref('add')
const deviceFormRef = ref(null)

// 库存管理相关
const stockDialogVisible = ref(false)
const stockFormRef = ref(null)
const stockForm = reactive({
  deviceId: null,
  deviceName: '',
  currentStock: 0,
  operationType: 'in',
  quantity: 1,
  remark: ''
})

const queryParams = reactive({
  page: 1,
  size: 10,
  deviceName: '',
  deviceTypeCategory: null,
  status: null
})

const deviceForm = reactive({
  deviceId: null,
  deviceCode: '',
  deviceName: '',
  imageUrl: '',
  deviceTypeCategory: '',
  model: '',
  labId: null,
  managerId: null,
  remark: '',
  purchaseDate: null,
  enableDate: null,
  stock: 0,
  status: '正常'
})

const deviceRules = {
  deviceCode: [
    { required: true, message: '请输入设备编号', trigger: 'blur' },
    {
      validator: async (rule, value, callback) => {
        if (value) {
          try {
            const res = await deviceApi.checkDeviceCode({ deviceCode: value, deviceId: deviceForm.deviceId })
            if (res.code === 200 && res.data) {
              callback(new Error('设备编号已存在'))
            } else {
              callback()
            }
          } catch (error) {
            console.error('检查设备编号失败:', error)
            callback()
          }
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  deviceName: [{ required: true, message: '请输入设备名称', trigger: 'blur' }],
  deviceTypeCategory: [{ required: true, message: '请选择设备分类', trigger: 'change' }],
  labId: [{ required: true, message: '请选择实验室', trigger: 'change' }],
  managerId: [{ required: true, message: '请选择管理者', trigger: 'change' }]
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
      deviceTypeCategory: queryParams.deviceTypeCategory || null,
      status: queryParams.status || null
    })
    if (res.code === 200) {
      deviceList.value = res.data.content
      total.value = res.data.totalElements
      console.log('设备列表数据:', deviceList.value)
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
    const labsRes = await deviceApi.getLabs()
    if (labsRes.code === 200) labs.value = labsRes.data
  } catch (error) {
    console.error('获取选项数据失败:', error)
  }
}

const handleLabChange = async (labId) => {
  if (!labId) {
    labManagers.value = []
    deviceForm.managerId = null
    return
  }
  
  try {
    // 从实验室数据中找到选中的实验室
    const selectedLab = labs.value.find(lab => lab.labId === labId)
    if (selectedLab && selectedLab.managers) {
      labManagers.value = selectedLab.managers
    } else {
      labManagers.value = []
    }
    // 重置管理者选择
    deviceForm.managerId = null
  } catch (error) {
    console.error('获取实验室管理员失败:', error)
    labManagers.value = []
  }
}

const handleQuery = () => {
  queryParams.page = 1
  getList()
}

const resetQuery = () => {
  Object.assign(queryParams, { page: 1, size: 10, deviceName: '', deviceTypeCategory: null, status: null })
  getList()
}

const handleAdd = () => {
  dialogType.value = 'add'
  Object.assign(deviceForm, { deviceId: null, deviceCode: '', deviceName: '', image: '', deviceTypeCategory: '', model: '', labId: null, managerId: null, remark: '', purchaseDate: null, enableDate: null, stock: 0, status: '正常' })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogType.value = 'edit'
  Object.assign(deviceForm, row)
  deviceForm.labId = row.lab?.labId
  
  // 处理实验室管理员
  if (deviceForm.labId) {
    const selectedLab = labs.value.find(lab => lab.labId === deviceForm.labId)
    if (selectedLab && selectedLab.managers) {
      labManagers.value = selectedLab.managers
      // 根据managerName找到对应的管理员ID
      if (row.managerName) {
        const manager = selectedLab.managers.find(m => m.realName === row.managerName)
        if (manager) {
          deviceForm.managerId = manager.userId
        }
      }
    } else {
      labManagers.value = []
      deviceForm.managerId = null
    }
  } else {
    labManagers.value = []
    deviceForm.managerId = null
  }
  
  dialogVisible.value = true
}

const handleDelete = (row) => {
  console.log('删除按钮点击，设备ID:', row.deviceId)
  ElMessageBox.confirm('确定要删除该设备吗？', '提示', { 
    type: 'warning',
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).then(() => {
    console.log('用户确认删除')
    deviceApi.delete(row.deviceId)
      .then(res => {
        console.log('删除响应:', res)
        if (res.code === 200) {
          ElMessage.success('删除成功')
          getList()
        } else {
          ElMessage.error(res.msg || '删除失败')
        }
      })
      .catch(error => {
        console.error('删除失败:', error)
        ElMessage.error('删除失败')
      })
  }).catch(() => {
    console.log('用户取消删除')
  })
}

const handleUploadSuccess = (res) => {
  deviceForm.imageUrl = res.data.url
}

const submitForm = async () => {
  if (!deviceFormRef.value) return
  await deviceFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const { labId, managerId, ...formData } = deviceForm
        const data = {
          ...formData,
          lab: { labId: labId },
          manager: { userId: managerId }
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
    '类型': getCategoryLabel(item.deviceTypeCategory),
    '型号': item.model,
    '实验室': item.lab.labName,
    '管理员': item.managerName || '未分配',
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
  return map[status] || 'default'
}

const getCategoryType = (category) => {
  const map = {
    'fixed': 'info',
    'state': 'danger',
    'instrument': 'warning',
    'consumables': 'success'
  }
  return map[category] || 'default'
}

const getCategoryLabel = (category) => {
  const map = {
    'fixed': '固定设备',
    'state': '国资设备',
    'instrument': '仪器仪表',
    'consumables': '易耗品'
  }
  return map[category] || '未知'
}



const handleStock = (row) => {
  stockForm.deviceId = row.deviceId
  stockForm.deviceName = row.deviceName
  stockForm.currentStock = row.stock || 0
  stockForm.operationType = 'in'
  stockForm.quantity = 1
  stockForm.remark = ''
  stockDialogVisible.value = true
}

const submitStockForm = async () => {
  try {
    const { deviceId, operationType, quantity, remark } = stockForm
    
    // 计算新库存
    let newStock = stockForm.currentStock
    if (operationType === 'in') {
      newStock += quantity
    } else {
      newStock -= quantity
      if (newStock < 0) {
        ElMessage.error('库存不足，无法出库')
        return
      }
    }
    
    // 调用API更新库存
    const res = await deviceApi.updateStock(deviceId, newStock)
    
    if (res.code === 200) {
      ElMessage.success(operationType === 'in' ? '入库成功' : '出库成功')
      stockDialogVisible.value = false
      getList()
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  } catch (error) {
    console.error('库存操作失败:', error)
    ElMessage.error('操作失败')
  }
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
  // 检查URL参数中是否有status参数
  if (route.query.status) {
    queryParams.status = route.query.status
  }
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
