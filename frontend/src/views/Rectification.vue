<template>
  <div>
    <h2 style="margin-bottom: 20px">整改管理</h2>
    
    <el-alert
      title="未完成整改任务提醒记录"
      type="warning"
      :closable="false"
      style="margin-bottom: 20px"
    >
      <template #default>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>系统每小时自动检查未完成整改任务并发送提醒。点击下方按钮可手动触发提醒。</span>
          <el-button type="warning" size="small" @click="triggerReminder">
            <el-icon style="margin-right: 3px"><Bell /></el-icon>
            手动触发提醒
          </el-button>
        </div>
      </template>
    </el-alert>

    <el-card style="margin-bottom: 20px">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span style="font-weight: bold">
            <el-icon style="margin-right: 5px; color: #e6a23c"><Notification /></el-icon>
            提醒记录
          </span>
          <el-tag type="info">{{ notifications.length }} 条记录</el-tag>
        </div>
      </template>
      <el-timeline v-if="notifications.length > 0">
        <el-timeline-item
          v-for="item in notifications"
          :key="item.id"
          :timestamp="formatTime(item.createTime)"
          placement="top"
          :type="getNotificationType(item.type)"
          :color="getNotificationColor(item.type)"
        >
          <div style="font-weight: bold; margin-bottom: 5px">
            {{ item.userName }}
            <el-tag size="small" style="margin-left: 10px">{{ item.type }}</el-tag>
          </div>
          <div style="color: #606266">{{ item.content }}</div>
        </el-timeline-item>
      </el-timeline>
      <el-empty v-else description="暂无提醒记录" :image-size="100" />
    </el-card>
    
    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="6">
        <el-card shadow="hover" :body-style="{ padding: '15px' }">
          <div style="text-align: center">
            <div style="font-size: 24px; color: #e6a23c; font-weight: bold">{{ pendingSubmitCount }}</div>
            <div style="color: #909399; margin-top: 5px">
              <el-icon><Document /></el-icon> 待提交整改
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" :body-style="{ padding: '15px' }">
          <div style="text-align: center">
            <div style="font-size: 24px; color: #409eff; font-weight: bold">{{ pendingReviewCount }}</div>
            <div style="color: #909399; margin-top: 5px">
              <el-icon><User /></el-icon> 待主管复核
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" :body-style="{ padding: '15px' }">
          <div style="text-align: center">
            <div style="font-size: 24px; color: #67c23a; font-weight: bold">{{ completedCount }}</div>
            <div style="color: #909399; margin-top: 5px">
              <el-icon><CircleCheck /></el-icon> 已完成
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" :body-style="{ padding: '15px' }">
          <div style="text-align: center">
            <div style="font-size: 24px; color: #f56c6c; font-weight: bold">{{ rejectedCount }}</div>
            <div style="color: #909399; margin-top: 5px">
              <el-icon><Close /></el-icon> 已驳回
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-alert
      title="客服待提交 - 请客服人员提交整改说明"
      type="warning"
      :closable="false"
      style="margin-bottom: 15px"
    />
    <el-table :data="pendingSubmitList" border style="margin-bottom: 30px">
      <el-table-column prop="customerServiceName" label="客服" width="120" />
      <el-table-column prop="status" label="状态" width="140">
        <template #default="{ row }">
          <el-tag v-if="row.reviewResult === 'REJECTED'" type="danger" effect="dark">
            <el-icon style="margin-right: 3px"><Refresh /></el-icon>
            已驳回,重提
          </el-tag>
          <el-tag v-else type="warning">待提交</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="任务创建时间" width="180">
        <template #default="{ row }">
          {{ formatTime(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="备注" width="200">
        <template #default="{ row }">
          <span v-if="row.reviewResult === 'REJECTED'" style="color: #f56c6c">
            ⚠️ 主管复核不通过，请重新提交
          </span>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="openSubmitDialog(row)">
            <el-icon style="margin-right: 3px"><Edit /></el-icon>
            {{ row.reviewResult === 'REJECTED' ? '重新提交' : '提交整改' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="pendingSubmitList.length === 0" description="暂无待提交的整改任务" style="margin-bottom: 30px" />

    <el-divider content-position="left">
      <span style="font-weight: bold; color: #409eff">主管复核节点 - 待复核任务</span>
    </el-divider>
    <el-alert
      title="待主管复核 - 客服已提交整改说明，请主管进行复核审批"
      type="info"
      :closable="false"
      style="margin-bottom: 15px"
    />
    <el-table :data="pendingReviewList" border style="margin-bottom: 30px">
      <el-table-column prop="customerServiceName" label="客服" width="120" />
      <el-table-column prop="explanation" label="整改说明" show-overflow-tooltip />
      <el-table-column prop="submitTime" label="提交时间" width="180">
        <template #default="{ row }">
          {{ formatTime(row.submitTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{ row }">
          <el-tag type="info" effect="dark">
            <el-icon style="margin-right: 3px"><Clock /></el-icon>
            待复核
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="当前节点" width="150">
        <template #default="{ row }">
          <el-steps :active="1" direction="vertical" :space="30" finish-status="success">
            <el-step title="客服提交" status="process" />
            <el-step title="主管复核" status="wait" />
          </el-steps>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button type="warning" size="small" @click="openReviewDialog(row)">
            <el-icon style="margin-right: 3px"><Check /></el-icon>
            复核审批
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="pendingReviewList.length === 0" description="暂无待复核的整改任务" style="margin-bottom: 30px" />

    <el-divider content-position="left">
      <span style="font-weight: bold; color: #67c23a">已完成的整改流程</span>
    </el-divider>
    <el-table :data="completedList" border>
      <el-table-column prop="customerServiceName" label="客服" width="120" />
      <el-table-column prop="explanation" label="整改说明" show-overflow-tooltip />
      <el-table-column prop="reviewerName" label="复核人" width="100" />
      <el-table-column prop="reviewResult" label="复核结果" width="100">
        <template #default="{ row }">
          <el-tag :type="row.reviewResult === 'PASSED' ? 'success' : 'danger'" effect="dark">
            {{ row.reviewResult === 'PASSED' ? '通过' : '驳回' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="reviewTime" label="复核时间" width="180">
        <template #default="{ row }">
          {{ formatTime(row.reviewTime) }}
        </template>
      </el-table-column>
      <el-table-column label="流程进度" width="200">
        <template #default="{ row }">
          <el-steps :active="2" direction="horizontal" :space="50" finish-status="success" size="small">
            <el-step title="客服提交" />
            <el-step title="主管复核" />
          </el-steps>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button type="info" size="small" @click="viewDetail(row)">
            查看详情
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="completedList.length === 0" description="暂无已完成的整改任务" />

    <el-dialog v-model="submitDialogVisible" title="客服提交整改说明" width="550px">
      <el-alert
        title="请认真填写整改说明，提交后将流转至主管复核节点"
        type="info"
        :closable="false"
        style="margin-bottom: 20px"
      />
      <el-descriptions :column="1" border style="margin-bottom: 20px">
        <el-descriptions-item label="客服姓名">
          {{ currentRectification?.customerServiceName }}
        </el-descriptions-item>
        <el-descriptions-item label="当前节点">
          <el-tag type="warning">客服提交阶段</el-tag>
        </el-descriptions-item>
      </el-descriptions>
      <el-form :model="submitForm" label-width="80px">
        <el-form-item label="整改说明" required>
          <el-input 
            v-model="submitForm.explanation" 
            type="textarea" 
            :rows="4" 
            placeholder="请详细描述整改措施和改进计划"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="submitDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitExplanation">提交整改</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="reviewDialogVisible" title="主管复核审批" width="600px">
      <el-alert
        title="主管复核节点 - 请审批客服提交的整改说明"
        type="warning"
        :closable="false"
        style="margin-bottom: 20px"
      />
      <el-steps :active="1" direction="horizontal" :space="100" finish-status="success" style="margin-bottom: 20px">
        <el-step title="客服提交" status="success" />
        <el-step title="主管复核" status="process" />
      </el-steps>
      <el-descriptions :column="1" border style="margin-bottom: 20px">
        <el-descriptions-item label="客服姓名">
          {{ currentRectification?.customerServiceName }}
        </el-descriptions-item>
        <el-descriptions-item label="整改说明">
          {{ currentRectification?.explanation }}
        </el-descriptions-item>
        <el-descriptions-item label="提交时间">
          {{ formatTime(currentRectification?.submitTime) }}
        </el-descriptions-item>
      </el-descriptions>
      <el-form label-width="80px">
        <el-form-item label="复核结果" required>
          <el-radio-group v-model="reviewResult">
            <el-radio :label="true" style="color: #67c23a">
              <el-icon><CircleCheck /></el-icon> 复核通过 - 整改完成
            </el-radio>
            <el-radio :label="false" style="color: #f56c6c">
              <el-icon><Close /></el-icon> 复核不通过 - 退回重新整改
            </el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewDialogVisible = false">取消</el-button>
        <el-button :type="reviewResult ? 'success' : 'danger'" @click="submitReview">
          确认{{ reviewResult ? '通过' : '驳回' }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailDialogVisible" title="整改流程详情" width="600px">
      <el-steps :active="2" direction="horizontal" :space="100" finish-status="success" style="margin-bottom: 20px">
        <el-step title="客服提交" status="success" />
        <el-step title="主管复核" status="success" />
      </el-steps>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="客服姓名">
          {{ currentRectification?.customerServiceName }}
        </el-descriptions-item>
        <el-descriptions-item label="整改说明">
          {{ currentRectification?.explanation }}
        </el-descriptions-item>
        <el-descriptions-item label="提交时间">
          {{ formatTime(currentRectification?.submitTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="复核人">
          {{ currentRectification?.reviewerName }}
        </el-descriptions-item>
        <el-descriptions-item label="复核结果">
          <el-tag :type="currentRectification?.reviewResult === 'PASSED' ? 'success' : 'danger'" effect="dark">
            {{ currentRectification?.reviewResult === 'PASSED' ? '通过' : '驳回' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="复核时间">
          {{ formatTime(currentRectification?.reviewTime) }}
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Document, User, CircleCheck, Close, Edit, Clock, Check, Refresh, Bell, Notification as NotificationIcon } from '@element-plus/icons-vue'

const rectifications = ref([])
const notifications = ref([])
const submitDialogVisible = ref(false)
const reviewDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const currentRectification = ref(null)
const submitForm = ref({ explanation: '' })
const reviewResult = ref(true)

const pendingSubmitList = computed(() => rectifications.value.filter(r => r.status === 'PENDING_SUBMIT'))
const pendingReviewList = computed(() => rectifications.value.filter(r => r.status === 'PENDING_REVIEW'))
const completedList = computed(() => rectifications.value.filter(r => r.status === 'COMPLETED'))
const pendingSubmitCount = computed(() => pendingSubmitList.value.length)
const pendingReviewCount = computed(() => pendingReviewList.value.length)
const completedCount = computed(() => completedList.value.filter(r => r.reviewResult === 'PASSED').length)
const rejectedCount = computed(() => completedList.value.filter(r => r.reviewResult === 'REJECTED').length)

const fetchRectifications = async () => {
  const res = await axios.get('http://localhost:8003/api/rectifications')
  rectifications.value = res.data
}

const fetchNotifications = async () => {
  const res = await axios.get('http://localhost:8003/api/notifications')
  notifications.value = res.data.filter(n => n.type === 'REMINDER' || n.type === 'RECTIFICATION')
}

const triggerReminder = async () => {
  try {
    await axios.post('http://localhost:8003/api/notifications/trigger')
    ElMessage.success('提醒已触发！')
    fetchNotifications()
  } catch (error) {
    ElMessage.error('触发提醒失败')
  }
}

const getNotificationType = (type) => {
  const map = {
    'REMINDER': 'warning',
    'RECTIFICATION': 'danger'
  }
  return map[type] || 'info'
}

const getNotificationColor = (type) => {
  const map = {
    'REMINDER': '#e6a23c',
    'RECTIFICATION': '#f56c6c'
  }
  return map[type] || '#409eff'
}

const openSubmitDialog = (item) => {
  currentRectification.value = item
  submitForm.value = { explanation: '' }
  submitDialogVisible.value = true
}

const submitExplanation = async () => {
  try {
    await ElMessageBox.confirm(
      `确定提交整改说明吗？\n客服：${currentRectification.value.customerServiceName}\n\n提交后将进入主管复核节点。`,
      '提交确认',
      {
        confirmButtonText: '确认提交',
        cancelButtonText: '取消',
        type: 'info',
      }
    )
    
    await axios.post(`http://localhost:8003/api/rectifications/${currentRectification.value.id}/submit`, submitForm.value)
    
    submitDialogVisible.value = false
    fetchRectifications()
    
    ElMessageBox.alert(
      `整改说明已成功提交！\n\n任务已流转至【主管复核节点】，请等待主管进行复核审批。`,
      '提交成功',
      {
        confirmButtonText: '知道了',
        type: 'success',
      }
    )
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('提交失败，请重试')
    }
  }
}

const openReviewDialog = (item) => {
  currentRectification.value = item
  reviewResult.value = true
  reviewDialogVisible.value = true
}

const submitReview = async () => {
  try {
    const resultText = reviewResult.value ? '通过' : '不通过（退回客服重新整改）'
    await ElMessageBox.confirm(
      `确定提交复核结果吗？\n客服：${currentRectification.value.customerServiceName}\n复核结果：${resultText}`,
      '复核确认',
      {
        confirmButtonText: '确认提交',
        cancelButtonText: '取消',
        type: reviewResult.value ? 'success' : 'warning',
      }
    )
    
    await axios.post(`http://localhost:8003/api/rectifications/${currentRectification.value.id}/review`, {
      passed: reviewResult.value,
      reviewerId: 'admin',
      reviewerName: '主管'
    })
    
    reviewDialogVisible.value = false
    fetchRectifications()
    
    if (reviewResult.value) {
      ElMessage.success('复核通过！整改流程已完成。')
    } else {
      ElMessage.warning('已驳回，任务已退回客服重新整改。')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('复核提交失败，请重试')
    }
  }
}

const viewDetail = (item) => {
  currentRectification.value = item
  detailDialogVisible.value = true
}

const formatTime = (time) => {
  return time ? time.replace('T', ' ').substring(0, 19) : ''
}

onMounted(() => {
  fetchRectifications()
  fetchNotifications()
})
</script>
