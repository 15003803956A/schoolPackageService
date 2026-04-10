import { createRouter, createWebHistory } from 'vue-router'
import AdminLayout from '@/layouts/AdminLayoutRefined.vue'
import UserLayout from '@/layouts/UserLayout.vue'
import NotFoundPage from '@/pages/NotFoundPage.vue'
import LoginPage from '@/pages/auth/LoginPage.vue'
import RegisterPage from '@/pages/auth/RegisterPage.vue'
import AdminDashboardPage from '@/pages/admin/AdminDashboardPage.vue'
import AdminFeedbackPage from '@/pages/admin/AdminFeedbackPage.vue'
import AdminNotificationsPage from '@/pages/admin/AdminNotificationsPage.vue'
import AdminTasksPage from '@/pages/admin/AdminTasksManagerPage.vue'
import AdminUsersPage from '@/pages/admin/AdminUsersPage.vue'
import FaqCenterPage from '@/pages/user/FaqCenterPage.vue'
import MyTasksPage from '@/pages/user/MyTasksPage.vue'
import NotificationsPage from '@/pages/user/NotificationsPage.vue'
import ProfilePage from '@/pages/user/ProfilePage.vue'
import PublishTaskPage from '@/pages/user/PublishTaskPage.vue'
import TaskDetailPage from '@/pages/user/TaskDetailPage.vue'
import TaskHallPage from '@/pages/user/TaskHallPage.vue'
import { useUserStore } from '@/stores/userStore'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      redirect: () => {
        const userStore = useUserStore()

        if (!userStore.isAuthenticated) {
          return { name: 'login' }
        }

        return userStore.isAdmin ? { name: 'admin-dashboard' } : { name: 'user-hall' }
      },
    },
    {
      path: '/login',
      name: 'login',
      component: LoginPage,
      meta: { title: '登录' },
    },
    {
      path: '/register',
      name: 'register',
      component: RegisterPage,
      meta: { title: '注册' },
    },
    {
      path: '/user',
      component: UserLayout,
      meta: {
        requiresAuth: true,
        userOnly: true,
      },
      redirect: { name: 'user-hall' },
      children: [
        {
          path: 'tasks',
          name: 'user-hall',
          component: TaskHallPage,
          meta: { title: '任务大厅' },
        },
        {
          path: 'publish',
          name: 'user-publish',
          component: PublishTaskPage,
          meta: { title: '发布任务' },
        },
        {
          path: 'mine',
          name: 'user-mine',
          component: MyTasksPage,
          meta: { title: '我的任务' },
        },
        {
          path: 'profile',
          name: 'user-profile',
          component: ProfilePage,
          meta: { title: '个人信息' },
        },
        {
          path: 'tasks/:id',
          name: 'user-detail',
          component: TaskDetailPage,
          meta: { title: '任务详情' },
        },
        {
          path: 'notifications',
          name: 'user-notifications',
          component: NotificationsPage,
          meta: { title: '通知中心' },
        },
        {
          path: '_legacy-guide',
          name: 'user-guide-legacy',
          component: FaqCenterPage,
          meta: { title: '服务指南' },
        },
        {
          path: '_legacy-spots',
          name: 'user-spots-legacy',
          component: FaqCenterPage,
          meta: { title: '取件点位' },
        },
        {
          path: 'faq',
          name: 'user-faq',
          component: FaqCenterPage,
          meta: { title: '常见问题' },
        },
      ],
    },
    {
      path: '/admin',
      component: AdminLayout,
      meta: {
        requiresAuth: true,
        requiresAdmin: true,
      },
      redirect: { name: 'admin-dashboard' },
      children: [
        {
          path: 'dashboard',
          name: 'admin-dashboard',
          component: AdminDashboardPage,
          meta: { title: '管理仪表盘' },
        },
        {
          path: 'tasks',
          name: 'admin-tasks',
          component: AdminTasksPage,
          meta: { title: '任务管理' },
        },
        {
          path: 'notifications',
          name: 'admin-notifications',
          component: AdminNotificationsPage,
          meta: { title: '通知管理' },
        },
        {
          path: 'users',
          name: 'admin-users',
          component: AdminUsersPage,
          meta: { title: '用户管理' },
        },
        {
          path: 'feedback',
          name: 'admin-feedback',
          component: AdminFeedbackPage,
          meta: { title: '运营指南' },
        },
      ],
    },
    {
      path: '/:pathMatch(.*)*',
      name: 'not-found',
      component: NotFoundPage,
      meta: { title: '页面未找到' },
    },
  ],
})

router.beforeEach(async (to) => {
  const userStore = useUserStore()

  if (!userStore.initialized) {
    await userStore.restoreSession()
  }

  if ((to.name === 'login' || to.name === 'register') && userStore.isAuthenticated) {
    return userStore.isAdmin ? { name: 'admin-dashboard' } : { name: 'user-hall' }
  }

  if (to.meta.requiresAuth && !userStore.isAuthenticated) {
    return {
      name: 'login',
      query: {
        redirect: to.fullPath,
      },
    }
  }

  if (to.meta.requiresAdmin && !userStore.isAdmin) {
    return { name: 'user-hall' }
  }

  if (to.meta.userOnly && userStore.isAdmin) {
    return { name: 'admin-dashboard' }
  }

  return true
})

router.afterEach((to) => {
  document.title = to.meta.title ? `${to.meta.title} | 校园快递代取` : '校园快递代取'
})

export default router
