<template>
  <el-container style="height: 100vh">
    <el-aside width="200px" style="background-color: #2f4050">
      <div style="color: white; text-align: center; padding: 20px 0; font-size: 18px">
        客服质检复盘系统
      </div>
      <el-menu
        :default-active="$route.path"
        router
        background-color="#2f4050"
        text-color="#fff"
        active-text-color="#ffd04b"
      >
        <el-menu-item index="/task-pool">
          <el-icon><Document /></el-icon>
          <span>待质检任务池</span>
        </el-menu-item>
        <el-menu-item index="/quality-score">
          <el-icon><Edit /></el-icon>
          <span>质检评分</span>
        </el-menu-item>
        <el-menu-item index="/rectification">
          <el-icon><Warning /></el-icon>
          <span>整改管理</span>
        </el-menu-item>
        <el-menu-item index="/rules-config">
          <el-icon><Setting /></el-icon>
          <span>规则配置</span>
        </el-menu-item>
        <el-menu-item index="/statistics">
          <el-icon><DataAnalysis /></el-icon>
          <span>统计报表</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { Document, Edit, Warning, Setting, DataAnalysis } from '@element-plus/icons-vue'
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}
</style>
