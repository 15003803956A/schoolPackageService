<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import StatCard from '@/components/StatCard.vue'
import { USER_STATUS_LABELS, type User } from '@/types'
import { useAdminStore } from '@/stores/adminStore'
import { formatDateTime } from '@/utils/format'

const adminStore = useAdminStore()
const keyword = ref('')

const filteredUsers = computed(() => {
  const query = keyword.value.trim().toLowerCase()

  return adminStore.users.filter((user) => {
    if (!query) {
      return true
    }

    return [user.username, user.email].join(' ').toLowerCase().includes(query)
  })
})

const statCards = computed(() => [
  {
    title: '用户总数',
    value: adminStore.statistics.totalUsers,
    summary: '平台注册用户数量',
    accent: 'mint' as const,
  },
  {
    title: '正常账号',
    value: adminStore.statistics.activeUsers,
    summary: '当前可登录并可操作的用户',
    accent: 'sky' as const,
  },
  {
    title: '停用账号',
    value: adminStore.statistics.disabledUsers,
    summary: '已被管理员停用的账号',
    accent: 'coral' as const,
  },
])

function roleLabel(user: User) {
  return user.username === 'admin' ? '管理员' : '普通用户'
}

async function toggleStatus(user: User) {
  const nextStatus = user.status === 'active' ? 'disabled' : 'active'
  const actionText = nextStatus === 'disabled' ? '停用' : '启用'

  try {
    await ElMessageBox.confirm(`确认${actionText}账号“${user.username}”吗？`, `${actionText}账号`, {
      type: nextStatus === 'disabled' ? 'warning' : 'info',
    })
    await adminStore.setUserStatus(user.id, nextStatus)
    ElMessage.success(`已${actionText}该账号`)
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error instanceof Error ? error.message : '操作失败')
    }
  }
}

onMounted(() => {
  void Promise.all([adminStore.fetchUsers(), adminStore.fetchStatistics()])
})
</script>

<template>
  <div class="page-stack">
    <section class="metric-grid">
      <StatCard
        v-for="item in statCards"
        :key="item.title"
        :title="item.title"
        :value="item.value"
        :summary="item.summary"
        :accent="item.accent"
      />
    </section>

    <section class="surface-card page-panel">
      <div class="table-toolbar">
      <div class="section-title">
        <div>
          <h2>用户管理</h2>
        </div>
      </div>

        <div class="actions">
          <el-input v-model="keyword" placeholder="搜索用户名或邮箱" :prefix-icon="Search" clearable />
        </div>
      </div>

      <el-table :data="filteredUsers" stripe>
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="email" label="邮箱" min-width="220" />
        <el-table-column label="角色" width="110">
          <template #default="{ row }">
            <el-tag :type="row.username === 'admin' ? 'warning' : ''" effect="plain">
              {{ roleLabel(row) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="row.status === 'active' ? 'success' : 'danger'" effect="light">
              {{ USER_STATUS_LABELS[row.status as keyof typeof USER_STATUS_LABELS] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" min-width="150">
          <template #default="{ row }">
            {{ formatDateTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button
              size="small"
              :type="row.status === 'active' ? 'danger' : 'success'"
              plain
              :disabled="row.username === 'admin'"
              @click="toggleStatus(row)"
            >
              {{ row.status === 'active' ? '停用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>

<style scoped>
.page-panel {
  padding: 24px;
}

@media (max-width: 640px) {
  .page-panel {
    padding: 20px;
  }
}
</style>
