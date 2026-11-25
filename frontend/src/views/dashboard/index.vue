<template>
  <!-- 商家角色展示商家首页 -->
  <MerchantDashboard v-if="isMerchant" />
  <!-- 管理员角色展示管理员首页 -->
  <div v-else class="dashboard-container">
    <!-- 第一行：统计卡片 -->
    <el-row :gutter="10" class="stat-row">
      <el-col :span="6" v-for="(item, index) in statCards" :key="index">
        <el-card shadow="hover" class="stat-card" :body-style="{ padding: '12px 14px' }">
          <div class="stat-card-content">
            <div class="stat-info">
              <div class="stat-label">{{ item.label }}</div>
              <div class="stat-value">{{ item.value }}</div>
            </div>
            <div class="stat-icon" :style="{ backgroundColor: item.bgColor }">
              <el-icon :size="22" :color="item.iconColor">
                <component :is="item.icon" />
              </el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域：两行三列自适应高度 -->
    <div class="charts-area">
      <!-- 第一行图表 -->
      <el-row :gutter="10" class="chart-row">
        <el-col :span="8">
          <el-card shadow="hover" class="chart-card" :body-style="{ padding: '8px 10px', flex: 1, minHeight: 0 }">
            <template #header>
              <span class="chart-title">今日订单趋势</span>
            </template>
            <div ref="orderTrendRef" class="chart-box"></div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover" class="chart-card" :body-style="{ padding: '8px 10px', flex: 1, minHeight: 0 }">
            <template #header>
              <span class="chart-title">本周营收</span>
            </template>
            <div ref="weeklyRevenueRef" class="chart-box"></div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover" class="chart-card" :body-style="{ padding: '8px 10px', flex: 1, minHeight: 0 }">
            <template #header>
              <span class="chart-title">分类销量分布</span>
            </template>
            <div ref="categorySalesRef" class="chart-box"></div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 第二行图表 -->
      <el-row :gutter="10" class="chart-row">
        <el-col :span="8">
          <el-card shadow="hover" class="chart-card" :body-style="{ padding: '8px 10px', flex: 1, minHeight: 0 }">
            <template #header>
              <span class="chart-title">订单状态分布</span>
            </template>
            <div ref="orderStatusRef" class="chart-box"></div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover" class="chart-card" :body-style="{ padding: '8px 10px', flex: 1, minHeight: 0 }">
            <template #header>
              <span class="chart-title">热销菜品 TOP10</span>
            </template>
            <div ref="hotFoodsRef" class="chart-box"></div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover" class="chart-card" :body-style="{ padding: '8px 10px', flex: 1, minHeight: 0 }">
            <template #header>
              <span class="chart-title">用户增长趋势</span>
            </template>
            <div ref="userGrowthRef" class="chart-box"></div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import { useUserStore } from '@/store/user'
import { getOverview, getOrderTrend, getWeeklyRevenue, getCategorySales, getOrderStatus, getHotFoods, getUserGrowth } from '@/api/dashboard'
import MerchantDashboard from './merchant.vue'

const userStore = useUserStore()
const isMerchant = computed(() => userStore.userInfo?.roleId === 2)

/* ========== 统计卡片数据 ========== */
const statCards = reactive([
  { label: '今日订单', value: 0, icon: 'Document', bgColor: '#e6f4ff', iconColor: '#1890ff' },
  { label: '今日营收', value: '¥0', icon: 'Money', bgColor: '#e8f5e9', iconColor: '#52c41a' },
  { label: '总用户数', value: 0, icon: 'User', bgColor: '#e6f7ff', iconColor: '#13c2c2' },
  { label: '总商家数', value: 0, icon: 'Shop', bgColor: '#f0f5ff', iconColor: '#2f54eb' }
])

/* ========== 图表 DOM 引用 ========== */
const orderTrendRef = ref(null)
const weeklyRevenueRef = ref(null)
const categorySalesRef = ref(null)
const orderStatusRef = ref(null)
const hotFoodsRef = ref(null)
const userGrowthRef = ref(null)

