<template>
  <div class="alert-history-page">
    <div class="page-header">
      <div class="header-left">
        <el-icon :size="18"><Bell /></el-icon>
        <span class="page-title">报警历史</span>
        <el-tag :type="alertList.length > 0 ? 'danger' : 'success'" size="small" effect="dark">
          {{ alertList.length > 0 ? alertList.length + ' 条' : '无报警' }}
        </el-tag>
      </div>
      <div class="header-right">
        <el-select v-model="filterArea" placeholder="筛选区域" clearable size="small" style="width: 160px">
          <el-option v-for="a in AREA_NAMES" :key="a" :label="a" :value="a" />
        </el-select>
        <el-select v-model="filterHours" placeholder="时间范围" size="small" style="width: 120px">
          <el-option :value="1" label="最近 1 小时" />
          <el-option :value="6" label="最近 6 小时" />
          <el-option :value="24" label="最近 24 小时" />
          <el-option :value="72" label="最近 3 天" />
          <el-option :value="168" label="最近 7 天" />
        </el-select>
        <el-button size="small" :icon="Refresh" @click="loadAlerts" :loading="loading">刷新</el-button>
      </div>
    </div>

    <el-table :data="filteredList" stripe border style="width: 100%" v-loading="loading" empty-text="暂无报警记录">
      <el-table-column prop="area" label="区域" width="140" />
      <el-table-column prop="alertType" label="报警类型" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="row.alertType === '温度' ? 'danger' : 'warning'" size="small">
            {{ row.alertType }}超标
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="currentValue" label="当前值" width="120" align="center">
        <template #default="{ row }">
          <span class="value-danger">{{ row.currentValue?.toFixed(1) }}{{ row.alertType === '温度' ? '℃' : '%' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="thresholdValue" label="阈值" width="120" align="center">
        <template #default="{ row }">
          {{ row.thresholdValue?.toFixed(1) }}{{ row.alertType === '温度' ? '℃' : '%' }}
        </template>
      </el-table-column>
      <el-table-column prop="message" label="报警详情" min-width="240" show-overflow-tooltip />
      <el-table-column prop="emailSent" label="邮件通知" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="row.emailSent ? 'success' : 'info'" size="small">
            {{ row.emailSent ? '已发送' : '未发送' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="报警时间" width="180">
        <template #default="{ row }">
          {{ formatTime(row.createdAt) }}
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Bell, Refresh } from '@element-plus/icons-vue'
import { fetchRecentAlerts } from '../api/monitor'

const AREA_NAMES = ['生产车间一', '生产车间二', '仓储区域', '组装车间', '检测区域', '包装区域']

const alertList = ref([])
const loading = ref(false)
const filterArea = ref('')
const filterHours = ref(24)

const filteredList = computed(() => {
  if (!filterArea.value) return alertList.value
  return alertList.value.filter(a => a.area === filterArea.value)
})

async function loadAlerts() {
  loading.value = true
  try {
    const res = await fetchRecentAlerts(filterHours.value)
    alertList.value = res.data || []
  } catch (e) {
    console.error('加载报警记录失败:', e)
  } finally {
    loading.value = false
  }
}

function formatTime(timeStr) {
  if (!timeStr) return '--'
  const d = new Date(timeStr)
  const pad = n => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
}

onMounted(() => {
  loadAlerts()
})
</script>

<style scoped>
.alert-history-page {
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 20px;
  padding: 16px 20px;
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.page-title {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
}

.value-danger {
  color: #f56c6c;
  font-weight: 600;
}
</style>
