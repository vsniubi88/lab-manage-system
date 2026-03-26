<template>
  <div class="borrow-container">
    <el-container style="height: 100vh;">
      <el-aside width="200px" style="background-color: #303133;">
        <el-menu
          :default-active="activeMenu"
          class="el-menu-vertical-demo"
          background-color="#303133"
          text-color="#fff"
          active-text-color="#409EFF"
        >
          <el-menu-item index="/">
            <el-icon><House /></el-icon>
            <span>首页</span>
          </el-menu-item>
          <el-menu-item index="/devices">
            <el-icon><Monitor /></el-icon>
            <span>设备管理</span>
          </el-menu-item>
          <el-menu-item index="/borrow">
            <el-icon><Message /></el-icon>
            <span>借用审批</span>
          </el-menu-item>
          <el-menu-item index="/statistics">
            <el-icon><DataAnalysis /></el-icon>
            <span>数据统计</span>
          </el-menu-item>
          <el-menu-item @click="logout">
            <el-icon><SwitchButton /></el-icon>
            <span>退出登录</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-container>
        <el-header style="background-color: #fff; border-bottom: 1px solid #e6e6e6;">
          <h1>借用审批</h1>
        </el-header>
        <el-main>
          <div class="borrow-content">
            <el-row :gutter="20" style="margin-bottom: 20px;">
              <el-col :span="6">
                <el-input v-model="searchQuery" placeholder="搜索申请人" prefix-icon="Search" />
              </el-col>
              <el-col :span="4">
                <el-select v-model="statusFilter" placeholder="状态筛选">
                  <el-option label="全部" value="" />
                  <el-option label="待审批" value="pending" />
                  <el-option label="已批准" value="approved" />
                  <el-option label="已拒绝" value="rejected" />
                </el-select>
              </el-col>
            </el-row>
            
            <el-table :data="borrowData" style="width: 100%">
              <el-table-column prop="id" label="申请ID" width="80" />
              <el-table-column prop="applicant" label="申请人" />
              <el-table-column prop="deviceName" label="设备名称" />
              <el-table-column prop="borrowDate" label="借用日期" />
              <el-table-column prop="returnDate" label="预计归还日期" />
              <el-table-column prop="status" label="状态">
                <template #default="scope">
                  <el-tag :type="getTagType(scope.row.status)">
                    {{ getStatusText(scope.row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="200">
                <template #default="scope">
                  <template v-if="scope.row.status === 'pending'">
                    <el-button size="small" type="success" @click="handleApprove(scope.row.id)">
                      批准
                    </el-button>
                    <el-button size="small" type="danger" @click="handleReject(scope.row.id)">
                      拒绝
                    </el-button>
                  </template>
                  <template v-else>
                    <el-button size="small" type="info" @click="handleView(scope.row)">
                      查看
                    </el-button>
                  </template>
                </template>
              </el-table-column>
            </el-table>
            
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              :total="total"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
              style="margin-top: 20px;"
            />
          </div>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { House, Monitor, Message, DataAnalysis, SwitchButton, Search } from '@element-plus/icons-vue'
import api from '../api'

const router = useRouter()
const route = useRoute()

const activeMenu = computed(() => {
  return route.path
})

const searchQuery = ref('')
const statusFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(50)

const borrowData = ref([
  { id: 1, applicant: '张三', deviceName: '示波器', borrowDate: '2026-03-20', returnDate: '2026-03-25', status: 'pending' },
  { id: 2, applicant: '李四', deviceName: '万用表', borrowDate: '2026-03-19', returnDate: '2026-03-22', status: 'approved' },
  { id: 3, applicant: '王五', deviceName: '电源', borrowDate: '2026-03-18', returnDate: '2026-03-21', status: 'rejected' },
  { id: 4, applicant: '赵六', deviceName: '计算机', borrowDate: '2026-03-17', returnDate: '2026-03-20', status: 'pending' },
  { id: 5, applicant: '钱七', deviceName: '打印机', borrowDate: '2026-03-16', returnDate: '2026-03-19', status: 'pending' }
])

const logout = () => {
  localStorage.removeItem('token')
  router.push('/login')
}

const getTagType = (status) => {
  switch (status) {
    case 'pending': return 'warning'
    case 'approved': return 'success'
    case 'rejected': return 'danger'
    default: return ''
  }
}

const getStatusText = (status) => {
  switch (status) {
    case 'pending': return '待审批'
    case 'approved': return '已批准'
    case 'rejected': return '已拒绝'
    default: return status
  }
}

const handleApprove = (id) => {
  // 批准申请
  console.log('批准申请', id)
}

const handleReject = (id) => {
  // 拒绝申请
  console.log('拒绝申请', id)
}

const handleView = (item) => {
  // 查看详情
  console.log('查看详情', item)
}

const handleSizeChange = (size) => {
  pageSize.value = size
  // 重新加载数据
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  // 重新加载数据
}

onMounted(() => {
  // 加载借用申请数据
  loadBorrows()
})

const loadBorrows = async () => {
  try {
    // 模拟API调用
    // const response = await api.get('/borrow', { params: { page: currentPage.value, size: pageSize.value, keyword: searchQuery.value, status: statusFilter.value } })
    // borrowData.value = response.data
    // total.value = response.total
  } catch (error) {
    console.error('加载借用申请失败:', error)
  }
}
</script>

<style scoped>
.borrow-container {
  height: 100vh;
}

.el-header {
  display: flex;
  align-items: center;
  padding: 0 20px;
}

.borrow-content {
  padding: 20px;
}
</style>