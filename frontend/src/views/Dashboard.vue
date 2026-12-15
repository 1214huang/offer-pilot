<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { getStats } from '../api/apply'

const loading = ref(false)
const trendRef = ref()
const statusRef = ref()

// 看板统计数据：后端返回各状态数量、推进率、本周节奏和近 8 周趋势
const stats = ref({
  total: 0,
  submitted: 0,
  written: 0,
  interview: 0,
  offer: 0,
  rejected: 0,
  progressRate: 0,
  thisWeek: 0,
  weeklyGoal: 5,
  trend: []
})

let trendChart = null
let statusChart = null

// 右侧“进度概览”每一行的配置
const statusRows = [
  { key: 'submitted', label: '已投递', color: '#a1a1aa' },
  { key: 'written', label: '笔试', color: '#f59e0b' },
  { key: 'interview', label: '面试', color: '#3b82f6' },
  { key: 'offer', label: 'Offer', color: '#10b981' },
  { key: 'rejected', label: '已拒绝', color: '#ef4444' }
]

const weeklyGoal = computed(() => stats.value.weeklyGoal || 5)
const weekRemaining = computed(() => Math.max(0, weeklyGoal.value - stats.value.thisWeek))
const goalPercent = computed(() =>
  Math.min(100, Math.round((stats.value.thisWeek * 100) / weeklyGoal.value))
)
const goalSegments = computed(() =>
  Array.from({ length: weeklyGoal.value }, (_, index) => index < stats.value.thisWeek)
)
const trendTotal = computed(() =>
  (stats.value.trend || []).reduce((sum, point) => sum + point.count, 0)
)

// 本周提示跟着实际数量和目标走，不写空话
const goalNote = computed(() => {
  if (!stats.value.total) return '先记录第一条投递，本周目标就开始算。'
  if (weekRemaining.value > 0) return `还差 ${weekRemaining.value} 次，今天投一家也算推进。`
  return '本周目标完成，剩下时间用来跟进和复盘。'
})

// 漏斗按“当前状态”估算层级，不假装有完整的过程日志
const funnelRows = computed(() => {
  const total = stats.value.total || 0
  const active = stats.value.written + stats.value.interview + stats.value.offer
  const interview = stats.value.interview + stats.value.offer
  const offer = stats.value.offer
  const rows = [
    { label: '总投递', count: total, color: '#18181b', note: '全部记录' },
    { label: '有进展', count: active, color: '#71717a', note: '笔试 / 面试 / Offer' },
    { label: '到面试', count: interview, color: '#3b82f6', note: '面试 / Offer' },
    { label: '拿到 Offer', count: offer, color: '#10b981', note: '最终结果' }
  ]
  return rows.map((row) => {
    const percent = total ? Math.round((row.count * 100) / total) : 0
    return { ...row, percent, width: percent }
  })
})

// 拉统计数据，等 DOM 更新后再画图
async function load() {
  loading.value = true
  try {
    const data = await getStats()
    stats.value = {
      ...stats.value,
      ...data,
      trend: data.trend || []
    }
    await nextTick()
    renderTrend()
    renderStatus()
  } finally {
    loading.value = false
  }
}

// 近 8 周投递趋势：平滑折线 + 浅色面积
function renderTrend() {
  if (!trendRef.value) return
  if (!trendChart) {
    trendChart = echarts.init(trendRef.value)
  }
  const points = stats.value.trend || []

  trendChart.setOption({
    tooltip: {
      trigger: 'axis',
      valueFormatter: (value) => `${value} 次`
    },
    grid: { left: 12, right: 18, top: 30, bottom: 22, containLabel: true },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: points.map((point) => point.label),
      axisTick: { show: false },
      axisLine: { lineStyle: { color: '#e4e4e7' } },
      axisLabel: { color: '#71717a', fontSize: 11 }
    },
    yAxis: {
      type: 'value',
      minInterval: 1,
      axisLabel: { color: '#a1a1aa', fontSize: 11 },
      splitLine: { lineStyle: { color: '#f4f4f5' } }
    },
    series: [
      {
        name: '投递数',
        type: 'line',
        smooth: 0.42,
        symbol: 'circle',
        symbolSize: 7,
        data: points.map((point) => point.count),
        lineStyle: { width: 2.5, color: '#18181b' },
        itemStyle: { color: '#18181b', borderColor: '#fff', borderWidth: 2 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(24, 24, 27, 0.18)' },
            { offset: 1, color: 'rgba(24, 24, 27, 0)' }
          ])
        },
        label: {
          show: true,
          position: 'top',
          color: '#3f3f46',
          fontSize: 11,
          formatter: ({ value }) => (value > 0 ? value : '')
        }
      }
    ]
  })
}

