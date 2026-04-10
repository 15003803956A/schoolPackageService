<script setup lang="ts">
import { computed, watch } from 'vue'
import { ArrowRight, Bell, Box, House, Plus, SwitchButton } from '@element-plus/icons-vue'
import { useRoute, useRouter } from 'vue-router'
import { useNotificationStore } from '@/stores/notificationStore'
import { useUserStore } from '@/stores/userStore'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const notificationStore = useNotificationStore()

const navItems = [
  { path: '/user/tasks', label: '任务大厅', icon: House },
  { path: '/user/publish', label: '发布任务', icon: Plus },
  { path: '/user/mine', label: '我的任务', icon: Box },
]

const userLabel = computed(() => userStore.currentUser?.username ?? '同学')
const extendedNavItems = computed(() => {
  return [
    ...navItems,
    { path: '/user/notifications', label: '通知', icon: Bell },
    { path: '/user/faq', label: '常见问题', icon: Bell },
  ]
})

watch(
  () => userStore.currentUser?.id ?? '',
  (userId) => {
    if (!userId) {
      notificationStore.resetReadState()
      return
    }

    void notificationStore.initializeForUser(userId)
  },
  { immediate: true },
)

watch(
  () => route.fullPath,
  () => {
    if (route.path.startsWith('/user') && userStore.currentUser?.id) {
      void notificationStore.fetchNotifications()
    }
  },
)

function isActive(path: string) {
  return route.path === path || route.path.startsWith(`${path}/`)
}

function handleLogout() {
  userStore.logout()
  notificationStore.resetReadState()
  void router.push('/login')
}

function openProfile() {
  void router.push('/user/profile')
}

function showUnreadDot(path: string) {
  return path === '/user/notifications' && notificationStore.hasUnread
}
</script>

<template>
  <div class="page-container user-layout">
    <section class="surface-card header-panel fade-up">
      <div class="brand-wrap">
        <div class="brand-mark">取</div>
        <div>
          <h1>校园快递代取</h1>
        </div>
      </div>

      <div class="header-meta">
        <el-tag type="success" effect="plain">学生端</el-tag>
        <button class="user-badge" type="button" @click="openProfile">
          <span>{{ userLabel }}</span>
          <el-icon><ArrowRight /></el-icon>
        </button>
        <el-button plain @click="handleLogout">
          <el-icon><SwitchButton /></el-icon>
          退出
        </el-button>
      </div>
    </section>

    <nav class="nav-row fade-up">
      <RouterLink
        v-for="item in extendedNavItems"
        :key="item.path"
        :to="item.path"
        :class="['pill-link', { active: isActive(item.path) }]"
      >
        <el-icon><component :is="item.icon" /></el-icon>
        <span class="nav-label">{{ item.label }}</span>
        <span v-if="showUnreadDot(item.path)" class="nav-dot" />
      </RouterLink>
    </nav>

    <main class="layout-main fade-up">
      <RouterView />
    </main>
  </div>
</template>

<style scoped>
.user-layout {
  display: flex;
  flex-direction: column;
  gap: 22px;
  padding: 24px 0 40px;
}

.header-panel {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  padding: 26px 30px;
}

.brand-wrap {
  display: flex;
  align-items: center;
  gap: 18px;
}

.brand-mark {
  display: grid;
  place-items: center;
  width: 64px;
  height: 64px;
  border-radius: 22px;
  background: linear-gradient(135deg, #63c3af, #8fd4ee);
  color: white;
  font-size: 28px;
  font-weight: 700;
  box-shadow: 0 16px 28px rgba(95, 182, 167, 0.28);
}

.brand-wrap h1 {
  margin: 0;
  font-size: 28px;
}

.header-meta {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}

.user-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.88);
  color: var(--brand-deep);
  font-weight: 600;
  border: 1px solid rgba(95, 182, 167, 0.14);
  cursor: pointer;
  transition: all 0.2s ease;
}

.user-badge:hover {
  transform: translateY(-1px);
  box-shadow: 0 10px 22px rgba(95, 182, 167, 0.14);
}

.nav-row {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.nav-row .pill-link {
  position: relative;
  gap: 8px;
}

.nav-label {
  position: relative;
}

.nav-dot {
  width: 8px;
  height: 8px;
  border-radius: 999px;
  background: #ff5a5f;
  box-shadow: 0 0 0 3px rgba(255, 90, 95, 0.14);
}

.layout-main {
  display: flex;
  flex-direction: column;
}

@media (max-width: 900px) {
  .header-panel {
    flex-direction: column;
    align-items: flex-start;
  }
}

@media (max-width: 640px) {
  .header-panel {
    padding: 22px 20px;
  }

  .brand-wrap {
    align-items: flex-start;
  }
}
</style>
