<template>
  <div class="dashboard-container">
    <!-- 数据概览 -->
    <el-row :gutter="20">
      <el-col :span="6" v-for="item in statsCards" :key="item.title">
        <el-card shadow="hover" class="stats-card" @click="handleCardClick(item.title)" style="cursor: pointer;">
          <div class="stats-icon" :style="{ backgroundColor: item.color }">
            <el-icon><component :is="item.icon" /></el-icon>
          </div>
          <div class="stats-info">
            <div class="stats-title">{{ item.title }}</div>
            <div class="stats-value">{{ item.value }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表展示 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="chart-header">设备状态分布</div>
          </template>
          <div ref="pieChartRef" style="height: 350px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="chart-header">最近 7 天借用统计</div>
          </template>
          <div ref="lineChartRef" style="height: 350px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 待处理任务 -->
    <el-row :gutter="20" class="task-row">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>待审核申请</span>
              <el-button link type="primary" @click="$router.push('/apply-review')">查看更多</el-button>
            </div>
          </template>
          <el-table :data="pendingApplies" border style="width: 100%">
            <el-table-column prop="applyId" label="申请ID" width="100" />
            <el-table-column prop="user.realName" label="申请人" />
            <el-table-column prop="device.deviceName" label="设备名称" />
            <el-table-column prop="borrowTime" label="借用时间" />
            <el-table-column prop="returnTime" label="预计归还时间" />
            <el-table-column label="操作" width="150">
              <template #default="{ row }">
                <el-button size="small" type="success" @click="handleApply(row, 'APPROVE')">通过</el-button>
                <el-button size="small" type="danger" @click="handleApply(row, 'REJECT')">驳回</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { 
  Monitor, Stamp, Tools, TrendCharts 
} from '@element-plus/icons-vue'
import statisticsApi from '@/api/modules/statistics'
import applyApi from '@/api/modules/apply'
import { ElMessage } from 'element-plus'

const router = useRouter()

const handleCardClick = (title) => {
  switch (title) {
    case '总设备数':
      router.push('/devices')
      break
    case '待审核申请':
      router.push('/apply-review')
      break
    case '维修中设备':
      router.push({ path: '/repair', query: { status: 1 } })
      break
    case '本月借出次数':
      router.push('/statistics')
      break
    default:
      break
  }
}

const pieChartRef = ref(null)
const lineChartRef = ref(null)
let pieChart = null
let lineChart = null

const statsCards = ref([
  { title: '总设备数', value: '0', icon: 'Monitor', color: '#409EFF' },
  { title: '待审核申请', value: '0', icon: 'Stamp', color: '#E6A23C' },
  { title: '维修中设备', value: '0', icon: 'Tools', color: '#F56C6C' },
  { title: '本月借出次数', value: '0', icon: 'TrendCharts', color: '#67C23A' }
])

const pendingApplies = ref([])

const getStats = async () => {
  try {
    const res = await statisticsApi.getDashboard()
    if (res.code === 200) {
      const data = res.data
      statsCards.value[0].value = data.totalDevices
      statsCards.value[1].value = data.pendingApplies
      statsCards.value[2].value = data.repairingDevices
      statsCards.value[3].value = data.monthlyBorrows
      
      // 更新图表数据
      updateCharts(data)
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

const getPendingApplies = async () => {
  try {
    const res = await applyApi.getList({ page: 0, size: 5 })
    if (res.code === 200) {
      // 过滤出所有待审核状态的申请（包括待审核、待负责人审核、待管理员审核）
      const allApplies = res.data.content
      pendingApplies.value = allApplies.filter(apply => 
        ['待审核', '待负责人审核', '待管理员审核'].includes(apply.status)
      )
    }
  } catch (error) {
    console.error('获取待审核申请失败:', error)
  }
}

const handleApply = async (row, action) => {
  try {
    let res
    if (action === 'APPROVE') {
      res = await applyApi.approve(row.applyId, '通过')
    } else {
      res = await applyApi.reject(row.applyId, '驳回')
    }
    if (res.code === 200) {
      ElMessage.success('操作成功')
      getPendingApplies()
      getStats()
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const updateCharts = (data) => {
  if (pieChart && data.deviceStatusDist) {
    pieChart.setOption({
      series: [{ data: data.deviceStatusDist }]
    })
  }
  if (lineChart && data.weeklyBorrows) {
    lineChart.setOption({
      xAxis: { data: data.weeklyBorrows.dates },
      series: [{ data: data.weeklyBorrows.counts }]
    })
  }
}

const initCharts = () => {
  // 饼图
  pieChart = echarts.init(pieChartRef.value)
  pieChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: '0%', left: 'center' },
    series: [
      {
        name: '设备状态',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
        label: { show: false, position: 'center' },
        emphasis: { label: { show: true, fontSize: '20', fontWeight: 'bold' } },
        labelLine: { show: false },
        data: []
      }
    ]
  })
  
  // 添加饼图点击事件
  pieChart.on('click', function(params) {
    // 跳转到设备管理页面，并传递状态参数
    router.push({
      path: '/devices',
      query: { status: params.name }
    })
  })

  // 折线图
  lineChart = echarts.init(lineChartRef.value)
  lineChart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: [] },
    yAxis: { type: 'value' },
    series: [
      {
        data: [],
        type: 'line',
        smooth: true,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.5)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0)' }
          ])
        }
      }
    ]
  })
}

const handleResize = () => {
  pieChart?.resize()
  lineChart?.resize()
}

onMounted(async () => {
  await nextTick()
  initCharts()
  getStats()
  getPendingApplies()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  pieChart?.dispose()
  lineChart?.dispose()
})
</script>

<style scoped>
.dashboard-container {
  padding: 10px;
}
.stats-card {
  display: flex;
  align-items: center;
  padding: 10px;
}
.stats-icon {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 30px;
  color: #fff;
  margin-right: 20px;
}
.stats-info {
  flex: 1;
}
.stats-title {
  color: var(--text-color);
  opacity: 0.7;
  font-size: 14px;
}
.stats-value {
  font-size: 24px;
  font-weight: bold;
  color: var(--text-color);
  margin-top: 5px;
}
.chart-row {
  margin-top: 20px;
}
.chart-header {
  font-weight: bold;
}
.task-row {
  margin-top: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: bold;
}
</style>