// 当前状态分布柱状图
function renderStatus() {
  if (!statusRef.value) return
  if (!statusChart) {
    statusChart = echarts.init(statusRef.value)
  }

  statusChart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    grid: { left: 12, right: 14, top: 28, bottom: 20, containLabel: true },
    xAxis: {
      type: 'category',
      data: ['已投递', '笔试', '面试', 'Offer', '拒绝'],
      axisTick: { show: false },
      axisLine: { lineStyle: { color: '#e4e4e7' } },
      axisLabel: { color: '#71717a', fontSize: 12 }
    },
    yAxis: {
      type: 'value',
      minInterval: 1,
      axisLabel: { color: '#a1a1aa', fontSize: 11 },
      splitLine: { lineStyle: { color: '#f4f4f5' } }
    },
    series: [
      {
        type: 'bar',
        barWidth: 24,
        data: [
          { value: stats.value.submitted, itemStyle: { color: '#a1a1aa' } },
          { value: stats.value.written, itemStyle: { color: '#f59e0b' } },
          { value: stats.value.interview, itemStyle: { color: '#3b82f6' } },
          { value: stats.value.offer, itemStyle: { color: '#10b981' } },
          { value: stats.value.rejected, itemStyle: { color: '#ef4444' } }
        ],
        itemStyle: { borderRadius: [6, 6, 0, 0] },
        label: {
          show: true,
          position: 'top',
          color: '#18181b',
          fontSize: 12,
          fontWeight: 600
        }
      }
    ]
  })
}

// 浏览器窗口变化时让两个图表跟着缩放
function onResize() {
  trendChart?.resize()
  statusChart?.resize()
}

// 页面打开时加载数据并监听窗口大小
onMounted(() => {
  load()
  window.addEventListener('resize', onResize)
})

// 页面销毁时移除监听，避免内存泄漏
onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  trendChart?.dispose()
  statusChart?.dispose()
  trendChart = null
  statusChart = null
})
</script>

<template>
  <div v-loading="loading" class="page">
    <div class="page-header">
      <div>
        <span class="page-kicker">Workspace / 数据看板</span>
        <h1 class="page-title">数据看板</h1>
        <p class="page-sub">投递不是越多越好，要看节奏、进度和转化。</p>
      </div>
      <el-button plain @click="load">刷新数据</el-button>
    </div>

    <!-- 顶部四个关键指标 -->
    <div class="stat-grid">
      <div class="stat-card">
        <div class="stat-top">
          <span class="stat-label">总投递</span>
          <span class="stat-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <path d="M12 3 3 8l9 5 9-5-9-5Z" />
              <path d="m3 16 9 5 9-5" />
            </svg>
          </span>
        </div>
        <div class="stat-value">{{ stats.total }}</div>
        <div class="stat-note">本周 +{{ stats.thisWeek }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-top">
          <span class="stat-label">进入笔试 / 面试</span>
          <span class="stat-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <path d="M3 12h4l3-7 4 14 3-7h4" />
            </svg>
          </span>
        </div>
        <div class="stat-value">{{ stats.written + stats.interview }}</div>
        <div class="stat-note">有进展的机会</div>
      </div>
      <div class="stat-card">
        <div class="stat-top">
          <span class="stat-label">Offer</span>
          <span class="stat-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <circle cx="12" cy="8" r="4" />
              <path d="M8.5 12 7 21l5-3 5 3-1.5-9" />
            </svg>
          </span>
        </div>
        <div class="stat-value green">{{ stats.offer }}</div>
        <div class="stat-note">最终结果</div>
      </div>
      <div class="stat-card">
        <div class="stat-top">
          <span class="stat-label">推进率</span>
          <span class="stat-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <path d="m3 17 6-6 4 4 8-8" />
              <path d="M15 7h6v6" />
            </svg>
          </span>
        </div>
        <div class="stat-value">{{ stats.progressRate }}%</div>
        <div class="stat-note">笔试 + 面试 + Offer / 总投递</div>
      </div>
    </div>

    <!-- 本周节奏：暗色目标卡，做页面视觉锚点 -->
    <section class="card goal-card">
      <div class="goal-copy">
        <span class="eyebrow">Weekly rhythm</span>
        <h2>本周目标</h2>
        <p>{{ goalNote }}</p>
      </div>
      <div class="goal-count">
        <strong>{{ stats.thisWeek }}</strong>
        <span>/ {{ weeklyGoal }} 次投递</span>
      </div>
      <div class="goal-track">
        <div class="goal-segments" aria-hidden="true">
          <span v-for="(filled, index) in goalSegments" :key="index" :class="{ filled }"></span>
        </div>
        <div class="goal-meta">
          <span>完成 {{ goalPercent }}%</span>
          <span>近 8 周累计 {{ trendTotal }} 次</span>
        </div>
      </div>
    </section>

    <div class="dashboard-grid trend-grid">
      <!-- 近 8 周投递趋势 -->
      <section class="card chart-card">
        <div class="section-head">
          <h2>投递趋势</h2>
          <span>近 8 周 · 按周一归周</span>
        </div>
        <div ref="trendRef" class="chart"></div>
      </section>

      <!-- 当前状态的推进漏斗 -->
      <section class="card funnel-card">
        <div class="section-head">
          <h2>进度漏斗</h2>
          <span>按当前状态</span>
        </div>

        <template v-if="stats.total">
          <div class="funnel-list">
            <div v-for="row in funnelRows" :key="row.label" class="funnel-row">
              <div class="funnel-head">
                <span>{{ row.label }}</span>
                <strong>{{ row.count }}</strong>
              </div>
              <div class="funnel-track">
                <span :style="{ width: `${row.width}%`, background: row.color }"></span>
              </div>
              <div class="funnel-note">{{ row.note }} · {{ row.percent }}%</div>
            </div>
          </div>
          <div class="funnel-foot">按当前状态估算推进层级，不代表每轮面试都经过上一阶段。</div>
        </template>
        <div v-else class="empty-note">有投递记录后，这里会显示从投递到 Offer 的推进漏斗。</div>
      </section>
    </div>

    <div class="dashboard-grid">
      <!-- 左侧：当前状态分布 -->
      <section class="card chart-card">
        <div class="section-head">
          <h2>状态分布</h2>
          <span>按当前投递状态统计</span>
        </div>
        <div ref="statusRef" class="chart status-chart"></div>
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
.goal-card {
  display: flex;
  align-items: center;
  gap: 28px;
  margin-top: 18px;
  padding: 22px 24px;
  border-color: #18181b;
  background: #18181b;
  color: #fafafa;
}

.goal-copy {
  min-width: 220px;
}

.goal-copy .eyebrow {
  color: #71717a;
  font-size: 10px;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}

.goal-copy h2 {
  margin: 5px 0 0;
  font-size: 18px;
  font-weight: 600;
  letter-spacing: -0.03em;
}

.goal-copy p {
  margin: 5px 0 0;
  color: #a1a1aa;
  font-size: 12px;
  line-height: 1.5;
}

.goal-count {
  display: flex;
  align-items: baseline;
  gap: 6px;
  flex: 0 0 auto;
  white-space: nowrap;
}

.goal-count strong {
  font-size: 38px;
  line-height: 1;
  letter-spacing: -0.06em;
}

.goal-count span {
  color: #a1a1aa;
  font-size: 12px;
}

.goal-track {
  flex: 1;
  min-width: 180px;
}

.goal-segments {
  display: flex;
  gap: 8px;
}

.goal-segments span {
  flex: 1;
  height: 9px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.14);
  transition: background var(--motion-base) linear;
}

