<template>
  <div class="schedule-page">
    <!-- 操作栏 -->
    <el-card class="toolbar-card" shadow="never">
      <div class="toolbar">
        <div class="toolbar-left">
          <el-select v-model="currentWeek" placeholder="选择周次" style="width: 140px" @change="loadCourses">
            <el-option v-for="w in 18" :key="w" :label="`第${w}周`" :value="w" />
          </el-select>
        </div>
        <div class="toolbar-right">
          <el-button type="primary" @click="showAddDialog">
            <el-icon><Plus /></el-icon> 添加课程
          </el-button>
          <el-button @click="showImportDialog = true">
            <el-icon><Upload /></el-icon> 导入课程
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 课表网格 -->
    <el-card class="schedule-card" shadow="never">
      <div class="schedule-grid">
        <!-- 表头 - 星期 -->
        <div class="grid-header">
          <div class="time-col header-cell">节次</div>
          <div v-for="day in days" :key="day.value" class="day-col header-cell"
               :class="{ 'today': day.value === todayOfWeek }">
            {{ day.label }}
          </div>
        </div>

        <!-- 课程网格 - 使用相对定位容器 + 绝对定位课程块实现合并 -->
        <div class="grid-body">
          <!-- 底层：空白格子（用于点击添加） -->
          <div v-for="section in 12" :key="section" class="grid-row">
            <div class="time-col section-cell">
              <span class="section-num">{{ section }}</span>
              <span class="section-time">{{ sectionTimes[section - 1] }}</span>
            </div>
            <div v-for="day in days" :key="day.value" class="day-col course-cell"
                 @click="handleCellClick(day.value, section)">
            </div>
          </div>

          <!-- 上层：课程色块（绝对定位，跨行合并） -->
          <div v-for="course in currentWeekCourses" :key="course.id || `${course.dayOfWeek}-${course.startSection}`"
               class="course-block-merged"
               :style="getCourseBlockStyle(course)"
               @click="editCourse(course)">
            <div class="course-name">{{ course.courseName }}</div>
            <div class="course-location">{{ course.location }}</div>
            <div class="course-teacher">{{ course.teacher }}</div>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 添加/编辑课程对话框 -->
    <el-dialog v-model="showDialog" :title="editingCourse ? '编辑课程' : '添加课程'" width="500px">
      <el-form ref="courseFormRef" :model="courseForm" :rules="courseRules" label-width="80px">
        <el-form-item label="课程名称" prop="courseName">
          <el-input v-model="courseForm.courseName" placeholder="如：高等数学" />
        </el-form-item>
        <el-form-item label="授课教师" prop="teacher">
          <el-input v-model="courseForm.teacher" placeholder="如：王教授" />
        </el-form-item>
        <el-form-item label="上课地点" prop="location">
          <el-input v-model="courseForm.location" placeholder="如：A101" />
        </el-form-item>
        <el-form-item label="星期" prop="dayOfWeek">
          <el-select v-model="courseForm.dayOfWeek" placeholder="选择星期" style="width: 100%">
            <el-option v-for="day in days" :key="day.value" :label="day.label" :value="day.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="节次">
          <el-col :span="11">
            <el-form-item prop="startSection">
              <el-select v-model="courseForm.startSection" placeholder="开始节次" style="width: 100%">
                <el-option v-for="s in 12" :key="s" :label="`第${s}节`" :value="s" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="2" style="text-align: center">-</el-col>
          <el-col :span="11">
            <el-form-item prop="endSection">
              <el-select v-model="courseForm.endSection" placeholder="结束节次" style="width: 100%">
                <el-option v-for="s in 12" :key="s" :label="`第${s}节`" :value="s" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-form-item>
        <el-form-item label="周次">
          <el-col :span="11">
            <el-input-number v-model="courseForm.startWeek" :min="1" :max="20" style="width: 100%" />
          </el-col>
          <el-col :span="2" style="text-align: center">-</el-col>
          <el-col :span="11">
            <el-input-number v-model="courseForm.endWeek" :min="1" :max="20" style="width: 100%" />
          </el-col>
        </el-form-item>
        <el-form-item label="颜色">
          <el-color-picker v-model="courseForm.color" :predefine="predefineColors" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button v-if="editingCourse" type="danger" @click="handleDelete">删除</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <!-- 导入课程对话框 -->
    <el-dialog v-model="showImportDialog" title="导入课程" width="600px">
      <el-alert title="请按JSON格式粘贴课程数据" type="info" :closable="false" show-icon style="margin-bottom: 16px" />
      <el-input v-model="importData" type="textarea" :rows="10"
                placeholder='[{"courseName":"高等数学","teacher":"王教授","location":"A101","dayOfWeek":1,"startSection":1,"endSection":2,"startWeek":1,"endWeek":16}]' />
      <template #footer>
        <el-button @click="showImportDialog = false">取消</el-button>
        <el-button type="primary" @click="handleImport">导入</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance } from 'element-plus'
