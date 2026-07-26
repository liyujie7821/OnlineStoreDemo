/**
 * 路由配置。
 */
import { createRouter, createWebHistory } from 'vue-router'
import MainLayout from '@/layouts/MainLayout.vue'
import DashboardView from '@/views/DashboardView.vue'
import UserView from '@/views/UserView.vue'
import MerchantView from '@/views/MerchantView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      component: MainLayout,
      children: [
        { path: '', name: 'home', component: DashboardView },
        { path: 'user', name: 'user', component: UserView },
        { path: 'merchant', name: 'merchant', component: MerchantView },
      ],
    },
  ],
})

export default router
