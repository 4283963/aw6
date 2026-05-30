<template>
  <div class="floor-plan-page">
    <div class="toolbar">
      <div class="toolbar-left">
        <el-icon :size="18"><DataBoard /></el-icon>
        <span class="toolbar-title">厂房平面图</span>
        <el-tag :type="loading ? 'info' : 'success'" size="small" effect="dark">
          {{ loading ? '加载中...' : '在线' }}
        </el-tag>
      </div>
      <div class="toolbar-right">
        <span class="refresh-label">刷新间隔：</span>
        <el-radio-group v-model="refreshInterval" size="small" @change="onIntervalChange">
          <el-radio-button :value="5">5秒</el-radio-button>
          <el-radio-button :value="10">10秒</el-radio-button>
          <el-radio-button :value="30">30秒</el-radio-button>
          <el-radio-button :value="60">60秒</el-radio-button>
        </el-radio-group>
        <el-button size="small" :icon="Refresh" @click="loadData" :loading="loading">
          立即刷新
        </el-button>
      </div>
    </div>

    <div class="svg-container">
      <svg
        viewBox="0 0 920 580"
        xmlns="http://www.w3.org/2000/svg"
        class="floor-svg"
      >
        <defs>
          <filter id="shadow" x="-5%" y="-5%" width="115%" height="115%">
            <feDropShadow dx="0" dy="2" stdDeviation="4" flood-color="#000" flood-opacity="0.1" />
          </filter>
          <filter id="shadow-hover" x="-5%" y="-5%" width="115%" height="115%">
            <feDropShadow dx="0" dy="4" stdDeviation="8" flood-color="#000" flood-opacity="0.18" />
          </filter>
          <linearGradient id="bg-gradient" x1="0%" y1="0%" x2="100%" y2="100%">
            <stop offset="0%" style="stop-color:#f8fafc" />
            <stop offset="100%" style="stop-color:#e2e8f0" />
          </linearGradient>
          <pattern id="offline-pattern" patternUnits="userSpaceOnUse" width="8" height="8">
            <rect width="8" height="8" fill="#f5f5f5" />
            <path d="M0,8l8,-8M-2,2l4,-4M6,10l4,-4" stroke="#e0e0e0" stroke-width="1" />
          </pattern>
        </defs>

        <rect x="0" y="0" width="920" height="580" rx="12" fill="url(#bg-gradient)" />

        <g
          v-for="(area, index) in areaList"
          :key="area.id"
          class="area-group"
          :class="{ 'area-hover': hoveredArea === area.id, 'area-offline': area.status === 'OFFLINE' }"
          @mouseenter="hoveredArea = area.id"
          @mouseleave="hoveredArea = null"
        >
          <rect
            :x="area.x"
            :y="area.y"
            :width="areaWidth"
            :height="areaHeight"
            rx="10"
            :fill="area.status === 'OFFLINE' ? 'url(#offline-pattern)' : '#fff'"
            :filter="hoveredArea === area.id ? 'url(#shadow-hover)' : 'url(#shadow)'"
            class="area-bg"
          />

          <rect
            :x="area.x"
            :y="area.y"
            :width="6"
            :height="areaHeight"
            rx="3"
            :fill="getAreaStatusColor(area)"
          />

          <rect
            :x="area.x + 6"
            :y="area.y"
            :width="areaWidth - 6"
            :height="4"
            rx="0"
            :fill="getAreaStatusColor(area)"
            opacity="0.15"
          />

          <text
            :x="area.x + areaWidth / 2"
            :y="area.y + 40"
            text-anchor="middle"
            class="area-name"
            :fill="area.status === 'OFFLINE' ? '#909399' : '#1e293b'"
          >
            {{ area.name }}
          </text>

          <text
            :x="area.x + areaWidth / 2"
            :y="area.y + 62"
            text-anchor="middle"
            class="area-label"
            fill="#94a3b8"
          >
            {{ area.id }}
          </text>

          <line
            :x1="area.x + 20"
            :y1="area.y + 78"
            :x2="area.x + areaWidth - 20"
            :y2="area.y + 78"
            stroke="#e2e8f0"
            stroke-width="1"
          />

          <g v-if="area.status === 'OFFLINE'">
            <text
              :x="area.x + areaWidth / 2"
              :y="area.y + 130"
              text-anchor="middle"
              class="offline-title"
              fill="#909399"
            >
              区域离线
            </text>
            <text
              :x="area.x + areaWidth / 2"
              :y="area.y + 155"
              text-anchor="middle"
              class="offline-desc"
              fill="#c0c4cc"
            >
              传感器通信中断
            </text>
            <g>
              <rect
                :x="area.x + areaWidth - 60"
                :y="area.y + 12"
                :width="48"
                :height="20"
                rx="4"
                fill="#f4f4f5"
                stroke="#d4d4d8"
                stroke-width="0.5"
              />
              <text
                :x="area.x + areaWidth - 36"
                :y="area.y + 26"
                text-anchor="middle"
                class="offline-badge"
                fill="#71717a"
              >
                离线
              </text>
            </g>
          </g>

          <g v-else>
            <circle
              :cx="area.x + 30"
              :cy="area.y + 110"
              r="8"
              :fill="getTempColor(area.avgTemp)"
              opacity="0.2"
            />
            <circle
              :cx="area.x + 30"
              :cy="area.y + 110"
              r="4"
              :fill="getTempColor(area.avgTemp)"
            />
            <text
              :x="area.x + 48"
              :y="area.y + 106"
              class="metric-label"
              fill="#64748b"
            >
              温度
            </text>
            <text
              :x="area.x + 48"
              :y="area.y + 124"
              class="metric-value"
              :fill="getTempColor(area.avgTemp)"
            >
              {{ area.avgTemp != null ? area.avgTemp.toFixed(1) + '℃' : '--' }}
            </text>

            <circle
              :cx="area.x + 30"
              :cy="area.y + 170"
              r="8"
              :fill="getHumidityColor(area.avgHumidity)"
              opacity="0.2"
            />
            <circle
              :cx="area.x + 30"
              :cy="area.y + 170"
              r="4"
              :fill="getHumidityColor(area.avgHumidity)"
            />
            <text
              :x="area.x + 48"
              :y="area.y + 166"
              class="metric-label"
              fill="#64748b"
            >
              湿度
            </text>
            <text
              :x="area.x + 48"
              :y="area.y + 184"
              class="metric-value"
              :fill="getHumidityColor(area.avgHumidity)"
            >
              {{ area.avgHumidity != null ? area.avgHumidity.toFixed(1) + '%' : '--' }}
            </text>

            <g v-if="hasAlert(area)">
              <rect
                :x="area.x + areaWidth - 52"
                :y="area.y + 12"
                :width="40"
                :height="20"
                rx="4"
                fill="#fef2f2"
                stroke="#fca5a5"
                stroke-width="0.5"
              />
              <text
                :x="area.x + areaWidth - 32"
                :y="area.y + 26"
                text-anchor="middle"
                class="alert-badge"
                fill="#ef4444"
              >
                告警
              </text>
            </g>
            <g v-else-if="area.status === 'WARNING'">
              <rect
                :x="area.x + areaWidth - 52"
                :y="area.y + 12"
                :width="40"
                :height="20"
                rx="4"
                fill="#fff7e6"
                stroke="#ffd591"
                stroke-width="0.5"
              />
              <text
                :x="area.x + areaWidth - 32"
                :y="area.y + 26"
                text-anchor="middle"
                class="warning-badge"
                fill="#fa8c16"
              >
                异常
              </text>
            </g>
          </g>
        </g>
      </svg>
    </div>

    <div class="legend">
      <span class="legend-item">
        <span class="legend-dot" style="background:#67c23a"></span>正常
      </span>
      <span class="legend-item">
        <span class="legend-dot" style="background:#e6a23c"></span>预警
      </span>
      <span class="legend-item">
        <span class="legend-dot" style="background:#f56c6c"></span>告警
      </span>
      <span class="legend-item">
        <span class="legend-dot" style="background:#909399"></span>离线
      </span>
      <span class="legend-desc">温度：≤25℃ 正常 / 25~30℃ 预警 / &gt;30℃ 告警</span>
      <span class="legend-desc">湿度：≤60% 正常 / 60~70% 预警 / &gt;70% 告警</span>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { DataBoard, Refresh } from '@element-plus/icons-vue'
