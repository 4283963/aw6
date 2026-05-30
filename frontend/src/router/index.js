import { createRouter, createWebHistory } from 'vue-router'
import FloorPlan from '../views/FloorPlan.vue'
import AreaConfig from '../views/AreaConfig.vue'
import AlertHistory from '../views/AlertHistory.vue'

const routes = [
  {
    path: '/',
    name: 'FloorPlan',
    component: FloorPlan
  },
  {
    path: '/config',
    name: 'AreaConfig',
    component: AreaConfig
  },
  {
    path: '/alerts',
    name: 'AlertHistory',
    component: AlertHistory
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
