<template>
  <div class="dashboard-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">仪表盘</h2>
      <p class="page-desc">系统数据概览与运营分析</p>
    </div>

    <!-- 统计卡片 -->
    <div class="stat-cards">
      <div
        v-for="(stat, index) in statCards"
        :key="stat.key"
        class="stat-card card"
        :style="{ animationDelay: `${index * 80}ms` }"
      >
        <div class="stat-icon" :style="{ background: stat.gradient }">
          <el-icon :size="24"><component :is="stat.icon" /></el-icon>
        </div>
        <div class="stat-content">
          <span class="stat-label">{{ stat.label }}</span>
          <span class="stat-value">{{ animatedValues[stat.key] ?? 0 }}</span>
        </div>
        <div class="stat-trend" :class="stat.trendUp ? 'up' : 'down'">
          <el-icon><Top v-if="stat.trendUp" /><Bottom v-else /></el-icon>
          {{ stat.trend }}
        </div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div class="chart-grid">
      <!-- 每日活跃用户折线图 -->
      <div class="chart-card card chart-wide">
        <div class="chart-header">
          <h3 class="chart-title">每日活跃用户</h3>
          <el-radio-group v-model="dailyRange" size="small">
            <el-radio-button label="7">近7天</el-radio-button>
            <el-radio-button label="30">近30天</el-radio-button>
          </el-radio-group>
        </div>
        <div class="chart-body">
          <v-chart :option="dailyActiveOption" autoresize class="chart-instance" />
        </div>
      </div>

      <!-- 各等级学习完成饼图 -->
      <div class="chart-card card">
        <div class="chart-header">
          <h3 class="chart-title">各等级学习完成</h3>
        </div>
        <div class="chart-body">
          <v-chart :option="levelPieOption" autoresize class="chart-instance" />
        </div>
      </div>

      <!-- 测试成绩分布柱状图 -->
      <div class="chart-card card">
        <div class="chart-header">
          <h3 class="chart-title">测试成绩分布</h3>
        </div>
        <div class="chart-body">
          <v-chart :option="scoreBarOption" autoresize class="chart-instance" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart, PieChart, BarChart } from 'echarts/charts'
import {
  TitleComponent, TooltipComponent, LegendComponent,
  GridComponent, DatasetComponent,
} from 'echarts/components'
import VChart from 'vue-echarts'
import {
  getStatistics, getDailyActiveUsers,
  getLevelCompletion, getScoreDistribution,
  getTodayCheckinCount,
} from '@/api/dashboard'
import { User, Reading, Headset, Collection, Top, Bottom } from '@element-plus/icons-vue'

use([
  CanvasRenderer, LineChart, PieChart, BarChart,
  TitleComponent, TooltipComponent, LegendComponent,
  GridComponent, DatasetComponent,
])

const dailyRange = ref('7')

// ---- 统计卡片数据 ----
const statistics = reactive({
  totalUsers: 0,
  totalVocabulary: 0,
  totalReading: 0,
  totalListening: 0,
  todayCheckin: 0,
})

const animatedValues = reactive({
  totalUsers: 0,
  totalVocabulary: 0,
  totalReading: 0,
  totalListening: 0,
  todayCheckin: 0,
})

const statCards = computed(() => [
  {
    key: 'totalUsers',
    label: '注册学员',
    icon: 'User',
    gradient: 'linear-gradient(135deg, #2563EB, #3B82F6)',
    trend: '+12%',
    trendUp: true,
  },
  {
    key: 'totalVocabulary',
    label: '词汇总数',
    icon: 'Collection',
    gradient: 'linear-gradient(135deg, #7C3AED, #8B5CF6)',
    trend: '+8%',
    trendUp: true,
  },
  {
    key: 'totalReading',
    label: '阅读材料',
    icon: 'Reading',
    gradient: 'linear-gradient(135deg, #10B981, #34D399)',
    trend: '+5%',
    trendUp: true,
  },
  {
    key: 'totalListening',
    label: '听力材料',
    icon: 'Headset',
    gradient: 'linear-gradient(135deg, #F59E0B, #FBBF24)',
    trend: '+15%',
    trendUp: true,
  },
  {
    key: 'todayCheckin',
    label: '今日打卡',
    icon: 'User',
    gradient: 'linear-gradient(135deg, #EF4444, #F87171)',
    trend: '实时',
    trendUp: true,
  },
])

// ---- 数字动画 ----
function animateNumber(key, target) {
  const duration = 800
  const start = animatedValues[key]
  const diff = target - start
  const startTime = performance.now()
  function step(now) {
    const elapsed = now - startTime
    const progress = Math.min(elapsed / duration, 1)
    const eased = 1 - Math.pow(1 - progress, 3)
    animatedValues[key] = Math.round(start + diff * eased)
    if (progress < 1) requestAnimationFrame(step)
  }
  requestAnimationFrame(step)
}