import { getCourses, addCourse, updateCourse, deleteCourse, importCourses, type Course } from '@/api/course'

const courses = ref<Course[]>([])
const currentWeek = ref(1)
const showDialog = ref(false)
const showImportDialog = ref(false)
const editingCourse = ref<Course | null>(null)
const courseFormRef = ref<FormInstance>()
const saving = ref(false)
const importData = ref('')

const days = [
  { label: '周一', value: 1 },
  { label: '周二', value: 2 },
  { label: '周三', value: 3 },
  { label: '周四', value: 4 },
  { label: '周五', value: 5 },
  { label: '周六', value: 6 },
  { label: '周日', value: 7 }
]

const sectionTimes = [
  '08:00', '08:50', '09:50', '10:40',
  '14:00', '14:50', '15:50', '16:40',
  '19:00', '19:50', '20:40', '21:30'
]

const predefineColors = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399',
  '#8B5CF6', '#EC4899', '#14B8A6', '#F97316', '#6366F1']

const todayOfWeek = computed(() => {
  const day = new Date().getDay()
  return day === 0 ? 7 : day
})

// 当前周的课程（过滤周次）
const currentWeekCourses = computed(() => {
  return courses.value.filter(c =>
    (c.startWeek || 1) <= currentWeek.value &&
    (c.endWeek || 18) >= currentWeek.value
  )
})

// 每行高度（与 CSS 中 .grid-row min-height 一致）
const ROW_HEIGHT = 60

// 计算课程色块的绝对定位样式
const getCourseBlockStyle = (course: Course) => {
  const startSection = course.startSection!
  const endSection = course.endSection!
  const dayIndex = course.dayOfWeek! - 1 // 0-based
  const span = endSection - startSection + 1

  // top: 从第几行开始（0-based）
  const top = (startSection - 1) * ROW_HEIGHT
  // height: 跨几行
  const height = span * ROW_HEIGHT
  // left: 时间列宽70px + dayIndex * 每列宽度
  // 每列宽度 = (100% - 70px) / 7，用 calc 实现
  const left = `calc(70px + ${dayIndex} * ((100% - 70px) / 7))`
  const width = `calc((100% - 70px) / 7)`

  return {
    position: 'absolute' as const,
    top: `${top}px`,
    left,
    width,
    height: `${height}px`,
    backgroundColor: course.color || '#409EFF',
    padding: '4px 6px',
    zIndex: 2,
  }
}

const courseForm = reactive<Course>({
  courseName: '',
  teacher: '',
  location: '',
  dayOfWeek: 1,
  startSection: 1,
  endSection: 2,
  startWeek: 1,
  endWeek: 18,
  color: '#409EFF'
})

const courseRules = {
  courseName: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  dayOfWeek: [{ required: true, message: '请选择星期', trigger: 'change' }],
  startSection: [{ required: true, message: '请选择开始节次', trigger: 'change' }],
  endSection: [{ required: true, message: '请选择结束节次', trigger: 'change' }]
}

onMounted(() => {
  loadCourses()
})

const loadCourses = async () => {
  try {
    const res: any = await getCourses()
    courses.value = res.data || []
  } catch (e) {
    console.error('加载课程失败', e)
  }
}

