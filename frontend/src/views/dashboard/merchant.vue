<template>
  <div class="merchant-dashboard">
    <!-- 店铺信息栏 -->
    <div class="shop-header">
      <div class="shop-info">
        <div class="shop-greeting">
          <span class="greeting-text">{{ greetingText }}，</span>
          <span class="shop-name">{{ userStore.nickname }}</span>
        </div>
        <div class="shop-status">
          <el-tag type="success" size="small">营业中</el-tag>
          <span class="date-text">{{ todayDate }}</span>
        </div>
      </div>
    </div>

    <!-- 核心指标卡片 -->
    <el-row :gutter="12" class="stat-row">
      <el-col :span="4" v-for="(item, index) in statCards" :key="index">
        <div class="stat-card" :style="{ borderLeft: `3px solid ${item.color}` }">
          <div class="stat-card-icon" :style="{ backgroundColor: item.bgColor }">
            <el-icon :size="20" :color="item.color"><component :is="item.icon" /></el-icon>
          </div>
          <div class="stat-card-info">
            <div class="stat-card-value">{{ item.value }}</div>
            <div class="stat-card-label">{{ item.label }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <div class="charts-area">
      <el-row :gutter="12" class="chart-row">
        <!-- 今日订单趋势 -->
        <el-col :span="8">
          <el-card shadow="hover" class="chart-card">
            <template #header><span class="chart-title">📈 今日订单趋势</span></template>
            <div ref="orderTrendRef" class="chart-box"></div>
          </el-card>
        </el-col>
        <!-- 本周营收 -->
        <el-col :span="8">
          <el-card shadow="hover" class="chart-card">
            <template #header><span class="chart-title">💰 本周营收</span></template>
            <div ref="weeklyRevenueRef" class="chart-box"></div>
          </el-card>
        </el-col>
        <!-- 订单状态分布 -->
        <el-col :span="8">
          <el-card shadow="hover" class="chart-card">
            <template #header><span class="chart-title">📊 订单状态分布</span></template>
            <div ref="orderStatusRef" class="chart-box"></div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="12" class="chart-row">
        <!-- 分类销量 -->
        <el-col :span="8">
          <el-card shadow="hover" class="chart-card">
            <template #header><span class="chart-title">🍕 分类销量分布</span></template>
            <div ref="categorySalesRef" class="chart-box"></div>
          </el-card>
        </el-col>
        <!-- 热销菜品 -->
        <el-col :span="8">
          <el-card shadow="hover" class="chart-card">
            <template #header><span class="chart-title">🔥 热销菜品 TOP10</span></template>
            <div ref="hotFoodsRef" class="chart-box"></div>
          </el-card>
        </el-col>
        <!-- 最新评价 -->
        <el-col :span="8">
          <el-card shadow="hover" class="chart-card review-card">
            <template #header><span class="chart-title">💬 最新评价</span></template>
            <div class="review-list" v-if="recentReviews.length > 0">
              <div class="review-item" v-for="item in recentReviews" :key="item.id">
                <div class="review-top">
                  <span class="review-user">{{ item.userNickname || '匿名用户' }}</span>
                  <div class="review-stars">
                    <span v-for="s in 5" :key="s" :class="['star', s <= item.rating ? 'star-active' : '']">★</span>
                  </div>
                </div>
                <div class="review-content">{{ item.content }}</div>
                <div class="review-time">{{ formatTime(item.createTime) }}</div>
                <div class="review-reply" v-if="item.reply">
                  <span class="reply-label">商家回复：</span>{{ item.reply }}
                </div>
              </div>
            </div>
            <el-empty v-else description="暂无评价" :image-size="60" />
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, nextTick, computed } from 'vue'
import * as echarts from 'echarts'
import { useUserStore } from '@/store/user'
import {
  getMerchantOverview,
  getMerchantOrderTrend,
  getMerchantWeeklyRevenue,
  getMerchantCategorySales,
  getMerchantOrderStatus,
  getMerchantHotFoods,
  getMerchantRecentReviews
} from '@/api/dashboard'

const userStore = useUserStore()

const greetingText = computed(() => {
  const h = new Date().getHours()
  if (h < 6) return '夜深了'
  if (h < 11) return '上午好'
  if (h < 14) return '中午好'
  if (h < 18) return '下午好'
  return '晚上好'
})

const todayDate = computed(() => {
  const d = new Date()
  return `${d.getFullYear()}年${d.getMonth() + 1}月${d.getDate()}日`
})

