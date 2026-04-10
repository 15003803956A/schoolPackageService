<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useAdminStore } from '@/stores/adminStore'
import { useTaskStore } from '@/stores/taskStore'

const adminStore = useAdminStore()
const taskStore = useTaskStore()

const chartWidth = 860
const chartHeight = 300
const chartPadding = {
  top: 20,
  right: 22,
  bottom: 44,
  left: 28,
}
const chartPlotWidth = chartWidth - chartPadding.left - chartPadding.right
const chartPlotHeight = chartHeight - chartPadding.top - chartPadding.bottom
const chartBottom = chartHeight - chartPadding.bottom

type TrendPoint = {
  dateKey: string
  label: string
  value: number
}

function pad(value: number) {
  return value.toString().padStart(2, '0')
}

function toDateKey(value: string) {
  const date = new Date(value)

  if (Number.isNaN(date.getTime())) {
    return ''
  }

  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
}

function shiftDateKey(dateKey: string, offset: number) {
  const [year, month, day] = dateKey.split('-').map(Number)
  const date = new Date(year, month - 1, day)
  date.setDate(date.getDate() + offset)
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
}

function formatShortDate(dateKey: string) {
  const [, month, day] = dateKey.split('-')
  return `${month}/${day}`
}

const taskCards = computed(() => {
  const stats = adminStore.statistics

  return [
    {
      title: '任务总数',
      value: stats.totalTasks,
      summary: '平台中全部订单任务量',
      accent: 'mint' as const,
    },
    {
      title: '待接单',
      value: stats.openTasks,
      summary: '还未被同学接取的订单',
      accent: 'sky' as const,
    },
    {
      title: '进行中',
      value: stats.claimedTasks,
      summary: '已经接取但尚未完成的订单',
      accent: 'sand' as const,
    },
    {
      title: '已完成',
      value: stats.completedTasks,
      summary: '已经完成配送闭环的订单',
      accent: 'coral' as const,
    },
  ]
})

const userCards = computed(() => {
  const stats = adminStore.statistics

  return [
    {
      title: '用户总数',
      value: stats.totalUsers,
      summary: '平台注册用户数量',
      accent: 'mint' as const,
    },
    {
      title: '正常用户',
      value: stats.activeUsers,
      summary: '当前可以正常登录的平台账号',
      accent: 'sky' as const,
    },
    {
      title: '被封禁用户',
      value: stats.disabledUsers,
      summary: '被管理员停用的账号数量',
      accent: 'coral' as const,
    },
  ]
})

const orderSeries = computed<TrendPoint[]>(() => {
  const counts = new Map<string, number>()

  taskStore.sortedTasks.forEach((task) => {
    const key = toDateKey(task.createdAt)

    if (!key) {
      return
    }

    counts.set(key, (counts.get(key) ?? 0) + 1)
  })

  const sortedKeys = [...counts.keys()].sort()

  if (!sortedKeys.length) {
    return []
  }

  const series = sortedKeys.map((dateKey) => ({
    dateKey,
    label: formatShortDate(dateKey),
    value: counts.get(dateKey) ?? 0,
  }))

  if (series.length === 1) {
    const previousDay = shiftDateKey(series[0].dateKey, -1)
    return [
      {
        dateKey: previousDay,
        label: formatShortDate(previousDay),
        value: 0,
      },
      ...series,
    ]
  }

  return series
})

const maxOrderValue = computed(() => {
  return Math.max(...orderSeries.value.map((item) => item.value), 1)
})

const chartDots = computed(() => {
  const total = orderSeries.value.length

  return orderSeries.value.map((item, index) => {
    const x =
      total <= 1
        ? chartPadding.left + chartPlotWidth / 2
        : chartPadding.left + (index * chartPlotWidth) / (total - 1)
    const y = chartPadding.top + chartPlotHeight - (item.value / maxOrderValue.value) * chartPlotHeight

    return {
      ...item,
      x: Number(x.toFixed(2)),
      y: Number(y.toFixed(2)),
    }
  })
})

