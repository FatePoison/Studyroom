<template>
  <div class="recommend-page">
    <!-- 查询条件 -->
    <el-card shadow="never" class="filter-card">
      <el-form :inline="true" :model="queryForm" size="large">
        <el-form-item label="星期">
          <el-select v-model="queryForm.dayOfWeek" style="width: 120px">
            <el-option v-for="d in days" :key="d.value" :label="d.label" :value="d.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="节次">
          <el-select v-model="queryForm.section" style="width: 120px">
            <el-option v-for="s in 12" :key="s" :label="`第${s}节`" :value="s" />
          </el-select>
        </el-form-item>
        <el-form-item label="周次">
          <el-input-number v-model="queryForm.week" :min="1" :max="20" style="width: 120px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleRecommend" :loading="loading">
            <el-icon><MagicStick /></el-icon> 智能推荐
          </el-button>
          <el-button @click="handleSearch">
            <el-icon><Search /></el-icon> 查询空闲教室
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 天气信息卡片 -->
    <el-card v-if="weather.text" shadow="never" class="weather-card" :class="weatherCardClass">
      <div class="weather-content">
        <div class="weather-main">
          <span class="weather-icon">{{ getWeatherEmoji(weather.text) }}</span>
          <div class="weather-data">
            <div class="weather-top">
              <span class="weather-text">{{ weather.text }}</span>
              <span class="weather-temp">{{ weather.temp }}°C</span>
            </div>
            <div class="weather-bottom">
              体感 {{ weather.feelsLike || weather.temp }}°C | 湿度 {{ weather.humidity || '--' }}% | {{ weather.windDir || '' }} {{ weather.windScale || '' }}级
            </div>
          </div>
        </div>
        <div class="weather-advice" v-if="weatherAdvice">
          <el-icon><WarningFilled /></el-icon>
          <span>{{ weatherAdvice }}</span>
        </div>
        <el-tag v-if="weather.source" size="small" type="info" class="weather-source">
          {{ weather.source }}
        </el-tag>
      </div>
    </el-card>

    <!-- 偏好摘要 -->
    <div v-if="preferenceSummary && (recommendations.length > 0 || otherRooms.length > 0)" class="pref-summary">
      <el-icon><Filter /></el-icon>
      <span>当前偏好：{{ preferenceSummary }}</span>
      <router-link to="/profile" class="pref-link">修改偏好</router-link>
    </div>

    <!-- 符合偏好的推荐 -->
    <div v-if="recommendations.length > 0" class="result-section">
      <h3 class="section-title matched-title">
        <el-icon><MagicStick /></el-icon> 为你推荐 ({{ recommendations.length }}个符合偏好)
      </h3>
      <div class="room-grid">
        <room-card v-for="(room, index) in recommendations" :key="room.roomId"
                   :room="room" :index="index" :show-rank="true"
                   @check-in="handleCheckIn" @view-map="viewOnMap" />
      </div>
    </div>

    <!-- 无符合偏好时的提示 -->
    <el-alert v-if="searched && recommendations.length === 0 && otherRooms.length > 0"
              title="没有完全符合偏好的自习室" type="info" show-icon :closable="false"
              description="以下自习室部分不符合你的偏好设置（如超出步行距离、缺少某些设施），但仍然可用。"
              style="margin-bottom: 16px" />

    <!-- 分割线 -->
    <el-divider v-if="recommendations.length > 0 && otherRooms.length > 0" content-position="center">
      <span style="color: #909399; font-size: 13px">以下为其他可用自习室</span>
    </el-divider>

    <!-- 其他自习室 -->
    <div v-if="otherRooms.length > 0" class="result-section">
      <h3 class="section-title other-title">
        <el-icon><OfficeBuilding /></el-icon> 其他自习室 ({{ otherRooms.length }}个)
      </h3>
      <div class="room-grid">
        <room-card v-for="(room, index) in otherRooms" :key="room.roomId"
                   :room="room" :index="index" :show-rank="false"
                   @check-in="handleCheckIn" @view-map="viewOnMap" />
      </div>
    </div>

    <!-- 空闲教室列表 -->
    <div v-if="availableRooms.length > 0 && recommendations.length === 0" class="result-section">
      <h3 class="section-title">
        <el-icon><OfficeBuilding /></el-icon> 空闲教室 (共{{ availableRooms.length }}个)
      </h3>
      <el-table :data="availableRooms" stripe>
        <el-table-column prop="roomName" label="教室" width="100" />
        <el-table-column prop="building" label="建筑" width="120" />
        <el-table-column prop="campus" label="校区" width="100" />
        <el-table-column prop="floor" label="楼层" width="80" />
        <el-table-column prop="capacity" label="容量" width="80" />
        <el-table-column label="设施" width="200">
          <template #default="{ row }">
            <el-tag v-if="row.hasAc" size="small" type="info" style="margin: 2px">空调</el-tag>
            <el-tag v-if="row.hasPower" size="small" type="info" style="margin: 2px">插座</el-tag>
            <el-tag v-if="row.hasWifi" size="small" type="info" style="margin: 2px">WiFi</el-tag>
            <el-tag v-if="row.hasQuietZone" size="small" type="success" style="margin: 2px">安静区</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button type="primary" size="small" link @click="handleCheckIn(row.id)">签到</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 空状态 -->
    <el-empty v-if="searched && recommendations.length === 0 && otherRooms.length === 0 && availableRooms.length === 0"
              description="暂无空闲教室" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { recommendRooms, getAvailableRooms, type RoomRecommend, type StudyRoom } from '@/api/room'