const statCards = reactive([
  { label: '今日订单', value: 0, icon: 'Document', color: '#1890ff', bgColor: '#e6f4ff' },
  { label: '今日营收', value: '¥0', icon: 'Money', color: '#52c41a', bgColor: '#e8f5e9' },
  { label: '待接订单', value: 0, icon: 'Bell', color: '#fa8c16', bgColor: '#fff7e6' },
  { label: '菜品总数', value: 0, icon: 'Dish', color: '#13c2c2', bgColor: '#e6fffb' },
  { label: '评价总数', value: 0, icon: 'ChatDotRound', color: '#722ed1', bgColor: '#f9f0ff' },
  { label: '平均评分', value: '5.0', icon: 'Star', color: '#eb2f96', bgColor: '#fff0f6' }
])

const orderTrendRef = ref(null)
const weeklyRevenueRef = ref(null)
const orderStatusRef = ref(null)
const categorySalesRef = ref(null)
const hotFoodsRef = ref(null)

let chartInstances = []
const recentReviews = ref([])

const themeColors = {
  primary: '#1890ff',
  success: '#52c41a',
  warning: '#fa8c16',
  info: '#13c2c2',
  purple: '#722ed1',
  pink: '#eb2f96'
}

function initChart(dom) {
  const chart = echarts.init(dom)
  chartInstances.push(chart)
  return chart
}

