import { createRouter, createWebHistory } from 'vue-router'
import TaskPool from '../views/TaskPool.vue'
import QualityScore from '../views/QualityScore.vue'
import Rectification from '../views/Rectification.vue'
import RulesConfig from '../views/RulesConfig.vue'
import Statistics from '../views/Statistics.vue'

const routes = [
  { path: '/', redirect: '/task-pool' },
  { path: '/task-pool', component: TaskPool },
  { path: '/quality-score', component: QualityScore },
  { path: '/rectification', component: Rectification },
  { path: '/rules-config', component: RulesConfig },
  { path: '/statistics', component: Statistics }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
