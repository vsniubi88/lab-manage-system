<template>
  <div class="apply-review">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>借还申请审核</span>
        </div>
      </template>

      <!-- 标签页 -->
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="待审核" name="PENDING" />
        <el-tab-pane label="已通过" name="APPROVED" />
        <el-tab-pane label="已驳回" name="REJECTED" />
        <el-tab-pane label="已领用" name="PICKED_UP" />
        <el-tab-pane label="已归还" name="RETURNED" />
      </el-tabs>

      <!-- 表格 -->
      <el-table :data="applyList" v-loading="loading" border style="width: 100%; margin-top: 10px;">
        <el-table-column prop="applyId" label="申请ID" width="100" />
        <el-table-column prop="userName" label="申请人" />
        <el-table-column prop="deviceName" label="设备名称" />
        <el-table-column prop="borrowTime" label="借用时间">
          <template #default="{ row }">
            {{ formatDateTime(row.borrowTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="returnTime" label="预计归还时间">
          <template #default="{ row }">
            {{ formatDateTime(row.returnTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="purpose" label="申请理由" show-overflow-tooltip />
        <el-table-column prop="remark" label="审核备注" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.remark || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="{ row }">
            <template v-if="(row.status === '待审核' || row.status === '待二级审核' || row.status === '待管理员审核' || row.status === '待负责人审核') && row.approveLevel === 'TWO'">
              <!-- 国资设备：显示审核进度和按钮 -->
              <el-tag v-if="row.firstApproveUserName" size="small" type="success" class="mr-2">负责人已审</el-tag>
              <el-tag v-if="row.secondApproveUserName" size="small" type="success" class="mr-2">管理员已审</el-tag>
              <el-button 
                v-if="!row.firstApproveUserName || !row.secondApproveUserName" 
                size="small" 
                type="success" 
                @click="handleReview(row, 'APPROVE')">
                审核
              </el-button>
              <el-button size="small" type="danger" @click="handleReview(row, 'REJECT')">驳回</el-button>
              <el-button size="small" type="info" @click="showReviewHistory(row)">审核历史</el-button>
            </template>
            <template v-else-if="row.status === '待审核' || row.status === '待二级审核' || row.status === '待管理员审核' || row.status === '待负责人审核'">
              <el-button size="small" type="success" @click="handleReview(row, 'APPROVE')">审核</el-button>
              <el-button size="small" type="danger" @click="handleReview(row, 'REJECT')">驳回</el-button>
              <el-button size="small" type="info" @click="showReviewHistory(row)">审核历史</el-button>
            </template>
            <template v-if="row.status === '已通过'">
              <el-button size="small" type="primary" @click="handleStatusUpdate(row, 'PICKED_UP')">确认领用</el-button>
              <el-button size="small" type="info" @click="showReviewHistory(row)">审核历史</el-button>
            </template>
            <template v-if="row.status === '已领用'">
              <el-button size="small" type="warning" @click="handleStatusUpdate(row, 'RETURNED')">确认归还</el-button>
              <el-button size="small" type="info" @click="showReviewHistory(row)">审核历史</el-button>
            </template>
            <template v-if="row.status === '已驳回'">
              <el-button size="small" type="info" @click="showReviewHistory(row)">审核历史</el-button>
            </template>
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

    <!-- 审核对话框 -->
    <el-dialog v-model="reviewVisible" :title="getReviewDialogTitle()" width="400px">
      <el-form :model="reviewForm" label-width="80px">
        <el-form-item label="审核结果">
          <el-radio-group v-model="reviewForm.action">
            <el-radio value="APPROVE">通过</el-radio>
            <el-radio value="REJECT">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="reviewForm.comment" type="textarea" placeholder="请输入审核备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReview">确定</el-button>
      </template>
    </el-dialog>

    <!-- 审核历史对话框 -->
    <el-dialog v-model="historyVisible" title="审核历史" width="600px">
      <el-timeline>
        <el-timeline-item
          v-for="(item, index) in reviewHistory"
          :key="index"
          :timestamp="item.time"
          placement="top"
        >
          <el-tag type="primary">{{ item.stage }}</el-tag>
          <p>{{ item.remark }}</p>
        </el-timeline-item>
      </el-timeline>
      <el-empty v-if="reviewHistory.length === 0" description="暂无审核历史" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import applyApi from '@/api/modules/apply'

const loading = ref(false)
const activeTab = ref('PENDING')
const applyList = ref([])
const total = ref(0)
const reviewVisible = ref(false)
const historyVisible = ref(false)
const currentApply = ref(null)
const reviewHistory = ref([])

const queryParams = reactive({
  page: 1,
  size: 10
})

const reviewForm = reactive({
  action: 'APPROVE',
  comment: ''
})

// 状态映射：前端标签 -> 后端数据库状态
const statusMap = {
  'PENDING': '待审核',
  'APPROVED': '已通过',
  'REJECTED': '已驳回',
  'PICKED_UP': '已领用',
  'RETURNED': '已归还'
}

// 状态反向映射：后端数据库状态 -> 前端标签
const reverseStatusMap = {
  '待审核': 'PENDING',
  '待二级审核': 'PENDING', // 待二级审核也归为待审核标签
  '待管理员审核': 'PENDING', // 待管理员审核也归为待审核标签
  '待负责人审核': 'PENDING', // 待负责人审核也归为待审核标签
  '已通过': 'APPROVED',
  '已驳回': 'REJECTED',
  '已领用': 'PICKED_UP',
  '已归还': 'RETURNED'
}

const getList = async () => {
  loading.value = true
  try {
    const res = await applyApi.getList({
      page: queryParams.page - 1,
      size: queryParams.size,
      status: statusMap[activeTab.value]
    })
    
    // 如果后端支持按状态过滤，则直接使用返回的数据
    // 如果后端不支持按状态过滤（目前的 AdminApplyController.findAll 似乎不支持），则前端过滤
    // 但为了解决用户提到的"点击通过后还在待审核中"的问题，必须确保 getList 获取的是最新状态
    
    // 检查后端返回的数据结构，通常是 Result<Page<Apply>>
    if (res.code === 200) {
      const pageData = res.data
      // 检查 res.data 是否存在且包含 content
      if (pageData && pageData.content) {
        // 过滤当前标签页的数据（如果后端没过滤的话）
        const filteredContent = pageData.content.filter(item => {
          const itemStatus = reverseStatusMap[item.status] || item.status
          return itemStatus === activeTab.value
        })
        
        applyList.value = filteredContent
        total.value = pageData.totalElements || filteredContent.length
      } else {
        applyList.value = []
        total.value = 0
      }
    } else {
      ElMessage.error(res.msg || '获取列表失败')
    }
  } catch (error) {
    console.error('获取申请列表失败:', error)
    ElMessage.error('获取申请列表失败')
  } finally {
    loading.value = false
  }
}

const handleTabChange = () => {
  queryParams.page = 1
  getList()
}

const handleReview = (row, action) => {
  currentApply.value = row
  reviewForm.action = action
  reviewForm.comment = ''
  reviewVisible.value = true
}

const submitReview = async () => {
  try {
    console.log('提交审核, action:', reviewForm.action)
    console.log('当前申请:', currentApply.value)
    
    let res
    if (reviewForm.action === 'APPROVE') {
      res = await applyApi.approve(currentApply.value.applyId, reviewForm.comment)
    } else {
      res = await applyApi.reject(currentApply.value.applyId, reviewForm.comment)
    }
    
    console.log('审核响应:', res)

    ElMessage.success('操作成功')
    reviewVisible.value = false
    // 操作成功后立即重新获取列表，这样"待审核"的数据就会因为状态改变而被过滤掉
    await getList()
  } catch (error) {
    console.error('审核失败:', error)
    ElMessage.error('审核失败: ' + (error.message || '未知错误'))
  }
}

const handleStatusUpdate = async (row, status) => {
  const labels = { 'PICKED_UP': '领用', 'RETURNED': '归还' }
  try {
    await ElMessageBox.confirm(`确定要确认${labels[status]}吗？`, '提示', { type: 'info' })
    if (status === 'PICKED_UP') {
      await applyApi.pickup(row.applyId)
    } else if (status === 'RETURNED') {
      await applyApi.returnDevice(row.applyId)
    }
    
    ElMessage.success('状态已更新')
    getList()
  } catch (error) {
    // 用户取消或其他错误
    if (error !== 'cancel') {
      console.error('状态更新失败:', error)
      ElMessage.error('状态更新失败')
    }
  }
}

const showReviewHistory = (row) => {
  currentApply.value = row
  reviewHistory.value = []
  
  // 构建审核历史记录
  if (row.firstApproveTime) {
    reviewHistory.value.push({
      stage: '一级审核',
      time: formatDateTime(row.firstApproveTime),
      remark: row.firstApproveRemark || '-'
    })
  }
  
  if (row.secondApproveTime) {
    reviewHistory.value.push({
      stage: '二级审核',
      time: formatDateTime(row.secondApproveTime),
      remark: row.secondApproveRemark || '-'
    })
  }
  
  historyVisible.value = true
}

const getReviewDialogTitle = () => {
  if (!currentApply.value) {
    return '申请审核'
  }
  // 国资设备：显示当前审核进度
  if (currentApply.value.approveLevel === 'TWO') {
    const firstApproved = currentApply.value.firstApproveUserName != null
    const secondApproved = currentApply.value.secondApproveUserName != null
    if (firstApproved && secondApproved) {
      return '审核完成'
    } else if (firstApproved) {
      return '等待设备管理员审核'
    } else if (secondApproved) {
      return '等待负责人审核'
    } else {
      return '审核申请'
    }
  }
  return '审核申请'
}

const getStatusLabel = (status) => {
  // 如果 status 是中文，直接返回
  if (['待审核', '待二级审核', '已通过', '已驳回', '已领用', '已归还'].includes(status)) {
    return status
  }
  const map = {
    'PENDING': '待审核',
    'APPROVED': '已通过',
    'REJECTED': '已驳回',
    'PICKED_UP': '已领用',
    'RETURNED': '已归还'
  }
  return map[status] || status
}

const getStatusType = (status) => {
  // 转换状态为英文 Key
  const key = reverseStatusMap[status] || status
  const map = {
    'PENDING': 'warning',
    'APPROVED': 'success',
    'REJECTED': 'danger',
    'PICKED_UP': 'primary',
    'RETURNED': 'info'
  }
  return map[key] || ''
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  // 处理 ISO 8601 格式的日期时间
  const date = new Date(dateTime)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}`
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
.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
