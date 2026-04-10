<script setup lang="ts">
import { Bell, DataAnalysis, List, Management, SwitchButton, User } from '@element-plus/icons-vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/userStore'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const navItems = [
  { path: '/admin/dashboard', label: '仪表盘', icon: DataAnalysis },
  { path: '/admin/tasks', label: '任务管理', icon: List },
  { path: '/admin/notifications', label: '通知管理', icon: Bell },
  { path: '/admin/users', label: '用户管理', icon: User },
  { path: '/admin/feedback', label: '问题反馈', icon: Bell },
]

function isActive(path: string) {
  return route.path === path || route.path.startsWith(`${path}/`)
}

function handleLogout() {
  userStore.logout()
  void router.push('/login')
}
</script>

<template>
  <div class="page-container admin-layout">
    <aside class="surface-card sidebar fade-up">
      <div class="sidebar-brand">
        <div class="brand-icon" aria-hidden="true">
          <el-icon><Management /></el-icon>
        </div>
        <div>
          <h1>管理员</h1>
          <p>任务与用户管理中心</p>
        </div>
      </div>

      <nav class="sidebar-nav">
        <RouterLink
          v-for="item in navItems"
          :key="item.path"
          :to="item.path"
          :class="['sidebar-link', { active: isActive(item.path) }]"
        >
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </RouterLink>
      </nav>

      <div class="sidebar-footer">
        <div class="admin-badge">
          <span>当前身份</span>
          <strong>管理员</strong>
        </div>
        <el-button plain @click="handleLogout">
          <el-icon><SwitchButton /></el-icon>
          退出登录
        </el-button>
      </div>
    </aside>

    <section class="admin-main">
      <header class="surface-card top-panel fade-up">
        <div>
          <p class="eyebrow">管理工作台</p>
          <h2>掌控任务节奏，保持平台状态清晰可见。</h2>
        </div>
        <el-tag type="warning" effect="plain">仅管理员可见</el-tag>
      </header>

      <RouterView />
    </section>
  </div>
</template>

<style scoped>
.admin-layout {
  display: grid;
  grid-template-columns: 280px 1fr;
  gap: 22px;
  padding: 24px 0 40px;
}

.sidebar {
  display: flex;
  flex-direction: column;
  gap: 22px;
  padding: 24px;
}

.sidebar-brand {
  display: flex;
  gap: 14px;
  align-items: center;
}

.brand-icon {
  display: grid;
  place-items: center;
  width: 64px;
  height: 64px;
  border-radius: 22px;
  background: linear-gradient(135deg, #5daea0 0%, #88d3cb 52%, #f3ce71 100%);
  color: white;
  font-size: 30px;
  box-shadow: 0 18px 36px rgba(90, 174, 160, 0.2);
}

.sidebar-brand h1 {
  margin: 0 0 6px;
  font-size: 24px;
}

.sidebar-brand p,
.admin-badge span {
  margin: 0;
  color: var(--muted);
}

.sidebar-nav {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.sidebar-link {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 16px;
  border-radius: 18px;
  color: var(--muted);
  transition: all 0.2s ease;
}

.sidebar-link:hover,
.sidebar-link.active {
  color: var(--brand-deep);
  background: rgba(237, 251, 247, 0.9);
}

.sidebar-footer {
  display: flex;
  flex-direction: column;
  gap: 14px;
  margin-top: auto;
}

.admin-badge {
  padding: 16px;
  border-radius: 18px;
  background: rgba(245, 255, 252, 0.9);
}

.admin-badge strong {
  display: block;
  margin-top: 6px;
}

.admin-main {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.top-panel {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  padding: 24px 28px;
}

.eyebrow {
  margin: 0 0 10px;
  letter-spacing: 0.18em;
  font-size: 12px;
  color: var(--brand-deep);
}

.top-panel h2 {
  margin: 0;
  font-size: 30px;
}

@media (max-width: 980px) {
  .admin-layout {
    grid-template-columns: 1fr;
  }

  .sidebar {
    padding: 20px;
  }

  .sidebar-nav {
    flex-direction: row;
    flex-wrap: wrap;
  }

  .sidebar-link {
    flex: 1 1 180px;
  }
}

@media (max-width: 640px) {
  .top-panel {
    flex-direction: column;
    align-items: flex-start;
  }

  .top-panel h2 {
    font-size: 25px;
  }
}
</style>
