<template>
  <div class="statistics">
    <div class="page-header">
      <h2>统计报表</h2>
    </div>

    <div class="statistics-container">
      <!-- 统计卡片 -->
      <div class="stat-cards">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon size="32" color="#409EFF">
                <User />
              </el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ totalDisabledPersons }}</div>
              <div class="stat-label">残疾人总数</div>
            </div>
          </div>
        </el-card>

        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon size="32" color="#67C23A">
                <Service />
              </el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ totalServices }}</div>
              <div class="stat-label">服务总次数</div>
            </div>
          </div>
        </el-card>

        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon size="32" color="#E6A23C">
                <Calendar />
              </el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ servicesThisMonth }}</div>
              <div class="stat-label">本月服务次数</div>
            </div>
          </div>
        </el-card>

        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon size="32" color="#F56C6C">
                <TrendCharts />
              </el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ avgServicesPerPerson }}</div>
              <div class="stat-label">人均服务次数</div>
            </div>
          </div>
        </el-card>
      </div>

      <!-- 图表区域 -->
      <div class="charts-container">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-card class="chart-card">
              <template #header>
                <div class="chart-header">
                  <span>残疾人按残疾类别统计</span>
                </div>
              </template>
              <div ref="categoryChart" class="chart-container"></div>
            </el-card>
          </el-col>

          <el-col :span="12">
            <el-card class="chart-card">
              <template #header>
                <div class="chart-header">
                  <span>每月服务次数统计</span>
                </div>
              </template>
              <div ref="monthlyChart" class="chart-container"></div>
            </el-card>
          </el-col>
        </el-row>

        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="12">
            <el-card class="chart-card">
              <template #header>
                <div class="chart-header">
                  <span>服务类型分布</span>
                </div>
              </template>
              <div ref="serviceTypeChart" class="chart-container"></div>
            </el-card>
          </el-col>

          <el-col :span="12">
            <el-card class="chart-card">
              <template #header>
                <div class="chart-header">
                  <span>残疾等级分布</span>
                </div>
              </template>
              <div ref="disabilityLevelChart" class="chart-container"></div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed } from 'vue'
import * as echarts from 'echarts'
import { User, Service, Calendar, TrendCharts } from '@element-plus/icons-vue'
import {
  getTotalDisabledPersons,
  getTotalServices,
  getMonthlyServices,
  getDisabilityCategoryStats,
  getMonthlyServiceStats,
  getServiceTypeStats,
  getDisabilityLevelStats
} from '@/api/statistics'

/* 统计数据 */
const totalDisabledPersons = ref(0)
const totalServices = ref(0)
const servicesThisMonth = ref(0)

/* 图表实例 */
const categoryChart = ref<HTMLElement>()
const monthlyChart = ref<HTMLElement>()
const serviceTypeChart = ref<HTMLElement>()
const disabilityLevelChart = ref<HTMLElement>()

let categoryChartInstance: echarts.ECharts | null = null
let monthlyChartInstance: echarts.ECharts | null = null
let serviceTypeChartInstance: echarts.ECharts | null = null
let disabilityLevelChartInstance: echarts.ECharts | null = null

/* 加载所有统计 */
const loadAllStats = async () => {
  try {
    const [p, s, m, cat, mon, type, level] = await Promise.all([
      getTotalDisabledPersons(),
      getTotalServices(),
      getMonthlyServices(),
      getDisabilityCategoryStats(),
      getMonthlyServiceStats(),
      getServiceTypeStats(),
      getDisabilityLevelStats()
    ])
    totalDisabledPersons.value = p
    totalServices.value = s
    servicesThisMonth.value = m

    // 初始化图表
    initCharts(cat, mon, type, level)
  } catch (e: any) {
    console.error(e.message)
  }
}

/* 人均服务次数 */
const avgServicesPerPerson = computed(() => {
  if (totalDisabledPersons.value === 0) return '0.0'
  return (totalServices.value / totalDisabledPersons.value).toFixed(1)
})

