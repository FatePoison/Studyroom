<template>
  <div class="profile-page">
    <div class="profile-content">
      <!-- 个人信息 -->
      <el-card shadow="never" class="profile-card">
        <template #header>
          <div class="card-header">
            <span>个人信息</span>
            <el-button type="primary" size="small" @click="handleSaveProfile" :loading="savingProfile">
              保存修改
            </el-button>
          </div>
        </template>
        <el-form :model="profileForm" label-width="80px" size="large">
          <el-form-item label="用户名">
            <el-input v-model="profileForm.username" disabled />
          </el-form-item>
          <el-form-item label="真实姓名">
            <el-input v-model="profileForm.realName" placeholder="请输入真实姓名" />
          </el-form-item>
          <el-form-item label="学号">
            <el-input v-model="profileForm.studentId" placeholder="请输入学号" />
          </el-form-item>
          <el-form-item label="邮箱">
            <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
          </el-form-item>
          <el-form-item label="校区">
            <el-select v-model="profileForm.campus" placeholder="选择校区" style="width: 100%">
              <el-option label="下沙校区" value="下沙校区" />
              <el-option label="文华校区" value="文华校区" />
            </el-select>
          </el-form-item>
        </el-form>
      </el-card>

      <!-- 偏好设置 -->
      <el-card shadow="never" class="preference-card">
        <template #header>
          <div class="card-header">
            <span>自习偏好设置</span>
            <el-button type="primary" size="small" @click="handleSavePreference" :loading="savingPreference">
              保存偏好
            </el-button>
          </div>
        </template>
        <el-form :model="preferenceForm" label-width="120px" size="large">
          <el-form-item label="偏好安静环境">
            <el-switch v-model="preferenceForm.preferQuiet" />
          </el-form-item>
          <el-form-item label="需要空调">
            <el-switch v-model="preferenceForm.preferAc" />
          </el-form-item>
          <el-form-item label="需要插座">
            <el-switch v-model="preferenceForm.preferPower" />
          </el-form-item>
          <el-form-item label="最大步行距离">
            <el-slider v-model="preferenceForm.maxDistance" :min="200" :max="3000" :step="100"
                       :format-tooltip="(val: number) => `${val}米`" show-input />
          </el-form-item>
        </el-form>
      </el-card>

      <!-- 签到状态 -->
      <el-card shadow="never" class="checkin-card">
        <template #header>
          <span>当前签到状态</span>
        </template>
        <div v-if="currentCheckIn" class="checkin-info">
          <el-tag type="success" size="large">自习中</el-tag>
          <p>教室ID: {{ currentCheckIn.roomId }}</p>
          <p>签到时间: {{ currentCheckIn.checkInTime }}</p>
          <el-button type="warning" @click="handleCheckOut">签退</el-button>
        </div>
        <div v-else class="checkin-empty">
          <el-tag type="info" size="large">未签到</el-tag>
          <p>去"智能推荐"页面找一个自习室吧！</p>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getProfile, updateProfile, getPreference, updatePreference } from '@/api/user'
import { getCurrentCheckIn, checkOut } from '@/api/checkin'

const savingProfile = ref(false)
const savingPreference = ref(false)
const currentCheckIn = ref<any>(null)

const profileForm = reactive({
  username: '',
  realName: '',
  studentId: '',
  email: '',
  campus: ''
})

const preferenceForm = reactive({
  preferQuiet: true,
  preferAc: false,
  preferPower: true,
  maxDistance: 1000
})

onMounted(async () => {
  await Promise.all([loadProfile(), loadPreference(), loadCheckInStatus()])
})

const loadProfile = async () => {
  try {
    const res: any = await getProfile()
    Object.assign(profileForm, res.data)
  } catch (e) {
    console.error(e)
  }
}

const loadPreference = async () => {
  try {
    const res: any = await getPreference()
    Object.assign(preferenceForm, res.data)
  } catch (e) {
    console.error(e)
  }
}

const loadCheckInStatus = async () => {
  try {
    const res: any = await getCurrentCheckIn()
    currentCheckIn.value = res.data
  } catch (e) {
    console.error(e)
  }
}

const handleSaveProfile = async () => {
  savingProfile.value = true
  try {
    await updateProfile(profileForm)
    ElMessage.success('个人信息已更新')
  } catch (e) {
    // 错误已在拦截器中处理
  } finally {
    savingProfile.value = false
  }
}

const handleSavePreference = async () => {
  savingPreference.value = true
  try {
    await updatePreference(preferenceForm)
    ElMessage.success('偏好设置已更新')
  } catch (e) {
    // 错误已在拦截器中处理
  } finally {
    savingPreference.value = false
  }
}

const handleCheckOut = async () => {
  try {
    await checkOut()
    ElMessage.success('签退成功')
    currentCheckIn.value = null
  } catch (e) {
    // 错误已在拦截器中处理
  }
}
</script>

<style scoped>
.profile-page {
  max-width: 800px;
  margin: 0 auto;
}

.profile-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.checkin-info,
.checkin-empty {
  text-align: center;
  padding: 20px;
}

.checkin-info p,
.checkin-empty p {
  margin: 12px 0;
  color: #606266;
}
</style>
