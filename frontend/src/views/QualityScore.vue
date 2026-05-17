<template>
  <div>
    <h2 style="margin-bottom: 20px">质检评分</h2>
    
    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="8">
        <el-card shadow="hover" :body-style="{ padding: '15px' }">
          <div style="text-align: center">
            <div style="font-size: 24px; color: #e6a23c; font-weight: bold">{{ processingCount }}</div>
            <div style="color: #909399; margin-top: 5px">
              <el-icon><Lock /></el-icon> 待评分(已锁定)
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" :body-style="{ padding: '15px' }">
          <div style="text-align: center">
            <div style="font-size: 24px; color: #67c23a; font-weight: bold">{{ completedCount }}</div>
            <div style="color: #909399; margin-top: 5px">
              <el-icon><CircleCheck /></el-icon> 已完成
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" :body-style="{ padding: '15px' }">
          <div style="text-align: center">
            <div style="font-size: 24px; color: #409eff; font-weight: bold">{{ totalCount }}</div>
            <div style="color: #909399; margin-top: 5px">
              <el-icon><Document /></el-icon> 任务总数
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-alert
      title="待评分任务 - 可立即评分（已锁定，仅当前质检员可操作）"
      type="warning"
      :closable="false"
      style="margin-bottom: 15px"
    >
      <span>以下是您已领取的质检任务，点击"去评分"按钮即可开始质检评分。任务已锁定，其他质检员无法操作。</span>
    </el-alert>
    
    <el-table :data="processingTasks" border style="margin-bottom: 30px">
      <el-table-column prop="session.customerServiceName" label="客服" width="120" />
      <el-table-column prop="session.customerName" label="客户" width="120" />
      <el-table-column prop="inspectorName" label="质检员" width="120">
        <template #default="{ row }">
          <el-tag type="info">{{ row.inspectorName }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{ row }">
          <el-tag type="warning" effect="dark">
            <el-icon style="margin-right: 5px"><Lock /></el-icon>
            待评分
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="session.duration" label="通话时长" width="100" />
      <el-table-column prop="claimTime" label="领取时间" width="180">
        <template #default="{ row }">
          {{ formatTime(row.claimTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="openScoreDialog(row)">
            <el-icon style="margin-right: 3px"><Edit /></el-icon>
            去评分
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="processingTasks.length === 0" description="暂无待评分任务，请前往任务池领取任务" style="margin-bottom: 30px">
      <el-button type="primary" @click="$router.push('/task-pool')">去任务池领取</el-button>
    </el-empty>

    <el-divider content-position="left">
      <span style="font-weight: bold; color: #67c23a">已完成的质检任务</span>
    </el-divider>
    
    <el-table :data="completedTasks" border>
      <el-table-column prop="session.customerServiceName" label="客服" width="120" />
      <el-table-column prop="session.customerName" label="客户" width="120" />
      <el-table-column prop="inspectorName" label="质检员" width="120" />
      <el-table-column prop="score" label="评分" width="100">
        <template #default="{ row }">
          <el-tag :type="row.score < 60 ? 'danger' : 'success'" effect="dark">
            {{ row.score }}分
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="feedback" label="评价" show-overflow-tooltip />
      <el-table-column prop="status" label="整改状态" width="120">
        <template #default="{ row }">
          <el-tag v-if="row.score < 60" type="danger">
            <el-icon style="margin-right: 3px"><Warning /></el-icon>
            需整改
          </el-tag>
          <el-tag v-else type="success">
            <el-icon style="margin-right: 3px"><CircleCheck /></el-icon>
            合格
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="completeTime" label="完成时间" width="180">
        <template #default="{ row }">
          {{ formatTime(row.completeTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button type="info" size="small" @click="viewDetail(row)">
            查看详情
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="completedTasks.length === 0" description="暂无已完成的任务" />

    <el-dialog v-model="scoreDialogVisible" title="质检评分" width="500px">
      <el-form :model="scoreForm" label-width="80px">
        <el-form-item label="评分">
          <el-slider v-model="scoreForm.score" :min="0" :max="100" />
          <span style="margin-left: 10px">
            <el-tag :type="scoreForm.score < 60 ? 'danger' : 'success'" effect="dark">
              {{ scoreForm.score }}分
            </el-tag>
            <span v-if="scoreForm.score < 60" style="color: #f56c6c; margin-left: 10px">
              ⚠️ 低于60分将自动生成整改任务
            </span>
          </span>
        </el-form-item>
        <el-form-item label="评价">
          <el-input v-model="scoreForm.feedback" type="textarea" :rows="4" placeholder="请输入质检评价" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="scoreDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitScore">提交评分</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="rectificationDialogVisible" title="整改任务已自动生成" width="600px">
      <el-alert
        title="质检评分不合格，系统已自动创建整改任务"
        type="error"
        :closable="false"
        style="margin-bottom: 20px"
      />
      <el-descriptions :column="1" border>
        <el-descriptions-item label="客服姓名">
          {{ lastRectification?.customerServiceName }}
        </el-descriptions-item>
        <el-descriptions-item label="质检评分">
          <el-tag type="danger" effect="dark">{{ currentTask?.score }}分</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="评价内容">
          {{ currentTask?.feedback }}
        </el-descriptions-item>
        <el-descriptions-item label="任务状态">
          <el-tag type="warning">待提交整改说明</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="生成时间">
          {{ formatTime(new Date()) }}
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="rectificationDialogVisible = false">知道了</el-button>
        <el-button type="primary" @click="goToRectification">前往整改管理</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Lock, CircleCheck, Document, Edit, Warning } from '@element-plus/icons-vue'

const router = useRouter()
const tasks = ref([])
const scoreDialogVisible = ref(false)
const rectificationDialogVisible = ref(false)
const currentTask = ref(null)
const lastRectification = ref(null)
const scoreForm = ref({
  score: 80,
  feedback: ''
})

const processingTasks = computed(() => tasks.value.filter(t => t.status === 'PROCESSING'))
const completedTasks = computed(() => tasks.value.filter(t => t.status === 'COMPLETED'))
const processingCount = computed(() => processingTasks.value.length)
const completedCount = computed(() => completedTasks.value.length)
const totalCount = computed(() => tasks.value.length)

const fetchTasks = async () => {
  const res = await axios.get('http://localhost:8003/api/tasks')
  tasks.value = res.data.filter(t => t.status !== 'PENDING')
}

const openScoreDialog = (task) => {
  currentTask.value = task
  scoreForm.value = { score: 80, feedback: '' }
  scoreDialogVisible.value = true
}

const submitScore = async () => {
  try {
    const isLowScore = scoreForm.value.score < 60
    let confirmMessage = `确定提交评分吗？\n客服：${currentTask.value.session.customerServiceName}\n客户：${currentTask.value.session.customerName}\n评分：${scoreForm.value.score}分\n\n`
    
    if (isLowScore) {
      confirmMessage += `⚠️ 警告：评分低于60分，提交后系统将自动生成整改任务！`
    } else {
      confirmMessage += `提交后任务状态将更新为已完成。`
    }
    
    await ElMessageBox.confirm(confirmMessage, '评分确认', {
      confirmButtonText: '确认提交',
      cancelButtonText: '取消',
      type: isLowScore ? 'warning' : 'info',
    })
    
    await axios.post(`http://localhost:8003/api/tasks/${currentTask.value.id}/complete`, scoreForm.value)
    
    scoreDialogVisible.value = false
    fetchTasks()
    
    if (isLowScore) {
      const rectRes = await axios.get('http://localhost:8003/api/rectifications')
      const rectifications = rectRes.data
      lastRectification.value = rectifications.find(
        r => r.sessionId === currentTask.value.sessionId && r.status === 'PENDING_SUBMIT'
      )
      rectificationDialogVisible.value = true
    } else {
      ElMessage({
        message: '评分提交成功！任务已完成，评分合格无需整改。',
        type: 'success',
        duration: 3000,
        showClose: true
      })
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('评分提交失败，请重试')
    }
  }
}

const viewDetail = (task) => {
  ElMessageBox.alert(
    `客服：${task.session.customerServiceName}\n客户：${task.session.customerName}\n质检员：${task.inspectorName}\n评分：${task.score}分\n评价：${task.feedback}`,
    '质检详情',
    {
      confirmButtonText: '确定',
      type: 'info'
    }
  )
}

const goToRectification = () => {
  rectificationDialogVisible.value = false
  router.push('/rectification')
}

const formatTime = (time) => {
  if (!time) return ''
  if (time instanceof Date) {
    return time.toISOString().replace('T', ' ').substring(0, 19)
  }
  return time.replace('T', ' ').substring(0, 19)
}

onMounted(fetchTasks)
</script>
