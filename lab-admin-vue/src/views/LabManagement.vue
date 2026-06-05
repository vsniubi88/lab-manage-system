<template>
  <div class="lab-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>实验室管理</span>
          <el-button type="primary" @click="handleAdd">新增实验室</el-button>
        </div>
      </template>

      <!-- 表格 -->
      <el-table :data="labList" v-loading="loading" border style="width: 100%">
        <el-table-column prop="labId" label="ID" width="80" />
        <el-table-column prop="labName" label="实验室名称" />
        <el-table-column prop="location" label="位置" />
        <el-table-column label="管理员">
          <template #default="{ row }">
            {{ row.managers && row.managers.length > 0 ? row.managers.map(m => m.realName).join(', ') : '未分配' }}
          </template>
        </el-table-column>
        <el-table-column label="负责人">
          <template #default="{ row }">
            {{ row.supervisors && row.supervisors.length > 0 ? row.supervisors.map(s => s.realName).join(', ') : '未分配' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '可用' : '不可用' }}
            </el-tag>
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
      :title="dialogType === 'add' ? '新增实验室' : '编辑实验室'"
      width="450px"
    >
      <el-form :model="labForm" :rules="labRules" ref="labFormRef" label-width="100px">
        <el-form-item label="实验室名称" prop="labName">
          <el-input v-model="labForm.labName" />
        </el-form-item>
        <el-form-item label="实验室位置" prop="location">
          <el-input v-model="labForm.location" />
        </el-form-item>
        <el-form-item label="管理员" prop="managers">
          <el-select v-model="labForm.managers" multiple placeholder="请选择管理员" style="width: 100%">
            <el-option
              v-for="item in managers"
              :key="item.userId"
              :label="item.realName"
              :value="item.userId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="负责人" prop="supervisors">
          <el-select v-model="labForm.supervisors" multiple placeholder="请选择负责人" style="width: 100%">
            <el-option
              v-for="item in managers"
              :key="item.userId"
              :label="item.realName"
              :value="item.userId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="labForm.status">
            <el-radio :label="1">可用</el-radio>
            <el-radio :label="0">不可用</el-radio>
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
import labApi from '@/api/modules/lab'
import userApi from '@/api/modules/user'

const loading = ref(false)
const labList = ref([])
const managers = ref([])
const dialogVisible = ref(false)
const dialogType = ref('add')
const labFormRef = ref(null)

const labForm = reactive({
  labId: null,
  labName: '',
  location: '',
  managers: [],
  supervisors: [],
  status: 1
})

const labRules = {
  labName: [{ required: true, message: '请输入实验室名称', trigger: 'blur' }],
  location: [{ required: true, message: '请输入位置', trigger: 'blur' }],
  managers: [{ required: true, message: '请选择管理员', trigger: 'change' }],
  supervisors: [{ required: true, message: '请选择负责人', trigger: 'change' }]
}

const getList = async () => {
  loading.value = true
  try {
    const res = await labApi.getList()
    if (res.code === 200) {
      labList.value = res.data
    }
  } catch (error) {
    ElMessage.error('获取实验室列表失败')
  } finally {
    loading.value = false
  }
}

const getManagers = async () => {
  try {
    const res = await userApi.getList({ role: '管理员' })
    if (res.code === 200) {
      managers.value = res.data.content
    }
  } catch (error) {
    console.error('获取管理员列表失败:', error)
  }
}

const handleAdd = () => {
  dialogType.value = 'add'
  Object.assign(labForm, { labId: null, labName: '', location: '', managers: [], supervisors: [], status: 1 })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogType.value = 'edit'
  Object.assign(labForm, row)
  labForm.managers = row.managers && row.managers.length > 0 ? row.managers.map(m => m.userId) : []
  labForm.supervisors = row.supervisors && row.supervisors.length > 0 ? row.supervisors.map(s => s.userId) : []
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该实验室吗？', '提示', { type: 'warning' }).then(async () => {
    try {
      const res = await labApi.delete(row.labId)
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
  await labFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const data = {
          ...labForm,
          managers: labForm.managers.map(userId => ({ userId }))
        }
        
        let res
        if (dialogType.value === 'add') {
          res = await labApi.add(data)
        } else {
          res = await labApi.update(labForm.labId, data)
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

onMounted(() => {
  getList()
  getManagers()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
