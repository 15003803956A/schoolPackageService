<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import StatCard from '@/components/StatCard.vue'
import TaskCard from '@/components/TaskCard.vue'
import { useTaskStore } from '@/stores/taskStore'
import { useUserStore } from '@/stores/userStore'

const router = useRouter()
const taskStore = useTaskStore()
const userStore = useUserStore()

const keyword = ref('')

const filteredTasks = computed(() => {
  return taskStore.openTasks.filter((task) => {
    const query = keyword.value.trim().toLowerCase()
    const matchKeyword =
      !query ||
      [
        task.title,
        task.pickupLocation,
        task.pickupCode,
        task.deliveryLocation,
        task.publisherName,
        task.description,
      ]
        .join(' ')
        .toLowerCase()
        .includes(query)

    return matchKeyword
  })
})

const stats = computed(() => {
  const tasks = taskStore.sortedTasks

  return [
    {
      title: '待接任务',
      value: tasks.filter((task) => task.status === 'open').length,
      summary: '现在就能接单的任务数量',
      accent: 'mint' as const,
    },
    {
      title: '进行中',
      value: tasks.filter((task) => task.status === 'claimed').length,
      summary: '已经被接取、仍在配送中的任务',
      accent: 'sky' as const,
    },
    {
      title: '已完成',
      value: tasks.filter((task) => task.status === 'completed').length,
      summary: '最近已完成的互助记录',
      accent: 'sand' as const,
    },
  ]
})

onMounted(() => {
  void taskStore.fetchTasks()
})

function openDetail(taskId: string) {
  void router.push({ name: 'user-detail', params: { id: taskId } })
}

async function handleClaim(taskId: string) {
  try {
    await taskStore.claimTask(taskId)
    ElMessage.success('接单成功，已进入“我的任务”')
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '接单失败')
  }
}

</script>

<template>
  <div class="page-stack">
    <section class="metric-grid">
      <StatCard
        v-for="item in stats"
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
            <h2>任务大厅</h2>
          </div>
        </div>

        <div class="actions">
          <el-input
            v-model="keyword"
            placeholder="搜索地点、发布人或关键词"
            :prefix-icon="Search"
            clearable
          />
        </div>
      </div>

      <div v-if="filteredTasks.length" class="responsive-grid">
        <TaskCard
          v-for="task in filteredTasks"
          :key="task.id"
          :task="task"
          :current-user-id="userStore.currentUser?.id"
          @view="openDetail"
          @claim="handleClaim"
        />
      </div>

      <div v-else class="empty-wrap">
        <el-empty description="当前筛选条件下暂无任务，换个关键词试试。" />
      </div>
    </section>
  </div>
</template>

<style scoped>
.page-panel {
  padding: 28px;
}

@media (max-width: 640px) {
  .page-panel {
    padding: 20px;
  }
}
</style>
