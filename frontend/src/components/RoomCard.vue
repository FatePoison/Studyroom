<template>
  <el-card shadow="hover" class="room-card" :class="{ 'top-recommend': showRank && index < 3 }">
    <div class="room-header">
      <div class="room-rank" v-if="showRank && index < 3">TOP{{ index + 1 }}</div>
      <h4>{{ room.building }} - {{ room.roomName }}</h4>
      <el-tag :type="getScoreType(room.score)" size="small">
        {{ room.score }}分
      </el-tag>
    </div>
    <div class="room-info">
      <div class="info-row">
        <span><el-icon><Location /></el-icon> {{ room.campus }} {{ room.floor }}楼</span>
        <span v-if="room.distance"><el-icon><Position /></el-icon> {{ formatDistance(room.distance) }}</span>
      </div>
      <div class="info-row">
        <span>容量: {{ room.capacity }}人</span>
        <span>占用率: {{ (room.occupancyRate * 100).toFixed(0) }}%</span>
      </div>
      <div class="facility-tags">
        <el-tag v-if="room.hasAc" size="small" type="info">空调</el-tag>
        <el-tag v-if="room.hasPower" size="small" type="info">插座</el-tag>
        <el-tag v-if="room.hasWifi" size="small" type="info">WiFi</el-tag>
        <el-tag v-if="room.hasQuietZone" size="small" type="success">安静区</el-tag>
      </div>
      <!-- 评分详情 -->
      <div class="score-details" v-if="room.distanceScore != null">
        <div class="score-bar-row">
          <span class="score-label">距离</span>
          <el-progress :percentage="Math.max(0, room.distanceScore)" :stroke-width="8" :show-text="false"
                       :color="getBarColor(room.distanceScore)" class="score-bar" />
          <span class="score-val">{{ room.distanceScore }}</span>
        </div>
        <div class="score-bar-row">
          <span class="score-label">设施</span>
          <el-progress :percentage="room.facilityScore" :stroke-width="8" :show-text="false"
                       :color="getBarColor(room.facilityScore)" class="score-bar" />
          <span class="score-val">{{ room.facilityScore }}</span>
        </div>
        <div class="score-bar-row">
          <span class="score-label">空闲</span>
          <el-progress :percentage="room.occupancyScore" :stroke-width="8" :show-text="false"
                       :color="getBarColor(room.occupancyScore)" class="score-bar" />
          <span class="score-val">{{ room.occupancyScore }}</span>
        </div>
        <div class="score-bar-row">
          <span class="score-label">人气</span>
          <el-progress :percentage="room.timeScore || 0" :stroke-width="8" :show-text="false"
                       :color="getBarColor(room.timeScore || 0)" class="score-bar" />
          <span class="score-val">{{ room.timeScore || 0 }}</span>
        </div>
      </div>
      <!-- 天气影响 -->
      <div class="weather-effect" v-if="room.weatherEffect && room.weatherEffect !== '天气适宜'">
        <el-icon><Cloudy /></el-icon>
        <span>{{ room.weatherEffect }}</span>
      </div>
    </div>
    <div class="room-actions">
      <el-button type="primary" size="small" @click="$emit('checkIn', room.roomId)">
        签到自习
      </el-button>
      <el-button size="small" @click="$emit('viewMap', room)">
        查看地图
      </el-button>
    </div>
  </el-card>
</template>

<script setup lang="ts">
defineProps<{
  room: any
  index: number
  showRank: boolean
}>()

defineEmits(['checkIn', 'viewMap'])

const getScoreType = (score: number) => {
  if (score >= 80) return 'success'
  if (score >= 60) return 'warning'
  return 'danger'
}

const formatDistance = (distance: number) => {
  return distance >= 1000 ? `${(distance / 1000).toFixed(1)}km` : `${Math.round(distance)}m`
}

const getBarColor = (score: number) => {
  if (score >= 80) return '#67C23A'
  if (score >= 60) return '#E6A23C'
  return '#F56C6C'
}
</script>

<style scoped>
.room-card {
  transition: transform 0.2s;
}
.room-card:hover {
  transform: translateY(-4px);
}
.top-recommend {
  border-left: 4px solid #409eff;
}
.room-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}
.room-rank {
  background: linear-gradient(135deg, #f093fb, #f5576c);
  color: white;
  padding: 2px 8px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}
.room-header h4 {
  flex: 1;
  margin: 0;
  font-size: 16px;
}
.room-info {
  margin-bottom: 12px;
}
.info-row {
  display: flex;
  justify-content: space-between;
  color: #606266;
  font-size: 13px;
  margin-bottom: 6px;
}
.facility-tags {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
  margin-top: 8px;
}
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
.room-actions {
  display: flex;
  gap: 8px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}
</style>
