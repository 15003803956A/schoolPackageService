<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useNotificationStore } from '@/stores/notificationStore'
import { useUserStore } from '@/stores/userStore'
import { formatDateTime } from '@/utils/format'

const notificationStore = useNotificationStore()
const userStore = useUserStore()

const notifications = computed(() => notificationStore.notifications)

onMounted(async () => {
  const userId = userStore.currentUser?.id ?? ''

  await notificationStore.initializeForUser(userId)
  notificationStore.markAllAsRead()
})
</script>

<template>
  <section class="surface-card page-panel">
    <div class="section-title">
      <div>
        <h2>通知中心</h2>
      </div>
    </div>

    <div v-if="notifications.length" class="notice-list">
      <article v-for="item in notifications" :key="item.id" class="notice-item">
        <div class="notice-head">
          <span class="notice-time">{{ formatDateTime(item.publishAt) }}</span>
          <el-tag effect="plain" type="info">平台通知</el-tag>
        </div>
        <p class="notice-content">{{ item.content }}</p>
      </article>
    </div>

    <div v-else class="empty-wrap">
      <el-empty description="暂时还没有通知消息。" />
    </div>
  </section>
</template>

<style scoped>
.page-panel {
  padding: 28px;
}

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.notice-item {
  padding: 20px;
  border-radius: 22px;
  background: linear-gradient(180deg, rgba(246, 255, 252, 0.95), rgba(239, 250, 247, 0.95));
  border: 1px solid rgba(95, 182, 167, 0.16);
}

.notice-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
}

.notice-time {
  color: var(--muted);
  font-size: 14px;
}

.notice-content {
  margin: 0;
  color: var(--ink);
  line-height: 1.8;
}

@media (max-width: 640px) {
  .page-panel {
    padding: 20px;
  }

  .notice-head {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