const chartGrid = computed(() => {
  return Array.from({ length: 5 }, (_, index) => {
    const ratio = index / 4
    const y = chartPadding.top + chartPlotHeight * ratio
    const value = Math.round((maxOrderValue.value * (4 - index)) / 4)

    return {
      y: Number(y.toFixed(2)),
      value,
    }
  })
})

const linePath = computed(() => {
  return chartDots.value
    .map((point, index) => `${index === 0 ? 'M' : 'L'} ${point.x} ${point.y}`)
    .join(' ')
})

const areaPath = computed(() => {
  if (!chartDots.value.length) {
    return ''
  }

  const [firstPoint] = chartDots.value
  const lastPoint = chartDots.value[chartDots.value.length - 1]
  const body = chartDots.value.map((point) => `L ${point.x} ${point.y}`).join(' ')

  return `M ${firstPoint.x} ${chartBottom} ${body} L ${lastPoint.x} ${chartBottom} Z`
})

const peakPoint = computed(() => {
  return orderSeries.value.reduce<TrendPoint | null>((best, item) => {
    if (!best || item.value > best.value) {
      return item
    }

    return best
  }, null)
})

const averageOrders = computed(() => {
  if (!orderSeries.value.length) {
    return '0.0'
  }

  const total = orderSeries.value.reduce((sum, item) => sum + item.value, 0)
  return (total / orderSeries.value.length).toFixed(1)
})

onMounted(() => {
  void Promise.all([
    adminStore.fetchStatistics(),
    adminStore.fetchUsers(),
    taskStore.fetchTasks(),
  ])
})
</script>

<template>
  <div class="page-stack">
    <section class="overview-grid">
      <article class="surface-card overview-panel">
        <div class="section-title">
          <div>
            <h3>任务概览</h3>
            <p>当前平台订单状态</p>
          </div>
        </div>

        <div class="compact-metrics task">
          <div v-for="item in taskCards" :key="item.title" :class="['compact-card', item.accent]">
            <span>{{ item.title }}</span>
            <strong>{{ item.value }}</strong>
          </div>
        </div>
      </article>

      <article class="surface-card overview-panel">
        <div class="section-title">
          <div>
            <h3>用户概览</h3>
            <p>平台账号状态汇总</p>
          </div>
        </div>

        <div class="compact-metrics user">
          <div v-for="item in userCards" :key="item.title" :class="['compact-card', item.accent]">
            <span>{{ item.title }}</span>
            <strong>{{ item.value }}</strong>
          </div>
        </div>
      </article>
    </section>

    <article class="surface-card panel trend-panel">
      <div class="section-title">
        <div>
          <h3>每日订单量变化</h3>
          <p>按任务发布时间统计每日新增订单量。</p>
        </div>
      </div>

      <div class="trend-summary">
        <div class="summary-pill">
          <span>统计日期</span>
          <strong>{{ orderSeries.length }} 天</strong>
        </div>
        <div class="summary-pill">
          <span>日均订单</span>
          <strong>{{ averageOrders }}</strong>
        </div>
        <div class="summary-pill">
          <span>峰值日期</span>
          <strong>{{ peakPoint ? peakPoint.dateKey : '暂无' }}</strong>
        </div>
      </div>

      <div v-if="chartDots.length" class="chart-shell">
        <svg class="trend-chart" :viewBox="`0 0 ${chartWidth} ${chartHeight}`" aria-label="每日订单量折线图">
          <defs>
            <linearGradient id="orderTrendFill" x1="0" y1="0" x2="0" y2="1">
              <stop offset="0%" stop-color="rgba(95, 182, 167, 0.34)" />
              <stop offset="100%" stop-color="rgba(95, 182, 167, 0.04)" />
            </linearGradient>
          </defs>

          <g v-for="item in chartGrid" :key="item.y">
            <line
              :x1="chartPadding.left"
              :y1="item.y"
              :x2="chartWidth - chartPadding.right"
              :y2="item.y"
              class="grid-line"
            />
            <text :x="4" :y="item.y + 4" class="grid-label">{{ item.value }}</text>
          </g>

          <path v-if="areaPath" :d="areaPath" fill="url(#orderTrendFill)" />
          <path v-if="linePath" :d="linePath" class="trend-line" />

          <g v-for="point in chartDots" :key="point.dateKey">
            <circle :cx="point.x" :cy="point.y" r="5.5" class="trend-dot" />
            <text :x="point.x" :y="point.y - 12" class="dot-value">{{ point.value }}</text>
            <text :x="point.x" :y="chartHeight - 14" class="date-label">{{ point.label }}</text>
          </g>
        </svg>
      </div>

      <el-empty v-else description="暂无任务数据" />
    </article>
  </div>