import { fetchAreaSummary } from '../api/monitor'

const areaWidth = 280
const areaHeight = 220
const gapX = 20
const gapY = 20
const offsetX = 20
const offsetY = 20

const defaultAreas = [
  { id: 'A1', name: '生产车间一' },
  { id: 'A2', name: '生产车间二' },
  { id: 'A3', name: '仓储区域' },
  { id: 'A4', name: '组装车间' },
  { id: 'A5', name: '检测区域' },
  { id: 'A6', name: '包装区域' }
]

const areaList = ref(defaultAreas.map((item, index) => {
  const col = index % 3
  const row = Math.floor(index / 3)
  return {
    ...item,
    avgTemp: null,
    avgHumidity: null,
    status: 'OFFLINE',
    validCount: 0,
    x: offsetX + col * (areaWidth + gapX),
    y: offsetY + row * (areaHeight + gapY)
  }
}))

const loading = ref(false)
const refreshInterval = ref(10)
const hoveredArea = ref(null)
let timer = null

function getTempColor(temp) {
  if (temp == null) return '#c0c4cc'
  if (temp > 30) return '#f56c6c'
  if (temp > 25) return '#e6a23c'
  return '#67c23a'
}

function getHumidityColor(humidity) {
  if (humidity == null) return '#c0c4cc'
  if (humidity > 70) return '#f56c6c'
  if (humidity > 60) return '#e6a23c'
  return '#67c23a'
}