const getCourse = (day: number, section: number): Course | undefined => {
  return courses.value.find(c =>
    c.dayOfWeek === day &&
    c.startSection! <= section &&
    c.endSection! >= section &&
    (c.startWeek || 1) <= currentWeek.value &&
    (c.endWeek || 18) >= currentWeek.value
  )
}

const isCourseStart = (day: number, section: number): boolean => {
  const course = getCourse(day, section)
  return course?.startSection === section
}

const showAddDialog = () => {
  editingCourse.value = null
  Object.assign(courseForm, {
    courseName: '', teacher: '', location: '',
    dayOfWeek: 1, startSection: 1, endSection: 2,
    startWeek: 1, endWeek: 18, color: '#409EFF'
  })
  showDialog.value = true
}

const handleCellClick = (day: number, section: number) => {
  if (!getCourse(day, section)) {
    editingCourse.value = null
    Object.assign(courseForm, {
      courseName: '', teacher: '', location: '',
      dayOfWeek: day, startSection: section, endSection: section,
      startWeek: 1, endWeek: 18, color: '#409EFF'
    })
    showDialog.value = true
  }
}

const editCourse = (course: Course) => {
  editingCourse.value = course
  Object.assign(courseForm, { ...course })
  showDialog.value = true
}

const handleSave = async () => {
  const valid = await courseFormRef.value?.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    if (editingCourse.value?.id) {
      await updateCourse(editingCourse.value.id, courseForm)
      ElMessage.success('更新成功')
    } else {
      await addCourse(courseForm)
      ElMessage.success('添加成功')
    }
    showDialog.value = false
    loadCourses()
  } catch (e) {
    // 错误已在拦截器中处理
  } finally {
    saving.value = false
  }
}

const handleDelete = async () => {
  if (!editingCourse.value?.id) return
  await ElMessageBox.confirm('确定删除这门课程吗？', '提示', { type: 'warning' })
  try {
    await deleteCourse(editingCourse.value.id)
    ElMessage.success('删除成功')
    showDialog.value = false
    loadCourses()
  } catch (e) {
    // 错误已在拦截器中处理
  }
}

const handleImport = async () => {
  try {
    const data = JSON.parse(importData.value)
    await importCourses(data)
    ElMessage.success('导入成功')
    showImportDialog.value = false
    importData.value = ''
    loadCourses()
  } catch (e) {
    ElMessage.error('数据格式错误，请检查JSON格式')
  }
}
</script>

<style scoped>
.schedule-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.schedule-grid {
  overflow-x: auto;
}

.grid-header {
  display: flex;
  border-bottom: 2px solid #e4e7ed;
}

.header-cell {
  padding: 12px 8px;
  text-align: center;
  font-weight: 600;
  color: #303133;
  font-size: 14px;
}

.header-cell.today {
  color: #409eff;
  background-color: #ecf5ff;
  border-radius: 8px;
}

.time-col {
  width: 70px;
  min-width: 70px;
  flex-shrink: 0;
}

.day-col {
  flex: 1;
  min-width: 100px;
}

.grid-body {
  position: relative;
}

.grid-row {
  display: flex;
  height: 60px;
  min-height: 60px;
  border-bottom: 1px solid #f0f0f0;
}

.section-cell {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 4px;
}

.section-num {
  font-weight: 600;
  color: #606266;
  font-size: 14px;
}

.section-time {
  font-size: 11px;
  color: #909399;
}

.course-cell {
  padding: 2px;
  cursor: pointer;
  position: relative;
}

.course-cell:hover {
  background-color: #f5f7fa;
}

/* 合并后的课程色块 */
.course-block-merged {
  border-radius: 8px;
  color: white;
  cursor: pointer;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  justify-content: center;
  box-sizing: border-box;
  margin: 2px;
  transition: box-shadow 0.2s;
}

.course-block-merged:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
  z-index: 10 !important;
}

.course-name {
  font-size: 13px;
  font-weight: 600;
  line-height: 1.3;
  margin-bottom: 2px;
}

.course-location,
.course-teacher {
  font-size: 11px;
  opacity: 0.9;
}
</style>