// ---- 图表数据 ----
const dailyActiveData = ref({ dates: [], values: [] })
const levelPieData = ref([])
const scoreBarData = ref({ ranges: [], values: [] })

// ---- 折线图配置 ----
const dailyActiveOption = computed(() => ({
  tooltip: {
    trigger: 'axis',
    backgroundColor: 'rgba(15, 23, 42, 0.85)',
    borderColor: 'rgba(37, 99, 235, 0.3)',
    textStyle: { color: '#fff', fontSize: 13 },
  },
  grid: { top: 20, right: 20, bottom: 30, left: 50 },
  xAxis: {
    type: 'category',
    data: dailyActiveData.value.dates,
    axisLine: { lineStyle: { color: '#E2E8F0' } },
    axisLabel: { color: '#64748B', fontSize: 12 },
    axisTick: { show: false },
  },
  yAxis: {
    type: 'value',
    splitLine: { lineStyle: { color: '#F1F5F9', type: 'dashed' } },
    axisLabel: { color: '#64748B', fontSize: 12 },
  },
  series: [{
    type: 'line',
    data: dailyActiveData.value.values,
    smooth: true,
    symbol: 'circle',
    symbolSize: 6,
    lineStyle: { width: 3, color: '#2563EB' },
    itemStyle: { color: '#2563EB', borderWidth: 2, borderColor: '#fff' },
    areaStyle: {
      color: {
        type: 'linear',
        x: 0, y: 0, x2: 0, y2: 1,
        colorStops: [
          { offset: 0, color: 'rgba(37, 99, 235, 0.2)' },
          { offset: 1, color: 'rgba(37, 99, 235, 0.02)' },
        ],
      },
    },
  }],
}))

// ---- 饼图配置 ----
const levelPieOption = computed(() => ({
  tooltip: {
    trigger: 'item',
    backgroundColor: 'rgba(15, 23, 42, 0.85)',
    borderColor: 'rgba(37, 99, 235, 0.3)',
    textStyle: { color: '#fff', fontSize: 13 },
    formatter: '{b}: {c} ({d}%)',
  },
  legend: {
    orient: 'vertical',
    right: 10,
    top: 'center',
    textStyle: { color: '#64748B', fontSize: 12 },
  },
  series: [{
    type: 'pie',
    radius: ['40%', '70%'],
    center: ['40%', '50%'],
    avoidLabelOverlap: true,
    itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
    label: { show: false },
    emphasis: {
      label: { show: true, fontSize: 14, fontWeight: 600 },
      itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0, 0, 0, 0.2)' },
    },
    data: levelPieData.value,
    color: ['#2563EB', '#7C3AED', '#10B981', '#F59E0B', '#EF4444', '#06B6D4'],
  }],
}))

// ---- 柱状图配置 ----
const scoreBarOption = computed(() => ({
  tooltip: {
    trigger: 'axis',
    backgroundColor: 'rgba(15, 23, 42, 0.85)',
    borderColor: 'rgba(37, 99, 235, 0.3)',
    textStyle: { color: '#fff', fontSize: 13 },
  },
  grid: { top: 20, right: 20, bottom: 30, left: 50 },
  xAxis: {
    type: 'category',
    data: scoreBarData.value.ranges,
    axisLine: { lineStyle: { color: '#E2E8F0' } },
    axisLabel: { color: '#64748B', fontSize: 12 },
    axisTick: { show: false },
  },
  yAxis: {
    type: 'value',
    splitLine: { lineStyle: { color: '#F1F5F9', type: 'dashed' } },
    axisLabel: { color: '#64748B', fontSize: 12 },
  },
  series: [{
    type: 'bar',
    data: scoreBarData.value.values,
    barWidth: '50%',
    itemStyle: {
      borderRadius: [6, 6, 0, 0],
      color: {
        type: 'linear',
        x: 0, y: 0, x2: 0, y2: 1,
        colorStops: [
          { offset: 0, color: '#7C3AED' },
          { offset: 1, color: '#2563EB' },
        ],
      },
    },
    emphasis: {
      itemStyle: { shadowBlur: 6, shadowColor: 'rgba(37, 99, 235, 0.3)' },
    },
  }],
}))

// ---- 加载数据 ----
async function loadStatistics() {
  try {
    const res = await getStatistics()
    const data = res.data || {}
    Object.assign(statistics, data)
    Object.keys(statistics).forEach((key) => {
      animateNumber(key, data[key] || 0)
    })
  } catch {
    // 使用模拟数据
    const mock = { totalUsers: 1286, totalVocabulary: 5420, totalReading: 328, totalListening: 156, todayCheckin: 0 }
    Object.assign(statistics, mock)
    Object.keys(mock).forEach((key) => animateNumber(key, mock[key]))
  }
}