.goal-segments span.filled {
  background: #fafafa;
}

.goal-meta {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  margin-top: 9px;
  color: #71717a;
  font-size: 11px;
}

.dashboard-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.45fr) minmax(280px, 0.55fr);
  gap: 18px;
  margin-top: 18px;
  align-items: stretch;
}

.trend-grid {
  grid-template-columns: minmax(0, 1.38fr) minmax(300px, 0.62fr);
}

.side-card {
  display: flex;
  flex-direction: column;
}

.side-card .tip {
  margin-top: auto;
}

.section-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 16px;
}

.section-head h2 {
  margin: 0;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: -0.02em;
}

.section-head span {
  color: var(--muted);
  font-size: 12px;
}

.chart {
  width: 100%;
  height: 310px;
}

.status-chart {
  height: 270px;
}

.funnel-list {
  display: grid;
  gap: 15px;
}

.funnel-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 6px;
  font-size: 12.5px;
}

.funnel-head span {
  color: #52525b;
}

.funnel-head strong {
  font-size: 16px;
  letter-spacing: -0.03em;
}

.funnel-track {
  height: 8px;
  border-radius: 999px;
  background: #f4f4f5;
  overflow: hidden;
}

.funnel-track span {
  display: block;
  height: 100%;
  min-width: 3px;
  border-radius: inherit;
  transition: width var(--motion-stage) linear;
}

.funnel-note {
  margin-top: 5px;
  color: var(--muted);
  font-size: 11px;
}

.funnel-foot {
  margin-top: 16px;
  padding-top: 12px;
  border-top: 1px solid var(--line);
  color: #a1a1aa;
  font-size: 11px;
  line-height: 1.55;
}

.empty-note {
  padding: 40px 8px;
  color: var(--muted);
  font-size: 12px;
  line-height: 1.7;
  text-align: center;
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
  padding: 13px 14px;
  border-radius: 10px;
  background: #f4f4f5;
  border: 1px solid var(--line);
  color: #52525b;
  font-size: 12px;
  line-height: 1.6;
}

.green {
  color: #059669;
}

@media (max-width: 980px) {
  .goal-card {
    align-items: flex-start;
    flex-wrap: wrap;
    gap: 16px 24px;
  }

  .goal-track {
    flex-basis: 100%;
  }

  .dashboard-grid,
  .trend-grid {
    grid-template-columns: 1fr;
  }

  .chart {
    height: 280px;
  }
}

@media (max-width: 640px) {
  .goal-card {
    padding: 20px;
  }

  .goal-count strong {
    font-size: 32px;
  }
}
</style>