// 存储 ECharts 实例，用于销毁和 resize
let chartInstances = []

/* ========== 图表颜色方案（蓝绿色系，无紫色和橙色） ========== */
const colorPalette = ['#1890ff', '#13c2c2', '#52c41a', '#2f54eb', '#36cfc9', '#40a9ff', '#73d13d', '#597ef7', '#5cdbd3', '#69c0ff']

/**
 * 初始化 ECharts 图表
 * @param {HTMLElement} dom - 图表容器 DOM 元素
 * @returns {echarts.ECharts} 图表实例
 */
function initChart(dom) {
  const chart = echarts.init(dom)
  chartInstances.push(chart)
  return chart
}

/**
 * 加载统计卡片数据
 */
async function loadStatCards() {
  try {
    const res = await getOverview()
    const data = res.data || {}
    statCards[0].value = data.todayOrders ?? 0
    statCards[1].value = `¥${Number(data.todayRevenue ?? 0).toLocaleString()}`
    statCards[2].value = Number(data.totalUsers ?? 0).toLocaleString()
    statCards[3].value = Number(data.totalMerchants ?? 0).toLocaleString()
  } catch {
    // 接口未就绪时使用默认示例数据
    statCards[0].value = 128
    statCards[1].value = '¥8,650'
    statCards[2].value = '3,256'
    statCards[3].value = '86'
  }
}

/**
 * 初始化今日订单趋势折线图
 */
function initOrderTrend() {
  const chart = initChart(orderTrendRef.value)
  const hours = Array.from({ length: 24 }, (_, i) => `${i}:00`)
  const defaultData = [2, 1, 1, 0, 0, 3, 8, 15, 25, 30, 28, 35, 45, 40, 32, 28, 35, 42, 48, 38, 30, 22, 12, 5]

  getOrderTrend().then((res) => {
    const rawList = res.data
    if (Array.isArray(rawList) && rawList.length > 0 && typeof rawList[0] === 'object') {
      const data = new Array(24).fill(0)
      rawList.forEach((item) => { data[item.hour] = item.count || 0 })
      setOrderTrendOption(chart, hours, data)
    } else {
      setOrderTrendOption(chart, hours, rawList || defaultData)
    }
  }).catch(() => {
    setOrderTrendOption(chart, hours, defaultData)
  })
}

function setOrderTrendOption(chart, hours, data) {
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '8%', right: '4%', top: '8%', bottom: '12%' },
    xAxis: { type: 'category', data: hours, axisLabel: { fontSize: 10, interval: 3 } },
    yAxis: { type: 'value', axisLabel: { fontSize: 10 } },
    series: [{
      data, type: 'line', smooth: true,
      lineStyle: { color: '#1890ff', width: 2 },
      areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
        { offset: 0, color: 'rgba(24,144,255,0.3)' },
        { offset: 1, color: 'rgba(24,144,255,0.02)' }
      ]) },
      itemStyle: { color: '#1890ff' }
    }]
  })
}

/**
 * 初始化本周营收柱状图
 */
function initWeeklyRevenue() {
  const chart = initChart(weeklyRevenueRef.value)
  const defaultDays = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
  const defaultData = [5200, 6800, 7100, 6400, 8200, 9500, 8650]
  const weekDayNames = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']

  getWeeklyRevenue().then((res) => {
    const rawList = res.data
    if (Array.isArray(rawList) && rawList.length > 0 && typeof rawList[0] === 'object') {
      const days = rawList.map((item) => {
        const d = new Date(item.date)
        return weekDayNames[d.getDay()]
      })
      const values = rawList.map((item) => Number(item.revenue) || 0)
      setWeeklyRevenueOption(chart, days, values)
    } else {
      setWeeklyRevenueOption(chart, defaultDays, rawList || defaultData)
    }
  }).catch(() => {
    setWeeklyRevenueOption(chart, defaultDays, defaultData)
  })
}

