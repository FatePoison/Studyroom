<template>
  <div class="map-page">
    <el-card shadow="never" class="map-toolbar">
      <div class="toolbar-content">
        <el-select v-model="selectedCampus" placeholder="选择校区" style="width: 150px" @change="filterRooms">
          <el-option label="全部校区" value="" />
          <el-option label="下沙校区" value="下沙校区" />
          <el-option label="文华校区" value="文华校区" />
        </el-select>
        <el-button type="primary" size="small" @click="locateMe" :loading="locating">
          <el-icon><Aim /></el-icon> 定位我的位置
        </el-button>
        <el-tag v-if="userLocation" type="success" size="small">
          已定位 ({{ userLocation.lng.toFixed(4) }}, {{ userLocation.lat.toFixed(4) }})
        </el-tag>
        <el-tag type="info">共 {{ filteredRooms.length }} 个自习室</el-tag>
      </div>
    </el-card>

    <div class="map-content">
      <!-- 地图容器 -->
      <el-card shadow="never" class="map-container-card">
        <div id="amap-container" class="map-container"></div>
      </el-card>

      <!-- 自习室列表 -->
      <el-card shadow="never" class="room-list-card">
        <template #header>
          <span>自习室列表</span>
        </template>
        <div class="room-list">
          <div v-for="room in filteredRooms" :key="room.id" class="room-item"
               :class="{ active: selectedRoom?.id === room.id }"
               @click="selectRoom(room)">
            <div class="room-item-header">
              <strong>{{ room.roomName }}</strong>
              <el-tag :type="room.status === 1 ? 'success' : 'danger'" size="small">
                {{ room.status === 1 ? '可用' : '不可用' }}
              </el-tag>
            </div>
            <div class="room-item-info">
              {{ room.building }} · {{ room.campus }} · {{ room.floor }}楼
            </div>
            <div class="room-item-tags">
              <el-tag v-if="room.hasAc" size="small" type="info">空调</el-tag>
              <el-tag v-if="room.hasPower" size="small" type="info">插座</el-tag>
              <el-tag v-if="room.hasWifi" size="small" type="info">WiFi</el-tag>
              <el-tag v-if="room.hasQuietZone" size="small" type="success">安静</el-tag>
            </div>
            <div class="room-item-distance" v-if="userLocation && room.latitude && room.longitude">
              距你 {{ calcDistance(userLocation.lat, userLocation.lng, room.latitude, room.longitude) }}
            </div>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getAllRooms, type StudyRoom } from '@/api/room'

const route = useRoute()
const rooms = ref<StudyRoom[]>([])
const selectedCampus = ref('')
const selectedRoom = ref<StudyRoom | null>(null)
const locating = ref(false)
const userLocation = ref<{ lng: number; lat: number } | null>(null)

// 地图实例（保存引用）
let mapInstance: any = null
let AMapRef: any = null
let userMarker: any = null
const roomMarkers: any[] = []

const filteredRooms = computed(() => {
  if (!selectedCampus.value) return rooms.value
  return rooms.value.filter(r => r.campus === selectedCampus.value)
})

onMounted(async () => {
  await loadRooms()
  await initMap()

  // 如果URL带了roomId参数，自动选中
  const roomId = route.query.roomId
  if (roomId) {
    const room = rooms.value.find(r => r.id === Number(roomId))
    if (room) selectRoom(room)
  }
})

const loadRooms = async () => {
  try {
    const res: any = await getAllRooms()
    rooms.value = res.data || []
  } catch (e) {
    console.error('加载自习室列表失败', e)
  }
}

const filterRooms = () => {
  selectedRoom.value = null
}

const selectRoom = (room: StudyRoom) => {
  selectedRoom.value = room
  // 地图移动到该教室位置
  if (mapInstance && room.latitude && room.longitude) {
    mapInstance.setZoomAndCenter(17, [room.longitude, room.latitude])

    // 打开信息窗口
    if (AMapRef) {
      const infoWindow = new AMapRef.InfoWindow({
        content: `<div style="padding:8px;min-width:150px">
          <h4 style="margin:0 0 6px">${room.building} - ${room.roomName}</h4>
          <p style="margin:2px 0;font-size:13px;color:#666">${room.campus} ${room.floor}楼 · 容量${room.capacity}人</p>
          <p style="margin:2px 0;font-size:12px;color:#999">
            ${room.hasAc ? '✅空调 ' : ''}${room.hasPower ? '✅插座 ' : ''}${room.hasWifi ? '✅WiFi ' : ''}${room.hasQuietZone ? '✅安静 ' : ''}
          </p>
        </div>`,
        offset: new AMapRef.Pixel(0, -30)
      })
      infoWindow.open(mapInstance, [room.longitude, room.latitude])
    }
  }
}

/** 初始化高德地图 */
const initMap = async () => {
  try {
    const AMapLoader = await import('@amap/amap-jsapi-loader')
    AMapRef = await AMapLoader.default.load({
      key: 'c003038f4a2ceaf96375c7837b33be0a',
      version: '2.0',
      plugins: ['AMap.Geolocation', 'AMap.Scale', 'AMap.ToolBar', 'AMap.CitySearch']
    })

    mapInstance = new AMapRef.Map('amap-container', {
      zoom: 16,
      center: [120.343, 30.310], // 浙江财经大学下沙校区
      mapStyle: 'amap://styles/normal'
    })

    // 添加地图控件
    mapInstance.addControl(new AMapRef.Scale())
    mapInstance.addControl(new AMapRef.ToolBar({ position: 'RT' }))

    // 添加自习室标记点
    addRoomMarkers()

    // 自动定位
    locateMe()

  } catch (e) {
    console.error('地图加载失败', e)
    ElMessage.warning('地图加载失败，请检查网络或 API Key 配置')
  }
}