import { checkIn } from '@/api/checkin'
import { getWeather } from '@/api/weather'
import { useRouter } from 'vue-router'
import RoomCard from '@/components/RoomCard.vue'

const router = useRouter()
const loading = ref(false)
const searched = ref(false)
const recommendations = ref<RoomRecommend[]>([])
const otherRooms = ref<RoomRecommend[]>([])
const availableRooms = ref<StudyRoom[]>([])
const weather = ref<any>({})
const weatherAdvice = ref('')
const isBadWeather = ref(false)
const preferenceSummary = ref('')

const days = [
  { label: '周一', value: 1 }, { label: '周二', value: 2 },
  { label: '周三', value: 3 }, { label: '周四', value: 4 },
  { label: '周五', value: 5 }, { label: '周六', value: 6 },
  { label: '周日', value: 7 }
]

const queryForm = reactive({
  dayOfWeek: new Date().getDay() === 0 ? 7 : new Date().getDay(),
  section: 1,
  week: 1,
  latitude: undefined as number | undefined,
  longitude: undefined as number | undefined
})

onMounted(() => {
  // 获取用户位置
  if (navigator.geolocation) {
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        queryForm.latitude = pos.coords.latitude
        queryForm.longitude = pos.coords.longitude
        loadWeather()
      },
      () => {
        console.log('无法获取位置，使用默认坐标')
        loadWeather()
      }
    )
  } else {
    loadWeather()
  }
})

const loadWeather = async () => {
  try {
    const lng = queryForm.longitude || 120.343
    const lat = queryForm.latitude || 30.310
    const res: any = await getWeather(lng, lat)
    weather.value = res.data || {}
  } catch (e) {
    console.error('获取天气失败', e)
  }
}