function setWeeklyRevenueOption(chart, days, data) {
  chart.setOption({
    tooltip: { trigger: 'axis', formatter: '{b}: ¥{c}' },
    grid: { left: '10%', right: '4%', top: '8%', bottom: '12%' },
    xAxis: { type: 'category', data: days, axisLabel: { fontSize: 10 } },
    yAxis: { type: 'value', axisLabel: { fontSize: 10 } },
    series: [{
      data, type: 'bar', barWidth: '40%',
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#1890ff' },
          { offset: 1, color: '#69c0ff' }
        ]),
        borderRadius: [4, 4, 0, 0]
      }
    }]
  })
}

/**
 * 初始化分类销量饼图
 */
function initCategorySales() {
  const chart = initChart(categorySalesRef.value)
  const defaultData = [
    { value: 320, name: '快餐便当' },
    { value: 240, name: '甜品饮品' },
    { value: 180, name: '火锅烧烤' },
    { value: 150, name: '地方小吃' },
    { value: 110, name: '西餐料理' }
  ]

  getCategorySales().then((res) => {
    const rawList = res.data
    if (Array.isArray(rawList) && rawList.length > 0 && rawList[0].categoryName !== undefined) {
      const data = rawList.map((item) => ({
        name: item.categoryName,
        value: Number(item.totalSales) || 0
      }))
      setCategorySalesOption(chart, data)
    } else {
      setCategorySalesOption(chart, rawList || defaultData)
    }
  }).catch(() => {
    setCategorySalesOption(chart, defaultData)
  })
}

function setCategorySalesOption(chart, data) {
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { orient: 'vertical', right: '2%', top: 'center', textStyle: { fontSize: 10 } },
    color: colorPalette,
    series: [{
      type: 'pie', radius: ['0%', '65%'],
      center: ['40%', '50%'],
      label: { fontSize: 10 },
      data
    }]
  })
}

/**
 * 初始化订单状态环形图
 */
function initOrderStatus() {
  const chart = initChart(orderStatusRef.value)
  const statusNameMap = { 0: '待支付', 1: '待接单', 2: '制作中', 3: '配送中', 4: '已完成', 5: '已取消' }
  const defaultData = [
    { value: 15, name: '待支付' },
    { value: 22, name: '待接单' },
    { value: 18, name: '制作中' },
    { value: 12, name: '配送中' },
    { value: 280, name: '已完成' },
    { value: 8, name: '已取消' }
  ]

  getOrderStatus().then((res) => {
    const rawList = res.data
    if (Array.isArray(rawList) && rawList.length > 0 && rawList[0].status !== undefined) {
      const data = rawList.map((item) => ({
        name: statusNameMap[item.status] || `状态${item.status}`,
        value: Number(item.count) || 0
      }))
      setOrderStatusOption(chart, data)
    } else {
      setOrderStatusOption(chart, rawList || defaultData)
    }
  }).catch(() => {
    setOrderStatusOption(chart, defaultData)
  })
}

function setOrderStatusOption(chart, data) {
  chart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { orient: 'vertical', right: '2%', top: 'center', textStyle: { fontSize: 10 } },
    color: ['#bfbfbf', '#1890ff', '#faad14', '#13c2c2', '#52c41a', '#f5222d'],
    series: [{
      type: 'pie', radius: ['40%', '65%'],
      center: ['40%', '50%'],
      label: { fontSize: 10 },
      data
    }]
  })
}

/**
 * 初始化热销菜品 TOP10 横向柱状图
 */
function initHotFoods() {
  const chart = initChart(hotFoodsRef.value)
  const defaultNames = ['宫保鸡丁', '鱼香肉丝', '麻婆豆腐', '红烧肉', '酸菜鱼', '水煮牛肉', '糖醋排骨', '回锅肉', '干锅花菜', '蛋炒饭']
  const defaultValues = [520, 480, 450, 420, 380, 350, 320, 300, 280, 260]

  getHotFoods().then((res) => {
    const rawList = res.data
    if (Array.isArray(rawList) && rawList.length > 0 && rawList[0].foodName !== undefined) {
      const names = rawList.map((item) => item.foodName)
      const values = rawList.map((item) => Number(item.totalSales) || 0)
      setHotFoodsOption(chart, names, values)
    } else if (rawList && rawList.names) {
      setHotFoodsOption(chart, rawList.names, rawList.values)
    } else {
      setHotFoodsOption(chart, defaultNames, defaultValues)
    }
  }).catch(() => {
    setHotFoodsOption(chart, defaultNames, defaultValues)
  })
}