async function loadTodayCheckin() {
  try {
    const res = await getTodayCheckinCount()
    const count = res.data?.todayCheckinCount || 0
    statistics.todayCheckin = count
    animateNumber('todayCheckin', count)
  } catch {
    statistics.todayCheckin = 0
    animateNumber('todayCheckin', 0)
  }
}

async function loadDailyActive() {
  try {
    const res = await getDailyActiveUsers({ days: dailyRange.value })
    dailyActiveData.value = res.data || { dates: [], values: [] }
  } catch {
    const dates = []
    const values = []
    for (let i = parseInt(dailyRange.value); i > 0; i--) {
      const d = new Date()
      d.setDate(d.getDate() - i)
      dates.push(`${d.getMonth() + 1}/${d.getDate()}`)
      values.push(Math.floor(Math.random() * 200 + 50))
    }
    dailyActiveData.value = { dates, values }
  }
}

async function loadLevelCompletion() {
  try {
    const res = await getLevelCompletion()
    levelPieData.value = res.data || []
  } catch {
    levelPieData.value = [
      { name: 'A1 入门', value: 420 },
      { name: 'A2 初级', value: 380 },
      { name: 'B1 中级', value: 290 },
      { name: 'B2 中高级', value: 180 },
      { name: 'C1 高级', value: 95 },
      { name: 'C2 精通', value: 42 },
    ]
  }
}

async function loadScoreDistribution() {
  try {
    const res = await getScoreDistribution()
    scoreBarData.value = res.data || { ranges: [], values: [] }
  } catch {
    scoreBarData.value = {
      ranges: ['0-20', '20-40', '40-60', '60-80', '80-100'],
      values: [25, 68, 185, 342, 256],
    }
  }
}

onMounted(() => {
  loadStatistics()
  loadTodayCheckin()
  loadDailyActive()
  loadLevelCompletion()
  loadScoreDistribution()
})
</script>

<style scoped>
.dashboard-page {
  animation: pageEnter 0.5s var(--ease-out) both;
}

@keyframes pageEnter {
  from { opacity: 0; transform: translateY(16px); }
  to { opacity: 1; transform: translateY(0); }
}

/* ---- 页面标题 ---- */
.page-header {
  margin-bottom: var(--spacing-6);
}

.page-title {
  font-family: var(--font-heading);
  font-size: var(--text-2xl);
  font-weight: var(--font-bold);
  color: var(--color-neutral-900);
  margin-bottom: var(--spacing-1);
}

.page-desc {
  font-size: var(--text-sm);
  color: var(--color-neutral-500);
}

/* ---- 统计卡片 ---- */
.stat-cards {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: var(--spacing-6);
  margin-bottom: var(--spacing-6);
}

.stat-card {
  padding: var(--spacing-6);
  display: flex;
  align-items: flex-start;
  gap: var(--spacing-4);
  position: relative;
  overflow: hidden;
  animation: cardSlideUp 0.5s var(--ease-out) both;
}

@keyframes cardSlideUp {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.stat-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.stat-label {
  font-size: var(--text-sm);
  color: var(--color-neutral-500);
  margin-bottom: var(--spacing-1);
}

.stat-value {
  font-family: var(--font-heading);
  font-size: var(--text-3xl);
  font-weight: var(--font-bold);
  color: var(--color-neutral-900);
  line-height: 1;
}

.stat-trend {
  position: absolute;
  top: var(--spacing-4);
  right: var(--spacing-4);
  font-size: var(--text-xs);
  font-weight: var(--font-medium);
  display: flex;
  align-items: center;
  gap: 2px;
  padding: 2px 8px;
  border-radius: var(--radius-full);
}

.stat-trend.up {
  color: var(--color-success-dark);
  background: var(--color-success-light);
}

.stat-trend.down {
  color: var(--color-error-dark);
  background: var(--color-error-light);
}

/* ---- 图表区域 ---- */
.chart-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--spacing-6);
}

.chart-wide {
  grid-column: 1 / -1;
}

.chart-card {
  padding: var(--spacing-6);
  animation: cardSlideUp 0.6s var(--ease-out) both;
  animation-delay: 0.3s;
}

.chart-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: var(--spacing-4);
}

.chart-title {
  font-family: var(--font-heading);
  font-size: var(--text-lg);
  font-weight: var(--font-semibold);
  color: var(--color-neutral-800);
}

.chart-body {
  height: 300px;
}

.chart-instance {
  width: 100%;
  height: 100%;
}

/* ---- 响应式 ---- */
@media (max-width: 1280px) {
  .stat-cards {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .stat-cards {
    grid-template-columns: 1fr;
  }
  .chart-grid {
    grid-template-columns: 1fr;
  }
}
</style>