/* 初始化全部图表 */
const initCharts = (
  cat: Record<string, number>,
  mon: Record<string, number>,
  type: Record<string, number>,
  level: Record<string, number>
) => {
  // 1. 残疾类别柱状图
  if (categoryChart.value) {
    categoryChartInstance = echarts.init(categoryChart.value)
    categoryChartInstance.setOption({
      title: { text: '残疾人按残疾类别统计', left: 'center' },
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: Object.keys(cat) },
      yAxis: { type: 'value', name: '人数' },
      series: [{ data: Object.values(cat), type: 'bar', itemStyle: { color: '#409EFF' } }]
    })
  }

  // 2. 每月服务折线图
  if (monthlyChart.value) {
    monthlyChartInstance = echarts.init(monthlyChart.value)
    monthlyChartInstance.setOption({
      title: { text: '每月服务次数统计', left: 'center' },
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: Object.keys(mon) },
      yAxis: { type: 'value', name: '服务次数' },
      series: [{
        data: Object.values(mon),
        type: 'line',
        smooth: true,
        itemStyle: { color: '#67C23A' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(103, 194, 58, 0.3)' },
            { offset: 1, color: 'rgba(103, 194, 58, 0.1)' }
          ])
        }
      }]
    })
  }

  // 3. 服务类型饼图
  if (serviceTypeChart.value) {
    serviceTypeChartInstance = echarts.init(serviceTypeChart.value)
    serviceTypeChartInstance.setOption({
      title: { text: '服务类型分布', left: 'center' },
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      series: [{
        name: '服务类型',
        type: 'pie',
        radius: '50%',
        data: Object.entries(type).map(([name, value]) => ({ name, value })),
        emphasis: { itemStyle: { shadowBlur: 10, shadowColor: 'rgba(0,0,0,0.5)' } }
      }]
    })
  }

  // 4. 残疾等级环形饼图
  if (disabilityLevelChart.value) {
    disabilityLevelChartInstance = echarts.init(disabilityLevelChart.value)
    disabilityLevelChartInstance.setOption({
      title: { text: '残疾等级分布', left: 'center' },
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      series: [{
        name: '残疾等级',
        type: 'pie',
        radius: ['40%', '70%'],
        data: Object.entries(level).map(([name, value]) => ({ name, value })),
        emphasis: { label: { show: true, fontSize: '20', fontWeight: 'bold' } }
      }]
    })
  }
}

/* 响应式 */
const handleResize = () => {
  categoryChartInstance?.resize()
  monthlyChartInstance?.resize()
  serviceTypeChartInstance?.resize()
  disabilityLevelChartInstance?.resize()
}

onMounted(() => {
  loadAllStats()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  categoryChartInstance?.dispose()
  monthlyChartInstance?.dispose()
  serviceTypeChartInstance?.dispose()
  disabilityLevelChartInstance?.dispose()
})
</script>

<style scoped>
/* **************** 暖系动效统计报表 **************** */
.statistics {
  padding: 24px;
  min-height: 100vh;
  background: linear-gradient(135deg, #fffbf7 0%, #f9f0e6 100%);
  font-family: 'Quicksand', 'PingFang SC', sans-serif;
  animation: fadeIn 0.8s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }

  to {
    opacity: 1;
  }
}

/* 顶部标题 */
.page-header {
  margin-bottom: 24px;
  animation: slideDown 0.6s ease-out;
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.page-header h2 {
  margin: 0;
  color: #5c3d2e;
  font-size: 28px;
  font-weight: 600;
}

/* 统计卡片 */
.stat-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 24px;
  margin-bottom: 24px;
}

.stat-card {
  border-radius: 16px;
  background: #fffaf3;
  box-shadow: 0 4px 12px rgba(255, 142, 114, 0.08);
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 20px rgba(255, 142, 114, 0.15);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 24px;
}

.stat-icon {
  padding: 15px;
  border-radius: 12px;
  background: linear-gradient(135deg, #ffd8c9 0%, #ffb8a9 100%);
  color: #fff;
  font-size: 32px;
}

.stat-info {
  flex: 1;
}

.stat-number {
  font-size: 32px;
  font-weight: 700;
  background: linear-gradient(135deg, #ff8e72 0%, #ff6f50 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #8e6e65;
}

/* 图表区域 */
.charts-container {
  margin-top: 24px;
}

.chart-card {
  border-radius: 16px;
  background: #fffaf3;
  box-shadow: 0 4px 12px rgba(255, 142, 114, 0.08);
  transition: all 0.3s ease;
}

.chart-card:hover {
  box-shadow: 0 8px 20px rgba(255, 142, 114, 0.15);
}

.chart-header {
  font-size: 16px;
  font-weight: 600;
  color: #5c3d2e;
  padding: 16px 24px 0;
}

.chart-container {
  height: 400px;
  width: 100%;
  padding: 0 24px 24px;
}

/* 图表暖色系 */
.chart-container {
  --chart-main: linear-gradient(135deg, #ffb8a9 0%, #ff8e72 100%);
  --chart-area: rgba(255, 184, 169, 0.3);
  --chart-shadow: rgba(255, 142, 114, 0.2);
}
</style>