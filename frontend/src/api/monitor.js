import axios from 'axios'

const request = axios.create({
  baseURL: '',
  timeout: 10000
})

request.interceptors.response.use(
  (response) => response.data,
  (error) => {
    console.error('API请求失败:', error)
    return Promise.reject(error)
  }
)

export function fetchAreaSummary(minutes) {
  return request.get('/api/areas/summary', {
    params: { minutes }
  })
}

export function fetchAreaConfigs() {
  return request.get('/api/area-config')
}

export function fetchAreaConfig(areaName) {
  return request.get(`/api/area-config/${encodeURIComponent(areaName)}`)
}

export function saveAreaConfig(data) {
  return request.post('/api/area-config', data)
}

export function deleteAreaConfig(areaName) {
  return request.delete(`/api/area-config/${encodeURIComponent(areaName)}`)
}

export function fetchAlerts() {
  return request.get('/api/alerts')
}

export function fetchRecentAlerts(hours) {
  return request.get('/api/alerts/recent', {
    params: { hours }
  })
}

export function fetchAlertsByArea(area) {
  return request.get(`/api/alerts/area/${encodeURIComponent(area)}`)
}
