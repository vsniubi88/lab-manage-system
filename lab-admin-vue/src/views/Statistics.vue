<template>
  <div class="statistics-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>数据统计与报表导出</span>
          <div class="export-btns">
            <el-button type="primary"
                       @click="handleExport">导出报表 (Excel)</el-button>
            <el-button type="warning"
                       @click="handleExportPdf">导出报表 (PDF)</el-button>
          </div>
        </div>
      </template>

      <!-- 搜索栏 -->
      <div id="stats-report-content">
        <div class="search-bar">
          <el-form :inline="true"
                   :model="queryParams">
            <el-form-item label="统计周期">
              <el-date-picker v-model="queryParams.dateRange"
                              type="daterange"
                              range-separator="至"
                              start-placeholder="开始日期"
                              end-placeholder="结束日期"
                              value-format="YYYY-MM-DD" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary"
                         @click="handleQuery">刷新数据</el-button>
            </el-form-item>
          </el-form>
        </div>

        <el-row :gutter="20">
          <!-- 设备类型占比 -->
          <el-col :span="12">
            <el-card shadow="hover">
              <template #header>设备类型占比</template>
              <div ref="typePieChartRef"
                   style="height: 400px;"></div>
            </el-card>
          </el-col>
          <!-- 借用趋势图 -->
          <el-col :span="12">
            <el-card shadow="hover">
              <template #header>设备借用趋势</template>
              <div ref="borrowTrendChartRef"
                   style="height: 400px;"></div>
            </el-card>
          </el-col>
        </el-row>

        <el-row :gutter="20"
                style="margin-top: 20px;">
          <!-- 维修率统计 -->
          <el-col :span="24">
            <el-card shadow="hover">
              <template #header>实验室设备完好率统计</template>
              <div ref="labRepairBarChartRef"
                   style="height: 400px;"></div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import * as XLSX from 'xlsx'
import { exportToPdf } from '../utils/export'
import { ElMessage } from 'element-plus'
import statisticsApi from '@/api/modules/statistics'

const typePieChartRef = ref(null)
const borrowTrendChartRef = ref(null)
const labRepairBarChartRef = ref(null)

let typePieChart = null
let borrowTrendChart = null
let labRepairBarChart = null

const queryParams = reactive({
  dateRange: []
})

const getStats = async () => {
  try {
    const [typeRes, borrowRes, labRes] = await Promise.all([
      statisticsApi.getDeviceStats(),
      statisticsApi.getBorrowStats(),
      statisticsApi.getLabUsageStats()
    ])
    
    if (typeRes.code === 200 && typePieChart) {
      typePieChart.setOption({
        series: [{ data: typeRes.data.typeDist }]
      })
    }
    
    if (borrowRes.code === 200 && borrowTrendChart) {
      borrowTrendChart.setOption({
        xAxis: { data: borrowRes.data.trend.dates },
        series: [{ data: borrowRes.data.trend.counts }]
      })
    }
    
    if (labRes.code === 200 && labRepairBarChart) {
      labRepairBarChart.setOption({
        xAxis: { data: labRes.data.names },
        series: [{ data: labRes.data.repairRates }]
      })
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

const initCharts = () => {
  // 设备类型占比
  typePieChart = echarts.init(typePieChartRef.value)
  typePieChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { top: '5%', left: 'center' },
    series: [
      {
        name: '设备类型',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
        data: []
      }
    ]
  })

  // 借用趋势图
  borrowTrendChart = echarts.init(borrowTrendChartRef.value)
  borrowTrendChart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: [] },
    yAxis: { type: 'value' },
    series: [
      {
        name: '借用次数',
        data: [],
        type: 'line',
        smooth: true,
        itemStyle: { color: '#409EFF' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.5)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0)' }
          ])
        }
      }
    ]
  })

  // 实验室设备完好率统计
  labRepairBarChart = echarts.init(labRepairBarChartRef.value)
  labRepairBarChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    xAxis: { type: 'category', data: [] },
    yAxis: { type: 'value', max: 100, axisLabel: { formatter: '{value} %' } },
    series: [
      {
        name: '完好率',
        type: 'bar',
        data: [],
        itemStyle: {
          color: function (params) {
            const colorList = ['#67C23A', '#409EFF', '#E6A23C', '#F56C6C', '#909399']
            return colorList[params.dataIndex % colorList.length]
          }
        },
        label: { show: true, position: 'top', formatter: '{c}%' }
      }
    ]
  })
}

const handleResize = () => {
  typePieChart?.resize()
  borrowTrendChart?.resize()
  labRepairBarChart?.resize()
}

const handleQuery = () => {
  getStats()
  ElMessage.success('数据已刷新')
}

const handleExport = () => {
  // 实际项目中应从表格或 API 获取数据
  const data = [
    { '实验室': '101 实验室', '总设备数': 50, '完好率': '95%', '借用次数': 120 },
    { '实验室': '102 实验室', '总设备数': 40, '完好率': '92%', '借用次数': 80 },
    { '实验室': '201 实验室', '总设备数': 60, '完好率': '88%', '借用次数': 150 }
  ]
  const ws = XLSX.utils.json_to_sheet(data)
  const wb = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(wb, ws, '实验室报表')
  XLSX.writeFile(wb, '数据报表.xlsx')
}

const handleExportPdf = async () => {
  try {
    const element = document.getElementById('stats-report-content')
    await exportToPdf(element, '实验室数据统计报表.pdf')
    ElMessage.success('PDF 报表导出成功')
  } catch (error) {
    ElMessage.error('PDF 导出失败')
  }
}

onMounted(async () => {
  await nextTick()
  initCharts()
  getStats()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  typePieChart?.dispose()
  borrowTrendChart?.dispose()
  labRepairBarChart?.dispose()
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
</style>
