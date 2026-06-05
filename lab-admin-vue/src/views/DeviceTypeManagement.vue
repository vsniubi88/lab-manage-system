<template>
  <div class="device-type-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>设备类型管理</span>
          <el-button type="primary" @click="handleAdd">新增类型</el-button>
        </div>
      </template>

      <!-- 表格 -->
      <el-table :data="typeList" v-loading="loading" border style="width: 100%">
        <el-table-column prop="typeId" label="ID" width="80" />
        <el-table-column label="类型名称" width="120">
          <template #default="{ row }">
            {{ getTypeName(row.typeName) }}
          </template>
        </el-table-column>
        <el-table-column label="类型描述">
          <template #default="{ row }">
            {{ row.description || getTypeDescription(row.typeName) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '新增类型' : '编辑类型'"
      width="400px"
    >
      <el-form :model="typeForm" :rules="typeRules" ref="typeFormRef" label-width="100px">
        <el-form-item label="类型名称" prop="typeName">
          <el-input v-model="typeForm.typeName" />
        </el-form-item>
        <el-form-item label="类型描述" prop="description">
          <el-input v-model="typeForm.description" type="textarea" />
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
import deviceTypeApi from '@/api/modules/device-type'

const loading = ref(false)
const typeList = ref([])
const dialogVisible = ref(false)
const dialogType = ref('add')
const typeFormRef = ref(null)

const typeForm = reactive({
  typeId: null,
  typeName: '',
  description: ''
})

const typeRules = {
  typeName: [{ required: true, message: '请输入类型名称', trigger: 'blur' }]
}

const getList = async () => {
  loading.value = true
  try {
    const res = await deviceTypeApi.getList()
    if (res.code === 200) {
      typeList.value = res.data
    }
  } catch (error) {
    ElMessage.error('获取设备类型失败')
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  dialogType.value = 'add'
  Object.assign(typeForm, { typeId: null, typeName: '', description: '' })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogType.value = 'edit'
  Object.assign(typeForm, row)
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该类型吗？', '提示', { type: 'warning' }).then(async () => {
    try {
      const res = await deviceTypeApi.delete(row.typeId)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        getList()
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

const submitForm = async () => {
  await typeFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        let res
        if (dialogType.value === 'add') {
          res = await deviceTypeApi.add(typeForm)
        } else {
          res = await deviceTypeApi.update(typeForm.typeId, typeForm)
        }
        
        if (res.code === 200) {
          ElMessage.success(dialogType.value === 'add' ? '新增成功' : '修改成功')
          dialogVisible.value = false
          getList()
        } else {
          ElMessage.error(res.msg || '保存失败')
        }
      } catch (error) {
        ElMessage.error('保存失败')
      }
    }
  })
}

const getTypeName = (typeName) => {
  const typeMap = {
    'fixed': '固定设备',
    'state': '国资设备',
    'instrument': '仪器仪表',
    'consumables': '易耗品'
  }
  return typeMap[typeName] || typeName
}

const getTypeDescription = (typeName) => {
  const descriptionMap = {
    'fixed': '仅可查看，不可外借',
    'state': '需管理员+负责人两级审核，必须归还',
    'instrument': '一级审核，借用后需归还',
    'consumables': '无需审核，领用出库，扣减库存，无需归还'
  }
  return descriptionMap[typeName] || ''
}

onMounted(() => {
  getList()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
