<script setup>
import { nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { getStats } from '../api/apply'

const loading = ref(false)
const chartRef = ref()
// 看板统计数据
const stats = ref({
  total: 0,
  submitted: 0,
  written: 0,
  interview: 0,
  offer: 0,
  rejected: 0,
  progressRate: 0
})

let chart = null

// 右侧“进度概览”每一行的配置
const statusRows = [
  { key: 'submitted', label: '已投递', color: '#64748b' },
  { key: 'written', label: '笔试', color: '#d97706' },
  { key: 'interview', label: '面试', color: '#2563eb' },
  { key: 'offer', label: 'Offer', color: '#16a34a' },
  { key: 'rejected', label: '已拒绝', color: '#dc2626' }
]

// 拉统计数据，等 DOM 更新后再画图
async function load() {
  loading.value = true
  try {
    stats.value = await getStats()
    await nextTick()
    renderChart()
  } finally {
    loading.value = false
  }
}

// 用 ECharts 画状态分布柱状图
function renderChart() {
  if (!chartRef.value) return
  if (!chart) {
    chart = echarts.init(chartRef.value)
  }

  chart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    grid: { left: 24, right: 18, top: 20, bottom: 28, containLabel: true },
    xAxis: {
      type: 'category',
      data: ['已投递', '笔试', '面试', 'Offer', '拒绝'],
      axisTick: { show: false },
      axisLine: { lineStyle: { color: '#e2e8f0' } },
      axisLabel: { color: '#64748b', fontSize: 12 }
    },
    yAxis: {
      type: 'value',
      minInterval: 1,
      axisLabel: { color: '#94a3b8', fontSize: 11 },
      splitLine: { lineStyle: { color: '#f1f5f9' } }
    },
    series: [
      {
        type: 'bar',
        barWidth: 30,
        data: [
          { value: stats.value.submitted, itemStyle: { color: '#64748b' } },
          { value: stats.value.written, itemStyle: { color: '#d97706' } },
          { value: stats.value.interview, itemStyle: { color: '#2563eb' } },
          { value: stats.value.offer, itemStyle: { color: '#16a34a' } },
          { value: stats.value.rejected, itemStyle: { color: '#dc2626' } }
        ],
        itemStyle: { borderRadius: [7, 7, 0, 0] },
        label: {
          show: true,
          position: 'top',
          color: '#0f172a',
          fontSize: 12
        }
      }
    ]
  })
}

// 浏览器窗口变化时让图表跟着缩放
function onResize() {
  chart?.resize()
}

// 页面打开时加载数据并监听窗口大小
onMounted(() => {
  load()
  window.addEventListener('resize', onResize)
})

// 页面销毁时移除监听，避免内存泄漏
onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  chart?.dispose()
  chart = null
})
</script>

<template>
  <div v-loading="loading" class="page">
    <div class="page-header">
      <div>
        <h1 class="page-title">数据看板</h1>
        <p class="page-sub">投递不是越多越好，要看进度和转化。</p>
      </div>
      <el-button plain @click="load">刷新数据</el-button>
    </div>

    <!-- 顶部四个关键指标 -->
    <div class="stat-grid">
      <div class="stat-card">
        <div class="stat-label">总投递</div>
        <div class="stat-value">{{ stats.total }}</div>
        <div class="stat-note">所有记录</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">进入笔试 / 面试</div>
        <div class="stat-value">{{ stats.written + stats.interview }}</div>
        <div class="stat-note">有进展的机会</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">Offer</div>
        <div class="stat-value green">{{ stats.offer }}</div>
        <div class="stat-note">最终结果</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">推进率</div>
        <div class="stat-value">{{ stats.progressRate }}%</div>
        <div class="stat-note">笔试 + 面试 + Offer / 总数</div>
      </div>
    </div>

    <div class="dashboard-grid">
      <!-- 左侧：ECharts 柱状图 -->
      <section class="card chart-card">
        <div class="section-head">
          <h2>状态分布</h2>
          <span>按当前投递状态统计</span>
        </div>
        <div ref="chartRef" class="chart"></div>
      </section>

      <!-- 右侧：状态明细和推进率 -->
      <section class="card side-card">
        <div class="section-head">
          <h2>进度概览</h2>
          <span>实时</span>
        </div>

        <div class="status-list">
          <div v-for="item in statusRows" :key="item.key" class="status-row">
            <span class="status-dot" :style="{ background: item.color }"></span>
            <span class="status-name">{{ item.label }}</span>
            <strong>{{ stats[item.key] }}</strong>
          </div>
        </div>

        <div class="progress-box">
          <div class="progress-head">
            <span>整体推进率</span>
            <strong>{{ stats.progressRate }}%</strong>
          </div>
          <el-progress
            :percentage="stats.progressRate"
            :show-text="false"
            :stroke-width="8"
            color="#2563eb"
          />
        </div>

        <div class="tip">
          {{ stats.total === 0 ? '先添加一条投递记录，看板就会动起来。' : stats.progressRate >= 50 ? '推进率不错，继续保持节奏。' : '投递有了，接下来重点优化简历和技能匹配。' }}
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.dashboard-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.45fr) minmax(280px, 0.55fr);
  gap: 18px;
  margin-top: 18px;
}

.section-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
}

.section-head h2 {
  margin: 0;
  font-size: 16px;
  letter-spacing: -0.02em;
}

.section-head span {
  color: var(--muted);
  font-size: 12px;
}

.chart {
  width: 100%;
  height: 340px;
}

.status-list {
  display: grid;
  gap: 2px;
}

.status-row {
  display: grid;
  grid-template-columns: 10px 1fr 40px;
  align-items: center;
  gap: 10px;
  padding: 13px 0;
  border-top: 1px solid var(--line);
}

.status-row:first-child {
  border-top: 0;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.status-name {
  color: var(--muted);
  font-size: 13px;
}

.status-row strong {
  text-align: right;
  font-size: 15px;
}

.progress-box {
  margin-top: 18px;
  padding-top: 18px;
  border-top: 1px solid var(--line);
}

.progress-head {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  font-size: 13px;
}

.progress-head span {
  color: var(--muted);
}

.tip {
  margin-top: 18px;
  padding: 14px;
  border-radius: 12px;
  background: #eff6ff;
  color: #1d4ed8;
  font-size: 12px;
  line-height: 1.6;
}

.green {
  color: #16a34a;
}

@media (max-width: 980px) {
  .dashboard-grid {
    grid-template-columns: 1fr;
  }

  .chart {
    height: 280px;
  }
}
</style>