const handleRecommend = async () => {
  loading.value = true
  searched.value = true
  availableRooms.value = []
  try {
    const res: any = await recommendRooms(queryForm)
    const data = res.data || {}
    recommendations.value = data.rooms || []
    otherRooms.value = data.otherRooms || []
    preferenceSummary.value = data.preferenceSummary || ''
    // 更新天气信息
    if (data.weather) weather.value = data.weather
    if (data.weatherAdvice) weatherAdvice.value = data.weatherAdvice
    if (data.badWeather != null) isBadWeather.value = data.badWeather
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleSearch = async () => {
  loading.value = true
  searched.value = true
  recommendations.value = []
  otherRooms.value = []
  preferenceSummary.value = ''
  try {
    const res: any = await getAvailableRooms(queryForm)
    availableRooms.value = res.data || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleCheckIn = async (roomId: number) => {
  try {
    await checkIn(roomId)
    ElMessage.success('签到成功！')
  } catch (e) {
    // 错误已在拦截器中处理
  }
}

const viewOnMap = (room: RoomRecommend) => {
  router.push({ path: '/map', query: { roomId: room.roomId, lat: room.latitude, lng: room.longitude } })
}

const getScoreType = (score: number) => {
  if (score >= 80) return 'success'
  if (score >= 60) return 'warning'
  return 'danger'
}

const formatDistance = (distance: number) => {
  return distance >= 1000 ? `${(distance / 1000).toFixed(1)}km` : `${Math.round(distance)}m`
}

const getWeatherEmoji = (text: string) => {
  if (text?.includes('暴雨') || text?.includes('大雨')) return '⛈️'
  if (text?.includes('雷')) return '🌩️'
  if (text?.includes('雨')) return '🌧️'
  if (text?.includes('雪')) return '❄️'
  if (text?.includes('雾')) return '🌫️'
  if (text?.includes('阴')) return '☁️'
  if (text?.includes('云')) return '⛅'
  if (text?.includes('晴')) return '☀️'
  return '🌤️'
}

const weatherCardClass = computed(() => {
  const text = weather.value?.text || ''
  if (text.includes('雨') || text.includes('雪') || text.includes('雾')) return 'weather-bad'
  if (text.includes('阴') || text.includes('云')) return 'weather-cloudy'
  return 'weather-good'
})

const getBarColor = (score: number) => {
  if (score >= 80) return '#67C23A'
  if (score >= 60) return '#E6A23C'
  return '#F56C6C'
}
</script>

<style scoped>
.recommend-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* 天气卡片 */
.weather-card {
  color: white;
}

.weather-card :deep(.el-card__body) {
  padding: 16px 20px;
}

.weather-good {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.weather-cloudy {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.weather-bad {
  background: linear-gradient(135deg, #4b6cb7 0%, #182848 100%);
}

.weather-content {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.weather-main {
  display: flex;
  align-items: center;
  gap: 16px;
}

.weather-icon {
  font-size: 40px;
}

.weather-data {
  flex: 1;
}

.weather-top {
  display: flex;
  align-items: baseline;
  gap: 12px;
}

.weather-text {
  font-size: 20px;
  font-weight: 600;
}

.weather-temp {
  font-size: 28px;
  font-weight: 700;
}

.weather-bottom {
  font-size: 13px;
  opacity: 0.9;
  margin-top: 4px;
}

.weather-advice {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  background: rgba(255, 255, 255, 0.2);
  padding: 8px 12px;
  border-radius: 8px;
}

.weather-source {
  align-self: flex-end;
  opacity: 0.8;
}

/* 评分详情进度条 */
.score-details {
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px dashed #e4e7ed;
}

.score-bar-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.score-label {
  width: 32px;
  font-size: 12px;
  color: #909399;
  flex-shrink: 0;
}

.score-bar {
  flex: 1;
}

.score-val {
  width: 28px;
  font-size: 12px;
  color: #606266;
  text-align: right;
  flex-shrink: 0;
}

/* 天气影响说明 */
.weather-effect {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 8px;
  font-size: 12px;
  color: #e6a23c;
  background: #fdf6ec;
  padding: 4px 8px;
  border-radius: 4px;
}

.pref-summary {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  background: #f0f9eb;
  border-radius: 8px;
  font-size: 14px;
  color: #67c23a;
}

.pref-link {
  margin-left: auto;
  color: #409eff;
  text-decoration: none;
  font-size: 13px;
}

.pref-link:hover {
  text-decoration: underline;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  color: #303133;
  margin-bottom: 16px;
}

.matched-title {
  color: #409eff;
}

.other-title {
  color: #909399;
}

.room-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 16px;
}
</style>