</template>

<style scoped>
.overview-grid {
  display: grid;
  grid-template-columns: 1.4fr 1fr;
  gap: 16px;
}

.overview-panel {
  padding: 18px 20px;
}

.compact-metrics {
  display: grid;
  gap: 12px;
}

.compact-metrics.task {
  grid-template-columns: repeat(4, minmax(0, 1fr));
}

.compact-metrics.user {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.compact-card {
  padding: 14px 16px;
  border-radius: 18px;
  border: 1px solid rgba(95, 182, 167, 0.14);
  box-shadow: 0 12px 24px rgba(78, 140, 127, 0.08);
}

.compact-card span {
  display: block;
  margin-bottom: 8px;
  color: var(--muted);
  font-size: 13px;
}

.compact-card strong {
  display: block;
  color: var(--ink);
  font-size: 28px;
  line-height: 1;
}

.compact-card.mint {
  background: linear-gradient(180deg, rgba(240, 255, 251, 0.94), rgba(229, 250, 244, 0.94));
}

.compact-card.sky {
  background: linear-gradient(180deg, rgba(242, 251, 255, 0.96), rgba(228, 245, 255, 0.92));
}

.compact-card.sand {
  background: linear-gradient(180deg, rgba(255, 250, 241, 0.96), rgba(255, 242, 217, 0.94));
}

.compact-card.coral {
  background: linear-gradient(180deg, rgba(255, 247, 243, 0.96), rgba(255, 233, 223, 0.92));
}

.panel {
  padding: 20px 22px;
}

.trend-panel {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.trend-summary {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

.summary-pill {
  padding: 14px 16px;
  border-radius: 18px;
  background: rgba(245, 255, 252, 0.92);
  border: 1px solid rgba(95, 182, 167, 0.14);
}

.summary-pill span {
  display: block;
  margin-bottom: 6px;
  color: var(--muted);
  font-size: 13px;
}

.summary-pill strong {
  color: var(--brand-deep);
  font-size: 24px;
}

.chart-shell {
  max-width: 820px;
  margin: 0 auto;
  padding: 0;
}

.trend-chart {
  display: block;
  width: 100%;
  height: 210px;
}

.grid-line {
  stroke: rgba(95, 182, 167, 0.14);
  stroke-width: 1;
}

.grid-label {
  fill: var(--muted);
  font-size: 12px;
}

.trend-line {
  fill: none;
  stroke: #49a996;
  stroke-width: 4;
  stroke-linecap: round;
  stroke-linejoin: round;
}

.trend-dot {
  fill: #ffffff;
  stroke: #49a996;
  stroke-width: 3;
}

.dot-value {
  fill: var(--brand-deep);
  font-size: 12px;
  font-weight: 700;
  text-anchor: middle;
}

.date-label {
  fill: var(--muted);
  font-size: 12px;
  text-anchor: middle;
}

@media (max-width: 900px) {
  .overview-grid {
    grid-template-columns: 1fr;
  }

  .compact-metrics.task,
  .compact-metrics.user,
  .trend-summary {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .overview-panel,
  .panel {
    padding: 20px;
  }

  .trend-chart {
    height: 190px;
  }
}
</style>
