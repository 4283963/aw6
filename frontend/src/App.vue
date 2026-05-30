<template>
  <el-container class="app-container">
    <el-header class="app-header">
      <div class="header-left">
        <el-icon :size="24" class="header-icon"><Monitor /></el-icon>
        <span class="header-title">厂房环境监控系统</span>
      </div>
      <div class="header-nav">
        <router-link to="/" class="nav-link" active-class="nav-active">
          <el-icon :size="16"><DataBoard /></el-icon>
          <span>厂房平面图</span>
        </router-link>
        <router-link to="/config" class="nav-link" active-class="nav-active">
          <el-icon :size="16"><Setting /></el-icon>
          <span>阈值配置</span>
        </router-link>
        <router-link to="/alerts" class="nav-link" active-class="nav-active">
          <el-icon :size="16"><Bell /></el-icon>
          <span>报警历史</span>
        </router-link>
      </div>
    </el-header>
    <el-main class="app-main">
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup>
import { Monitor, DataBoard, Setting, Bell } from '@element-plus/icons-vue'
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body {
  height: 100%;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
}

.app-container {
  height: 100vh;
  background: #f0f2f5;
}

.app-header {
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  height: 60px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-icon {
  color: #409eff;
}

.header-title {
  color: #fff;
  font-size: 20px;
  font-weight: 600;
  letter-spacing: 2px;
}

.header-nav {
  display: flex;
  align-items: center;
  gap: 4px;
}

.nav-link {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-radius: 6px;
  color: rgba(255, 255, 255, 0.7);
  text-decoration: none;
  font-size: 14px;
  transition: all 0.2s;
}

.nav-link:hover {
  color: #fff;
  background: rgba(255, 255, 255, 0.1);
}

.nav-active {
  color: #fff;
  background: rgba(64, 158, 255, 0.3);
}

.app-main {
  padding: 20px;
  overflow-y: auto;
}
</style>
