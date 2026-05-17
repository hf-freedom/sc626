<template>
  <div>
    <h2 style="margin-bottom: 20px">待质检任务池</h2>
    <el-button type="primary" @click="addMockSession" style="margin-bottom: 20px">
      添加模拟会话
    </el-button>
    
    <el-alert
      title="待领取任务"
      type="info"
      :closable="false"
      style="margin-bottom: 15px"
    >
      <span>共 {{ pendingTasks.length }} 个任务待领取，高优先级任务会优先显示</span>
    </el-alert>
    
    <el-table :data="pendingTasks" border style="margin-bottom: 30px">
      <el-table-column prop="priority" label="优先级" width="100">
        <template #default="{ row }">
          <el-tag :type="row.priority > 50 ? 'danger' : row.priority > 30 ? 'warning' : 'info'">
            {{ row.priority }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="session.customerServiceName" label="客服" width="120" />
      <el-table-column prop="session.customerName" label="客户" width="120" />
      <el-table-column prop="session.duration" label="时长(秒)" width="100" />
      <el-table-column prop="session.hasComplaint" label="是否投诉" width="100">
        <template #default="{ row }">
          <el-tag :type="row.session.hasComplaint ? 'danger' : 'success'">
            {{ row.session.hasComplaint ? '是' : '否' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180">
        <template #default="{ row }">
          {{ formatTime(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="claimTask(row)">
            领取
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-divider content-position="left">
      <span style="font-weight: bold; color: #67c23a">已锁定的质检任务</span>
    </el-divider>
    
    <el-alert
      title="任务锁定说明"
      type="success"
      :closable="false"
      style="margin-bottom: 15px"
    >
      <span>以下任务已被质检员领取并锁定，其他质检员无法重复领取，正在进行质检评分...</span>
    </el-alert>

    <el-table :data="processingTasks" border v-if="processingTasks.length > 0">
      <el-table-column prop="priority" label="优先级" width="100">
        <template #default="{ row }">
          <el-tag :type="row.priority > 50 ? 'danger' : row.priority > 30 ? 'warning' : 'info'">
            {{ row.priority }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="session.customerServiceName" label="客服" width="120" />
      <el-table-column prop="session.customerName" label="客户" width="120" />
      <el-table-column prop="inspectorName" label="质检员" width="120">
        <template #default="{ row }">
          <el-tag type="warning">{{ row.inspectorName }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{ row }">
          <el-tag type="warning" effect="dark">
            <el-icon style="margin-right: 5px"><Lock /></el-icon>
            已锁定
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="claimTime" label="领取时间" width="180">
        <template #default="{ row }">
          {{ formatTime(row.claimTime) }}
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-else description="暂无已锁定的任务" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Lock } from '@element-plus/icons-vue'

const pendingTasks = ref([])
const processingTasks = ref([])

const fetchTasks = async () => {
  const pendingRes = await axios.get('http://localhost:8003/api/tasks/pending')
  pendingTasks.value = pendingRes.data
  
  const allRes = await axios.get('http://localhost:8003/api/tasks')
  processingTasks.value = allRes.data.filter(t => t.status === 'PROCESSING')
}

const claimTask = async (task) => {
  try {
    await ElMessageBox.confirm(
      `确定要领取该质检任务吗？\n客服：${task.session.customerServiceName}\n客户：${task.session.customerName}\n\n领取后任务将被锁定，其他质检员无法重复领取。`,
      '领取任务确认',
      {
        confirmButtonText: '确认领取',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    
    await axios.post(`http://localhost:8003/api/tasks/${task.id}/claim`, {
      inspectorId: 'inspector1',
      inspectorName: '质检员张三'
    })
    
    ElMessage({
      message: '任务领取成功！任务已被锁定，请前往质检评分页面进行评分。',
      type: 'success',
      duration: 3000,
      showClose: true
    })
    
    fetchTasks()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('任务领取失败，请重试')
    }
  }
}

const addMockSession = async () => {
  const mockData = {
    customerServiceId: 'cs' + Math.floor(Math.random() * 5),
    customerServiceName: ['张三', '李四', '王五', '赵六', '钱七'][Math.floor(Math.random() * 5)],
    customerId: 'c' + Math.floor(Math.random() * 100),
    customerName: '客户' + Math.floor(Math.random() * 100),
    duration: Math.floor(Math.random() * 900) + 60,
    hasComplaint: Math.random() > 0.7,
    complaintKeywords: ['投诉', '不满', '太差'][Math.floor(Math.random() * 3)],
    messages: ['对话内容1', '对话内容2']
  }
  await axios.post('http://localhost:8003/api/session', mockData)
  ElMessage.success('模拟会话已添加，任务已进入待质检池')
  fetchTasks()
}

const formatTime = (time) => {
  return time ? time.replace('T', ' ').substring(0, 19) : ''
}

onMounted(fetchTasks)
</script>