function getAreaStatusColor(area) {
  if (area.status === 'OFFLINE') return '#909399'
  if (area.status === 'WARNING') return '#e6a23c'
  const tempColor = getTempColor(area.avgTemp)
  const humidityColor = getHumidityColor(area.avgHumidity)
  const priority = { '#f56c6c': 3, '#e6a23c': 2, '#67c23a': 1, '#c0c4cc': 0 }
  return priority[tempColor] >= priority[humidityColor] ? tempColor : humidityColor
}

function hasAlert(area) {
  return (area.avgTemp != null && area.avgTemp > 30) || (area.avgHumidity != null && area.avgHumidity > 70)
}

async function loadData() {
  loading.value = true
  try {
    const res = await fetchAreaSummary(refreshInterval.value > 30 ? 60 : 30)
    const data = res.data || res
    if (Array.isArray(data)) {
      areaList.value = areaList.value.map(area => {
        const matched = data.find(d => d.area === area.name)
        return {
          ...area,
          avgTemp: matched ? matched.avgTemperature : null,
          avgHumidity: matched ? matched.avgHumidity : null,
          status: matched ? matched.status : 'OFFLINE',
          validCount: matched ? matched.validCount : 0
        }
      })
    } else {
      areaList.value = areaList.value.map(area => ({
        ...area,
        status: 'OFFLINE',
        avgTemp: null,
        avgHumidity: null,
        validCount: 0
      }))
    }
  } catch (e) {
    console.error('加载数据失败:', e)
    areaList.value = areaList.value.map(area => ({
      ...area,
      status: 'OFFLINE',
      avgTemp: null,
      avgHumidity: null,
      validCount: 0
    }))
  } finally {
    loading.value = false
  }
}

function onIntervalChange() {
  startTimer()
}

function startTimer() {
  if (timer) clearInterval(timer)
  timer = setInterval(loadData, refreshInterval.value * 1000)
}

onMounted(() => {
  loadData()
  startTimer()
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
.floor-plan-page {
  max-width: 1200px;
  margin: 0 auto;
}

.toolbar {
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

.toolbar-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.toolbar-title {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
}

.toolbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.refresh-label {
  font-size: 13px;
  color: #64748b;
}

.svg-container {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  padding: 16px;
  overflow: hidden;
}

.floor-svg {
  width: 100%;
  height: auto;
  display: block;
}

.area-group {
  cursor: pointer;
  transition: transform 0.2s ease;
}

.area-bg {
  transition: all 0.25s ease;
}

.area-group.area-hover .area-bg {
  fill: #f8fafc;
}

.area-group.area-hover {
  transform: translateY(-2px);
}

.area-group.area-offline {
  cursor: not-allowed;
  opacity: 0.85;
}

.area-group.area-offline.area-hover {
  transform: none;
}

.area-name {
  font-size: 20px;
  font-weight: 700;
  letter-spacing: 1px;
}

.area-label {
  font-size: 12px;
  letter-spacing: 0.5px;
}

.offline-title {
  font-size: 16px;
  font-weight: 600;
}

.offline-desc {
  font-size: 12px;
}

.offline-badge {
  font-size: 10px;
  font-weight: 600;
}

.metric-label {
  font-size: 12px;
  font-weight: 400;
}

.metric-value {
  font-size: 18px;
  font-weight: 700;
}

.alert-badge,
.warning-badge {
  font-size: 10px;
  font-weight: 600;
}

.legend {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
  margin-top: 16px;
  padding: 12px 20px;
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  font-size: 13px;
  color: #64748b;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 500;
}

.legend-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  display: inline-block;
}

.legend-desc {
  font-size: 12px;
  color: #94a3b8;
}

@media (max-width: 768px) {
  .toolbar {
    flex-direction: column;
    align-items: flex-start;
  }

  .toolbar-right {
    flex-wrap: wrap;
  }
}
</style>
