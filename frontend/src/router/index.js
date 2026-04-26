import Vue from 'vue'
import VueRouter from 'vue-router'
import OrderList from '../views/OrderList.vue'
import AfterSaleList from '../views/AfterSaleList.vue'
import RefundList from '../views/RefundList.vue'
import TaskList from '../views/TaskList.vue'

Vue.use(VueRouter)

const routes = [
  {
    path: '/',
    redirect: '/orders'
  },
  {
    path: '/orders',
    name: 'OrderList',
    component: OrderList,
    meta: { title: '订单列表' }
  },
  {
    path: '/aftersales',
    name: 'AfterSaleList',
    component: AfterSaleList,
    meta: { title: '售后管理' }
  },
  {
    path: '/refunds',
    name: 'RefundList',
    component: RefundList,
    meta: { title: '退款管理' }
  },
  {
    path: '/tasks',
    name: 'TaskList',
    component: TaskList,
    meta: { title: '定时任务' }
  }
]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

export default router