function formatTime(t) {
  if (!t) return ''
  const d = new Date(t)
  return `${d.getMonth() + 1}-${d.getDate()} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
}

async function loadOverview() {
  try {
    const res = await getMerchantOverview()
    const d = res.data || {}
    statCards[0].value = d.todayOrders ?? 0
    statCards[1].value = `¥${Number(d.todayRevenue ?? 0).toLocaleString()}`
    statCards[2].value = d.pendingOrders ?? 0
    statCards[3].value = d.totalFoods ?? 0
    statCards[4].value = d.totalReviews ?? 0
    statCards[5].value = d.avgRating ?? '5.0'
  } catch { /* keep defaults */ }
}

function initOrderTrend() {
  const chart = initChart(orderTrendRef.value)
  const hours = Array.from({ length: 24 }, (_, i) => `${i}:00`)
  getMerchantOrderTrend().then(res => {
    const rawList = res.data || []
    const data = new Array(24).fill(0)
    if (Array.isArray(rawList)) {
      rawList.forEach(item => { data[item.hour] = item.count || 0 })
    }
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: '10%', right: '4%', top: '8%', bottom: '14%' },
      xAxis: { type: 'category', data: hours, axisLabel: { fontSize: 10, interval: 3 } },
      yAxis: { type: 'value', minInterval: 1, axisLabel: { fontSize: 10 } },
      series: [{
        data, type: 'line', smooth: true,
        lineStyle: { color: themeColors.primary, width: 2 },
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(24,144,255,0.25)' },
          { offset: 1, color: 'rgba(24,144,255,0.02)' }
        ]) },
        itemStyle: { color: themeColors.primary }
      }]
    })
  }).catch(() => {})
}

function initWeeklyRevenue() {
  const chart = initChart(weeklyRevenueRef.value)
  const weekDayNames = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  getMerchantWeeklyRevenue().then(res => {
    const rawList = res.data || []
    let days = [], values = []
    if (Array.isArray(rawList) && rawList.length > 0 && typeof rawList[0] === 'object') {
      days = rawList.map(item => { const d = new Date(item.date); return weekDayNames[d.getDay()] })
      values = rawList.map(item => Number(item.revenue) || 0)
    }
    chart.setOption({
      tooltip: { trigger: 'axis', formatter: '{b}: ¥{c}' },
      grid: { left: '12%', right: '4%', top: '8%', bottom: '14%' },
      xAxis: { type: 'category', data: days, axisLabel: { fontSize: 10 } },
      yAxis: { type: 'value', axisLabel: { fontSize: 10 } },
      series: [{
        data: values, type: 'bar', barWidth: '40%',
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: themeColors.success },
            { offset: 1, color: '#b7eb8f' }
          ]),
          borderRadius: [4, 4, 0, 0]
        }
      }]
    })
  }).catch(() => {})
}

function initOrderStatus() {
  const chart = initChart(orderStatusRef.value)
  const statusNameMap = { 0: '待支付', 1: '待接单', 2: '制作中', 3: '配送中', 4: '已完成', 5: '已取消' }
  getMerchantOrderStatus().then(res => {
    const rawList = res.data || []
    const data = rawList.map(item => ({
      name: statusNameMap[item.status] || `状态${item.status}`,
      value: Number(item.count) || 0
    }))
    chart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { orient: 'vertical', right: '2%', top: 'center', textStyle: { fontSize: 10 } },
      color: ['#bfbfbf', '#1890ff', '#faad14', '#13c2c2', '#52c41a', '#f5222d'],
      series: [{
        type: 'pie', radius: ['38%', '65%'], center: ['38%', '50%'],
        label: { fontSize: 10 },
        data
      }]
    })
  }).catch(() => {})
}

function initCategorySales() {
  const chart = initChart(categorySalesRef.value)
  getMerchantCategorySales().then(res => {
    const rawList = res.data || []
    const data = rawList.map(item => ({
      name: item.categoryName,
      value: Number(item.totalSales) || 0
    }))
    chart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: ¥{c} ({d}%)' },
      legend: { orient: 'vertical', right: '2%', top: 'center', textStyle: { fontSize: 10 } },
      color: ['#1890ff', '#13c2c2', '#52c41a', '#fa8c16', '#722ed1', '#eb2f96', '#36cfc9', '#40a9ff'],
      series: [{
        type: 'pie', radius: ['0%', '65%'], center: ['38%', '50%'],
        label: { fontSize: 10 },
        data
      }]
    })
  }).catch(() => {})
}

function initHotFoods() {
  const chart = initChart(hotFoodsRef.value)
  getMerchantHotFoods().then(res => {
    const rawList = res.data || []
    const names = rawList.map(item => item.foodName).reverse()
    const values = rawList.map(item => Number(item.totalSales) || 0).reverse()
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: '28%', right: '8%', top: '4%', bottom: '8%' },
      xAxis: { type: 'value', axisLabel: { fontSize: 10 } },
      yAxis: { type: 'category', data: names, axisLabel: { fontSize: 10 } },
      series: [{
        data: values, type: 'bar',
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#ffd666' },
            { offset: 1, color: '#fa8c16' }
          ]),
          borderRadius: [0, 4, 4, 0]
        }
      }]
    })
  }).catch(() => {})
}

async function loadRecentReviews() {
  try {
    const res = await getMerchantRecentReviews()
    recentReviews.value = res.data || []
  } catch { /* keep empty */ }
}

function handleResize() {
  chartInstances.forEach(chart => chart.resize())
}

onMounted(async () => {
  await loadOverview()
  await nextTick()
  initOrderTrend()
  initWeeklyRevenue()
  initOrderStatus()
  initCategorySales()
  initHotFoods()
  loadRecentReviews()
  window.addEventListener('resize', handleResize)
  setTimeout(handleResize, 100)
})

onBeforeUnmount(() => {
  chartInstances.forEach(chart => chart.dispose())
  chartInstances = []
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.merchant-dashboard {
  height: calc(100vh - 50px - 32px);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.shop-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 8px;
  padding: 14px 20px;
  margin-bottom: 10px;
  flex-shrink: 0;
}

.shop-info {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.greeting-text {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.85);
}

.shop-name {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
}

.shop-status {
  display: flex;
  align-items: center;
  gap: 10px;
}

.date-text {
  color: rgba(255, 255, 255, 0.75);
  font-size: 13px;
}

.stat-row {
  margin-bottom: 10px;
  flex-shrink: 0;
}

.stat-card {
  background: #fff;
  border-radius: 6px;
  padding: 12px 14px;
  display: flex;
  align-items: center;
  gap: 10px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  transition: box-shadow 0.2s;
}

.stat-card:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.12);
}

.stat-card-icon {
  width: 38px;
  height: 38px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-card-info {
  flex: 1;
  min-width: 0;
}

.stat-card-value {
  font-size: 18px;
  font-weight: 700;
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.stat-card-label {
  font-size: 11px;
  color: #909399;
  margin-top: 2px;
}

.charts-area {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  gap: 10px;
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
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  padding: 8px 10px;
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
  padding: 8px 12px;
  border-bottom: 1px solid #f0f0f0;
}

/* 评价列表 */
.review-card :deep(.el-card__body) {
  overflow-y: auto;
}

.review-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.review-item {
  padding: 8px 10px;
  background: #fafafa;
  border-radius: 6px;
  border-left: 3px solid #722ed1;
}

.review-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 4px;
}

.review-user {
  font-size: 12px;
  font-weight: 600;
  color: #303133;
}

.review-stars {
  display: flex;
  gap: 1px;
}

.star {
  font-size: 12px;
  color: #d9d9d9;
}

.star-active {
  color: #fadb14;
}

.review-content {
  font-size: 12px;
  color: #606266;
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.review-time {
  font-size: 11px;
  color: #c0c4cc;
  margin-top: 3px;
}

.review-reply {
  font-size: 11px;
  color: #909399;
  margin-top: 4px;
  padding: 4px 6px;
  background: #f0f0f0;
  border-radius: 3px;
}

.reply-label {
  color: #722ed1;
  font-weight: 500;
}
</style>
