<template>
  <div class="stats-page">
    <!-- 统计概览 -->
    <div class="stats-overview">
      <el-card shadow="never" class="stat-card">
        <div class="stat-content">
          <div class="stat-icon" style="background: #ecf5ff; color: #409eff">
            <el-icon :size="28"><Timer /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ formatTime(stats.totalMinutes || 0) }}</div>
            <div class="stat-label">总学习时长</div>
          </div>
        </div>
      </el-card>
      <el-card shadow="never" class="stat-card">
        <div class="stat-content">
          <div class="stat-icon" style="background: #f0f9eb; color: #67c23a">
            <el-icon :size="28"><Calendar /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalDays || 0 }}</div>
            <div class="stat-label">学习天数</div>
          </div>
        </div>
      </el-card>
      <el-card shadow="never" class="stat-card">
        <div class="stat-content">
          <div class="stat-icon" style="background: #fdf6ec; color: #e6a23c">
            <el-icon :size="28"><Checked /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalSessions || 0 }}</div>
            <div class="stat-label">签到次数</div>
          </div>
        </div>
      </el-card>
      <el-card shadow="never" class="stat-card">
        <div class="stat-content">
          <div class="stat-icon" style="background: #fef0f0; color: #f56c6c">
            <el-icon :size="28"><TrendCharts /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ formatTime(stats.avgMinutesPerDay || 0) }}</div>
            <div class="stat-label">日均学习</div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 图表区域 -->
    <div class="charts-row">
      <el-card shadow="never" class="chart-card">
        <template #header>
          <div class="chart-header">
            <span>每日学习时长</span>
            <el-select v-model="queryDays" size="small" style="width: 100px" @change="loadStats">
              <el-option :value="7" label="近7天" />
              <el-option :value="14" label="近14天" />
              <el-option :value="30" label="近30天" />
            </el-select>
          </div>
        </template>
        <div ref="dailyChartRef" class="chart-container"></div>
      </el-card>

      <el-card shadow="never" class="chart-card">
        <template #header>
          <span>常去自习室</span>
        </template>
        <div ref="roomChartRef" class="chart-container"></div>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue'
import { getStudyStats } from '@/api/checkin'
import * as echarts from 'echarts'

const stats = ref<any>({})
const queryDays = ref(30)
const dailyChartRef = ref<HTMLElement>()
const roomChartRef = ref<HTMLElement>()

let dailyChart: echarts.ECharts | null = null
let roomChart: echarts.ECharts | null = null

onMounted(async () => {
  await loadStats()
})

const loadStats = async () => {
  try {
    const res: any = await getStudyStats(queryDays.value)
    stats.value = res.data || {}
    await nextTick()
    renderDailyChart()
    renderRoomChart()
  } catch (e) {
    console.error('加载统计数据失败', e)
  }
}

const renderDailyChart = () => {
  if (!dailyChartRef.value) return
  if (dailyChart) dailyChart.dispose()
  dailyChart = echarts.init(dailyChartRef.value)

  const dailyStats = stats.value.dailyStats || []
  const dates = dailyStats.map((d: any) => d.study_date).reverse()
  const minutes = dailyStats.map((d: any) => d.total_minutes || 0).reverse()

  dailyChart.setOption({
    tooltip: {
      trigger: 'axis',
      formatter: (params: any) => {
        const data = params[0]
        return `${data.name}<br/>学习时长: ${formatTime(data.value)}`
      }
    },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: dates,
      axisLabel: { fontSize: 11 }
    },
    yAxis: {
      type: 'value',
      name: '分钟',
      axisLabel: { fontSize: 11 }
    },
    series: [{
      data: minutes,
      type: 'bar',
      itemStyle: {
        borderRadius: [4, 4, 0, 0],
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#409EFF' },
          { offset: 1, color: '#79bbff' }
        ])
      }
    }]
  })
}

const renderRoomChart = () => {
  if (!roomChartRef.value) return
  if (roomChart) roomChart.dispose()
  roomChart = echarts.init(roomChartRef.value)

  const roomStats = stats.value.roomStats || []
  const data = roomStats.map((r: any) => ({
    name: `${r.building}-${r.room_name}`,
    value: r.total_minutes || 0
  }))

  roomChart.setOption({
    tooltip: {
      trigger: 'item',
      formatter: (params: any) => `${params.name}<br/>学习时长: ${formatTime(params.value)}`
    },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
      label: { show: true, fontSize: 12 },
      data: data
    }]
  })
}

const formatTime = (minutes: number) => {
  if (!minutes) return '0分钟'
  const hours = Math.floor(minutes / 60)
  const mins = minutes % 60
  if (hours > 0) return `${hours}h${mins > 0 ? mins + 'm' : ''}`
  return `${mins}分钟`
}
</script>

<style scoped>
.stats-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.stats-overview {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #303133;
}

.stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}

.charts-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-container {
  width: 100%;
  height: 350px;
}
</style>
