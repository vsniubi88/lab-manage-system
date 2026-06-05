<template>
  <div class="repair-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>设备报修管理</span>
        </div>
      </template>

      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-form :inline="true" :model="queryParams">
          <el-form-item label="设备名称">
            <el-input v-model="queryParams.deviceName" placeholder="请输入设备名称" clearable />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 150px">
              <el-option label="待处理" :value="0" />
              <el-option label="维修中" :value="1" />
              <el-option label="已修复" :value="2" />
              <el-option label="报废" :value="3" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleQuery">查询</el-button>
            <el-button @click="resetQuery">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 表格 -->
      <el-table :data="repairList" v-loading="loading" border style="width: 100%">
        <el-table-column prop="repairId" label="ID" width="80" />
        <el-table-column prop="device.deviceName" label="设备名称" />
        <el-table-column prop="description" label="报修描述" show-overflow-tooltip />
        <el-table-column prop="reporter.realName" label="报修人" />
        <el-table-column prop="reportTime" label="报修时间" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="handleRepair(row)" v-if="row.status === '待处理'">受理</el-button>
            <el-button size="small" type="success" @click="handleFinish(row)" v-if="row.status === '维修中'">完成</el-button>
            <el-button size="small" type="danger" @click="handleScrap(row)" v-if="row.status === '维修中'">报废</el-button>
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

    <!-- 受理弹窗 -->
    <el-dialog v-model="repairVisible" title="受理报修" width="400px">
      <el-form :model="repairForm" label-width="80px">
        <el-form-item label="受理备注">
          <el-input v-model="repairForm.remark" type="textarea" placeholder="请输入受理备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="repairVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRepair">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import repairApi from '@/api/modules/repair'

const loading = ref(false)
const repairList = ref([])
const total = ref(0)
const repairVisible = ref(false)
const currentRepair = ref(null)
const route = useRoute()

const queryParams = reactive({
  page: 1,
  size: 10,
  deviceName: '',
  status: ''
})

onMounted(() => {
  // 从路由参数中获取状态过滤
  if (route.query.status) {
    queryParams.status = route.query.status
  }
  getList()
})

const getList = async () => {
  loading.value = true
  try {
    const res = await repairApi.getList({
      page: queryParams.page - 1,
      size: queryParams.size
    })
    if (res.code === 200) {
      let list = res.data.content
      // 前端过滤
      if (queryParams.deviceName) {
        list = list.filter(item => item.device && item.device.deviceName && item.device.deviceName.includes(queryParams.deviceName))
      }
      if (queryParams.status !== null) {
        const statusLabel = getStatusLabel(queryParams.status)
        list = list.filter(item => item.status === statusLabel)
      }
      repairList.value = list
      total.value = res.data.totalElements
    }
  } catch (error) {
    ElMessage.error('获取报修列表失败')
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.page = 1
  getList()
}

const resetQuery = () => {
  Object.assign(queryParams, { page: 1, size: 10, deviceName: '', status: null })
  getList()
}

const handleRepair = (row) => {
  ElMessageBox.confirm('确定要受理该报修吗？', '提示', { type: 'info' }).then(async () => {
    try {
      const res = await repairApi.handle(row.repairId)
      if (res.code === 200) {
        ElMessage.success('报修已受理')
        getList()
      }
    } catch (error) {
      ElMessage.error('操作失败')
    }
  })
}

const handleFinish = (row) => {
  ElMessageBox.confirm('确定已完成维修吗？', '提示', { type: 'success' }).then(async () => {
    try {
      const res = await repairApi.complete(row.repairId)
      if (res.code === 200) {
        ElMessage.success('维修完成')
        getList()
      }
    } catch (error) {
      ElMessage.error('操作失败')
    }
  })
}

const handleScrap = (row) => {
  ElMessageBox.confirm('确定将该设备设为报废吗？', '提示', { type: 'danger' }).then(async () => {
    try {
      const res = await repairApi.scrap(row.repairId)
      if (res.code === 200) {
        ElMessage.success('设备已报废')
        getList()
      }
    } catch (error) {
      ElMessage.error('操作失败')
    }
  })
}

const getStatusLabel = (status) => {
  // 如果已经是中文状态，直接返回
  if (['待处理', '维修中', '已修复', '报废', '无法修复'].includes(status)) {
    return status
  }
  // 数字转中文
  const map = ['待处理', '维修中', '已修复', '报废']
  return map[status] || status
}

const getStatusType = (status) => {
  const map = {
    '待处理': 'warning',
    '维修中': 'primary',
    '已修复': 'success',
    '报废': 'danger',
    '无法修复': 'danger',
    0: 'warning',
    1: 'primary',
    2: 'success',
    3: 'danger'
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
})
</script>

<style scoped>
.search-bar {
  margin-bottom: 20px;
}
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