function setHotFoodsOption(chart, names, values) {
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '22%', right: '8%', top: '4%', bottom: '8%' },
    xAxis: { type: 'value', axisLabel: { fontSize: 10 } },
    yAxis: { type: 'category', data: names.reverse(), axisLabel: { fontSize: 10 } },
    series: [{
      data: values.reverse(), type: 'bar',
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#69c0ff' },
          { offset: 1, color: '#1890ff' }
        ]),
        borderRadius: [0, 4, 4, 0]
      }
    }]
  })
}

/**
 * 初始化用户增长趋势面积图
 */
function initUserGrowth() {
  const chart = initChart(userGrowthRef.value)
  const defaultMonths = ['1月', '2月', '3月', '4月', '5月', '6月']
  const defaultData = [120, 200, 350, 480, 650, 820]

  getUserGrowth().then((res) => {
    const rawList = res.data
    if (Array.isArray(rawList) && rawList.length > 0 && rawList[0].date !== undefined) {
      const dates = rawList.map((item) => {
        const d = String(item.date)
        return d.length >= 10 ? d.substring(5) : d
      })
      const values = rawList.map((item) => Number(item.count) || 0)
      setUserGrowthOption(chart, dates, values)
    } else if (rawList && rawList.months) {
      setUserGrowthOption(chart, rawList.months, rawList.values)
    } else {
      setUserGrowthOption(chart, defaultMonths, defaultData)
    }
  }).catch(() => {
    setUserGrowthOption(chart, defaultMonths, defaultData)
  })
}

function setUserGrowthOption(chart, months, data) {
  chart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '8%', right: '4%', top: '8%', bottom: '12%' },
    xAxis: { type: 'category', data: months, axisLabel: { fontSize: 10 } },
    yAxis: { type: 'value', axisLabel: { fontSize: 10 } },
    series: [{
      data, type: 'line', smooth: true,
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(19,194,194,0.3)' },
          { offset: 1, color: 'rgba(19,194,194,0.02)' }
        ])
      },
      lineStyle: { color: '#13c2c2', width: 2 },
      itemStyle: { color: '#13c2c2' }
    }]
  })
}

/**
 * 监听窗口大小变化，自适应图表尺寸
 */
function handleResize() {
  chartInstances.forEach((chart) => chart.resize())
}

onMounted(async () => {
  if (isMerchant.value) return
  await loadStatCards()
  await nextTick()
  initOrderTrend()
  initWeeklyRevenue()
  initCategorySales()
  initOrderStatus()
  initHotFoods()
  initUserGrowth()
  window.addEventListener('resize', handleResize)
  setTimeout(handleResize, 100)
})

onBeforeUnmount(() => {
  if (isMerchant.value) return
  chartInstances.forEach((chart) => chart.dispose())
  chartInstances = []
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.dashboard-container {
  height: calc(100vh - 50px - 32px);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* 统计卡片行 */
.stat-row {
  margin-bottom: 8px;
  flex-shrink: 0;
}

.stat-card-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.stat-info {
  flex: 1;
}

.stat-label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 4px;
}

.stat-value {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.stat-icon {
  width: 42px;
  height: 42px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

/* 图表区域自适应撑满剩余空间 */
.charts-area {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.chart-row {
  flex: 1;
  min-height: 0;
}

.chart-row :deep(.el-col) {
  height: 100%;
}

.chart-card {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.chart-card :deep(.el-card__body) {
  display: flex;
  flex-direction: column;
}

.chart-title {
  font-size: 13px;
  font-weight: 600;
  color: #303133;
}

.chart-box {
  width: 100%;
  flex: 1;
  min-height: 0;
}

:deep(.el-card__header) {
  padding: 6px 10px;
  border-bottom: 1px solid #f0f0f0;
}
</style>