/** 添加自习室标记点 */
const addRoomMarkers = () => {
  if (!mapInstance || !AMapRef) return

  rooms.value.forEach(room => {
    if (room.latitude && room.longitude) {
      const marker = new AMapRef.Marker({
        position: [room.longitude, room.latitude],
        title: `${room.building} - ${room.roomName}`,
        label: {
          content: room.roomName,
          direction: 'top',
          offset: new AMapRef.Pixel(0, -5)
        }
      })

      marker.on('click', () => selectRoom(room))
      mapInstance.add(marker)
      roomMarkers.push(marker)
    }
  })
}

/** 精确定位当前位置 */
const locateMe = async () => {
  if (!mapInstance || !AMapRef) {
    ElMessage.warning('地图尚未加载完成，请稍后再试')
    return
  }

  locating.value = true

  // 方案1：使用高德 Geolocation 插件（需要先 addControl）
  try {
    const geolocation = new AMapRef.Geolocation({
      enableHighAccuracy: true,
      timeout: 10000,
      convert: true,
      needAddress: true,
      extensions: 'all'
    })

    mapInstance.addControl(geolocation)

    geolocation.getCurrentPosition((status: string, result: any) => {
      if (status === 'complete' && result.position) {
        locating.value = false
        handleLocationSuccess(result.position.lng, result.position.lat, result.formattedAddress)
      } else {
        console.warn('高德定位失败，尝试浏览器定位:', result)
        // 方案2：回退到浏览器原生定位
        fallbackBrowserLocation()
      }
    })
  } catch (e) {
    console.warn('Geolocation插件异常，尝试浏览器定位:', e)
    fallbackBrowserLocation()
  }
}

/** 回退：使用浏览器原生定位 */
const fallbackBrowserLocation = () => {
  if (!navigator.geolocation) {
    locating.value = false
    ElMessage.warning('您的浏览器不支持定位功能')
    return
  }

  navigator.geolocation.getCurrentPosition(
    (pos) => {
      locating.value = false
      // 浏览器返回 WGS-84 坐标，需要转换为 GCJ-02
      const lng = pos.coords.longitude
      const lat = pos.coords.latitude

      if (AMapRef && AMapRef.LngLat) {
        // 使用高德坐标转换
        const lnglat = new AMapRef.LngLat(lng, lat)
        handleLocationSuccess(lnglat.lng, lnglat.lat, '')
      } else {
        // 直接使用（可能有少量偏差）
        handleLocationSuccess(lng, lat, '')
      }
    },
    (err) => {
      locating.value = false
      console.error('浏览器定位失败:', err)
      if (err.code === 1) {
        ElMessage.warning('定位权限被拒绝，请在浏览器设置中允许获取位置')
      } else if (err.code === 2) {
        ElMessage.warning('无法获取位置信息，请检查网络')
      } else {
        ElMessage.warning('定位超时，请重试')
      }
    },
    { enableHighAccuracy: true, timeout: 10000, maximumAge: 0 }
  )
}

/** 定位成功后的统一处理 */
const handleLocationSuccess = (lng: number, lat: number, address: string) => {
  userLocation.value = { lng, lat }

  // 添加/更新用户位置标记
  if (userMarker) {
    mapInstance.remove(userMarker)
  }

  userMarker = new AMapRef.Marker({
    position: [lng, lat],
    content: `<div style="background:#409EFF;color:white;padding:4px 10px;border-radius:20px;font-size:12px;font-weight:bold;white-space:nowrap;box-shadow:0 2px 8px rgba(64,158,255,0.4)">我的位置</div>`,
    offset: new AMapRef.Pixel(-35, -15),
    zIndex: 200
  })
  mapInstance.add(userMarker)

  // 移动地图到当前位置
  mapInstance.setZoomAndCenter(16, [lng, lat])

  ElMessage.success(address ? `定位成功：${address}` : `定位成功 (${lng.toFixed(4)}, ${lat.toFixed(4)})`)
}

/** 计算两点距离并格式化 */
const calcDistance = (lat1: number, lng1: number, lat2: number, lng2: number): string => {
  const R = 6371000
  const dLat = (lat2 - lat1) * Math.PI / 180
  const dLng = (lng2 - lng1) * Math.PI / 180
  const a = Math.sin(dLat / 2) ** 2 +
    Math.cos(lat1 * Math.PI / 180) * Math.cos(lat2 * Math.PI / 180) *
    Math.sin(dLng / 2) ** 2
  const d = R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
  return d >= 1000 ? `${(d / 1000).toFixed(1)}km` : `${Math.round(d)}m`
}
</script>

<style scoped>
.map-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
  height: calc(100vh - 140px);
}

.toolbar-content {
  display: flex;
  align-items: center;
  gap: 12px;
}

.map-content {
  display: flex;
  gap: 16px;
  flex: 1;
  min-height: 0;
}

.map-container-card {
  flex: 1;
}

.map-container {
  width: 100%;
  height: 500px;
  border-radius: 8px;
}

.room-list-card {
  width: 320px;
  flex-shrink: 0;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.room-list {
  overflow-y: auto;
  max-height: 500px;
}

.room-item {
  padding: 12px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background 0.2s;
}

.room-item:hover {
  background: #f5f7fa;
}

.room-item.active {
  background: #ecf5ff;
  border-left: 3px solid #409eff;
}

.room-item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.room-item-info {
  font-size: 12px;
  color: #909399;
  margin-bottom: 6px;
}

.room-item-tags {
  display: flex;
  gap: 4px;
  flex-wrap: wrap;
}

.room-item-distance {
  margin-top: 6px;
  font-size: 12px;
  color: #409eff;
  font-weight: 500;
}
</style>
