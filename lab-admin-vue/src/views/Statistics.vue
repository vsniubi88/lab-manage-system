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
            <el-button type="danger"
                       @click="handleClearCache">清空缓存</el-button>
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

// 存储从API获取的真实数据
const statsData = reactive({
  deviceStats: null,
  borrowStats: null,
  labStats: null
})

const getStats = async () => {
  try {
    let borrowRes;
    // 根据是否有日期范围选择，调用不同的API
    if (queryParams.dateRange && queryParams.dateRange.length === 2) {
      const [startDate, endDate] = queryParams.dateRange;
      borrowRes = await statisticsApi.getBorrowStatsByDateRange(startDate, endDate);
    } else {
      borrowRes = await statisticsApi.getBorrowStats();
    }
    
    const [typeRes, labRes] = await Promise.all([
      statisticsApi.getDeviceStats(),
      statisticsApi.getLabUsageStats()
    ])
    
    // 存储从API获取的真实数据
    if (typeRes.code === 200) {
      statsData.deviceStats = typeRes.data
    }
    if (borrowRes.code === 200) {
      statsData.borrowStats = borrowRes.data
    }
    if (labRes.code === 200) {
      statsData.labStats = labRes.data
    }
    
    if (typeRes.code === 200 && typePieChart) {
      // 转换设备类型为中文
      const typeDist = typeRes.data.typeDist || []
      const convertedTypeDist = typeDist.map(item => ({
        name: getTypeName(item.name),
        value: item.value
      }))
      typePieChart.setOption({
        series: [{ data: convertedTypeDist }]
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

const getTypeName = (typeName) => {
  const map = {
    'fixed': '固定设备',
    'state': '国资设备',
    'instrument': '仪器仪表',
    'consumables': '易耗品',
    '通用仪器': '通用仪器',
    '电子设备': '电子设备',
    '算力设备': '算力设备',
    '玻璃器皿': '玻璃器皿'
  }
  return map[typeName] || typeName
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

const handleExport = async () => {
  try {
    // 确保数据已加载
    if (!statsData.labStats) {
      await getStats()
    }
    
    // 准备报表数据
    const reportData = []
    
    // 从实验室统计数据生成报表
    if (statsData.labStats && statsData.labStats.names && statsData.labStats.repairRates) {
      statsData.labStats.names.forEach((labName, index) => {
        const repairRate = statsData.labStats.repairRates[index] || 0
        reportData.push({
          '实验室': labName,
          '完好率': `${repairRate}%`,
          '设备数量': statsData.labStats.deviceCounts ? statsData.labStats.deviceCounts[index] || 0 : 0
        })
      })
    }
    
    // 如果没有数据，显示提示
    if (reportData.length === 0) {
      ElMessage.warning('暂无数据可导出')
      return
    }
    
    // 创建Excel工作簿
    const ws = XLSX.utils.json_to_sheet(reportData)
    const wb = XLSX.utils.book_new()
    XLSX.utils.book_append_sheet(wb, ws, '实验室设备报表')
    
    // 添加设备类型分布数据
    if (statsData.deviceStats && statsData.deviceStats.typeDist) {
      const typeData = statsData.deviceStats.typeDist.map(item => ({
        '设备类型': getTypeName(item.name),
        '数量': item.value
      }))
      const typeWs = XLSX.utils.json_to_sheet(typeData)
      XLSX.utils.book_append_sheet(wb, typeWs, '设备类型分布')
    }
    
    // 添加借用趋势数据
    if (statsData.borrowStats && statsData.borrowStats.trend) {
      const trendData = []
      statsData.borrowStats.trend.dates.forEach((date, index) => {
        trendData.push({
          '日期': date,
          '借用次数': statsData.borrowStats.trend.counts[index] || 0
        })
      })
      const trendWs = XLSX.utils.json_to_sheet(trendData)
      XLSX.utils.book_append_sheet(wb, trendWs, '借用趋势')
    }
    
    // 导出Excel文件
    XLSX.writeFile(wb, '实验室设备数据报表.xlsx')
    ElMessage.success('Excel报表导出成功')
  } catch (error) {
    console.error('导出Excel失败:', error)
    ElMessage.error('导出Excel失败')
  }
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

const handleClearCache = async () => {
  try {
    const res = await statisticsApi.clearCache()
    if (res.code === 200) {
      ElMessage.success('缓存已清空')
      // 清空缓存后重新获取数据
      getStats()
    }
  } catch (error) {
    console.error('清空缓存失败:', error)
    ElMessage.error('清空缓存失败')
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
