import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/LoginView.vue'),
    meta: { public: true }
  },
  {
    path: '/',
    component: () => import('@/views/dashboard/DashboardLayout.vue'),
    children: [
      { path: '',        name: 'Dashboard', component: () => import('@/views/dashboard/DashboardView.vue') },
      { path: 'machines',name: 'Machines',  component: () => import('@/views/machines/MachinesView.vue') },
      { path: 'alerts',  name: 'Alerts',    component: () => import('@/views/alerts/AlertsView.vue') },
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (!to.meta.public && !auth.isLoggedIn) {
    return { name: 'Login' }
  }
})

export default router
