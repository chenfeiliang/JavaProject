import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import RecordAdd from '../views/RecordAdd.vue'
import RecordList from '../views/RecordList.vue'
import CategoryManage from '../views/CategoryManage.vue'
import Statistic from '../views/Statistic.vue'

const routes = [
  {
    path: '/',
    component: Home
  },
  {
    path: '/record/add',
    component: RecordAdd
  },
  {
    path: '/record/list',
    component: RecordList
  },
  {
    path: '/category/manage',
    component: CategoryManage
  },
  {
    path: '/statistic',
    component: Statistic
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
