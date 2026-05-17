<template>
  <div>
    <h2 style="margin-bottom: 20px">统计报表</h2>
    
    <el-alert
      title="未完成整改任务监控"
      type="error"
      :closable="false"
      style="margin-bottom: 20px"
      v-if="incompleteRectifications.length > 0"
    >
      <template #default>
        <div>
          <p>当前有 <strong style="color: #f56c6c">{{ incompleteRectifications.length }}</strong> 个未完成的整改任务需要处理。</p>
          <p style="margin-top: 8px; font-size: 13px">
            · 待提交：{{ incompleteRectifications.filter(r => r.status === 'PENDING_SUBMIT').length }} 个
            · 待复核：{{ incompleteRectifications.filter(r => r.status === 'PENDING_REVIEW').length }} 个
          </p>
        </div>
      </template>
    </el-alert>
    
    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="6">
        <el-card shadow="hover">
          <div style="text-align: center">
            <div style="font-size: 24px; color: #409eff; font-weight: bold">{{ totalTasks }}</div>
            <div style="color: #909399; margin-top: 10px">总质检任务数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div style="text-align: center">
            <div style="font-size: 24px; color: #f56c6c; font-weight: bold">{{ avgLowScoreRate }}%</div>
            <div style="color: #909399; margin-top: 10px">平均低分率</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div style="text-align: center">
            <div :style="{ fontSize: '24px', color: avgRectificationRate < 70 ? '#f56c6c' : '#67c23a', fontWeight: 'bold' }">{{ avgRectificationRate }}%</div>
            <div style="color: #909399; margin-top: 10px">整改完成率</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div style="text-align: center">
            <div style="font-size: 24px; color: #e6a23c; font-weight: bold">{{ avgComplaintRate }}%</div>
            <div style="color: #909399; margin-top: 10px">投诉关联率</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-divider content-position="left">
      <span style="font-weight: bold; color: #f56c6c">未完成整改任务清单</span>
    </el-divider>
    <el-table :data="incompleteRectifications" border style="margin-bottom: 30px" v-if="incompleteRectifications.length > 0">
      <el-table-column prop="customerServiceName" label="客服" width="120" />
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="row.status === 'PENDING_SUBMIT' ? 'warning' : 'info'">
            {{ row.status === 'PENDING_SUBMIT' ? '待提交' : '待复核' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="explanation" label="整改说明" show-overflow-tooltip />
      <el-table-column prop="createTime" label="创建时间" width="180">
        <template #default="{ row }">
          {{ formatTime(row.createTime) }}
        </template>
      </el-table-column>
    </el-table>
    <el-alert v-else title="🎉 太棒了！所有整改任务都已完成" type="success" :closable="false" style="margin-bottom: 30px" />

    <el-divider content-position="left">
      <span style="font-weight: bold">客服统计明细</span>
    </el-divider>

    <el-table :data="statistics" border>
      <el-table-column prop="customerServiceName" label="客服姓名" width="120" />
      <el-table-column prop="totalTasks" label="总任务数" width="100" />
      <el-table-column prop="lowScoreCount" label="低分数" width="100" />
      <el-table-column label="低分率" width="120">
        <template #default="{ row }">
          <el-progress :percentage="Math.round(row.lowScoreRate * 100)" :color="getProgressColor(row.lowScoreRate)" />
        </template>
      </el-table-column>
      <el-table-column label="整改完成率" width="150">
        <template #default="{ row }">
          <el-progress :percentage="Math.round(row.rectificationCompletionRate * 100)" color="#67c23a" />
        </template>
      </el-table-column>
      <el-table-column label="投诉关联率" width="150">
        <template #default="{ row }">
          <el-progress :percentage="Math.round(row.complaintAssociationRate * 100)" color="#e6a23c" />
        </template>
      </el-table-column>
      <el-table-column prop="trainingSuggestion" label="培训建议" width="180">
        <template #default="{ row }">
          <el-tag v-if="row.trainingSuggestion" type="danger" size="small">
            {{ row.trainingSuggestion }}
          </el-tag>
          <span v-else style="color: #909399">暂无</span>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import axios from 'axios'

const statistics = ref([])
const incompleteRectifications = ref([])

const totalTasks = computed(() => {
  return statistics.value.reduce((sum, item) => sum + item.totalTasks, 0)
})

const avgLowScoreRate = computed(() => {
  if (statistics.value.length === 0) return 0
  const total = statistics.value.reduce((sum, item) => sum + item.lowScoreRate, 0)
  return Math.round((total / statistics.value.length) * 100)
})

const avgRectificationRate = computed(() => {
  if (statistics.value.length === 0) return 0
  const total = statistics.value.reduce((sum, item) => sum + item.rectificationCompletionRate, 0)
  return Math.round((total / statistics.value.length) * 100)
})

const avgComplaintRate = computed(() => {
  if (statistics.value.length === 0) return 0
  const total = statistics.value.reduce((sum, item) => sum + item.complaintAssociationRate, 0)
  return Math.round((total / statistics.value.length) * 100)
})

const getProgressColor = (rate) => {
  if (rate > 0.3) return '#f56c6c'
  if (rate > 0.1) return '#e6a23c'
  return '#67c23a'
}

const fetchStatistics = async () => {
  const res = await axios.get('http://localhost:8003/api/statistics')
  statistics.value = res.data
}

const fetchIncompleteRectifications = async () => {
  const res = await axios.get('http://localhost:8003/api/rectifications')
  incompleteRectifications.value = res.data.filter(r => r.status !== 'COMPLETED')
}

const formatTime = (time) => {
  return time ? time.replace('T', ' ').substring(0, 19) : ''
}

onMounted(() => {
  fetchStatistics()
  fetchIncompleteRectifications()
})
</script>
