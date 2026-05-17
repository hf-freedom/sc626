<template>
  <div>
    <h2 style="margin-bottom: 20px">质检规则配置</h2>
    <el-card style="margin-bottom: 20px">
      <template #header>
        <div class="card-header">
          <span>当前生效规则</span>
        </div>
      </template>
      <el-descriptions :column="2" border v-if="activeRule">
        <el-descriptions-item label="规则名称">{{ activeRule.name }}</el-descriptions-item>
        <el-descriptions-item label="及格分数线">{{ activeRule.scoreThreshold }}分</el-descriptions-item>
        <el-descriptions-item label="时长阈值">{{ activeRule.durationThreshold }}秒</el-descriptions-item>
        <el-descriptions-item label="低分预警次数">{{ activeRule.lowScoreThreshold }}次</el-descriptions-item>
        <el-descriptions-item label="投诉关键词" :span="2">
          <el-tag v-for="kw in activeRule.complaintKeywords" :key="kw" style="margin-right: 5px">
            {{ kw }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card>
      <template #header>
        <div class="card-header">
          <span>新建规则</span>
        </div>
      </template>
      <el-form :model="ruleForm" label-width="120px" style="max-width: 600px">
        <el-form-item label="规则名称">
          <el-input v-model="ruleForm.name" placeholder="请输入规则名称" />
        </el-form-item>
        <el-form-item label="及格分数线">
          <el-input-number v-model="ruleForm.scoreThreshold" :min="0" :max="100" />
        </el-form-item>
        <el-form-item label="时长阈值(秒)">
          <el-input-number v-model="ruleForm.durationThreshold" :min="0" />
        </el-form-item>
        <el-form-item label="低分预警次数">
          <el-input-number v-model="ruleForm.lowScoreThreshold" :min="1" />
        </el-form-item>
        <el-form-item label="投诉关键词">
          <el-select
            v-model="ruleForm.complaintKeywords"
            multiple
            placeholder="请选择关键词"
            style="width: 100%"
          >
            <el-option label="投诉" value="投诉" />
            <el-option label="不满" value="不满" />
            <el-option label="太差" value="太差" />
            <el-option label="不满意" value="不满意" />
            <el-option label="退款" value="退款" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="saveRule">保存并生效</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const activeRule = ref(null)
const ruleForm = ref({
  name: '',
  scoreThreshold: 60,
  durationThreshold: 600,
  lowScoreThreshold: 3,
  complaintKeywords: ['投诉', '不满']
})

const fetchRules = async () => {
  const res = await axios.get('http://localhost:8003/api/rules')
  activeRule.value = res.data.find(r => r.enabled)
}

const saveRule = async () => {
  if (!ruleForm.value.name) {
    ElMessage.warning('请输入规则名称')
    return
  }
  await axios.post('http://localhost:8003/api/rules', ruleForm.value)
  ElMessage.success('规则保存成功并已生效')
  fetchRules()
}

onMounted(fetchRules)
</script>
