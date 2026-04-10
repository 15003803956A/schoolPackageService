<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import TaskCard from '@/components/TaskCard.vue'
import { formatDateTime, formatReward } from '@/utils/format'
import { useTaskStore } from '@/stores/taskStore'
import { useUserStore } from '@/stores/userStore'

const router = useRouter()
const taskStore = useTaskStore()
const userStore = useUserStore()

const activeTab = ref('published')

const userId = computed(() => userStore.currentUser?.id ?? '')
const publishedTasks = computed(() => taskStore.getPublishedTasks(userId.value))
const acceptedTasks = computed(() => taskStore.getAcceptedTasks(userId.value))
const completedTasks = computed(() => taskStore.getCompletedTasks(userId.value))

onMounted(() => {
  void taskStore.fetchTasks()
})

function openDetail(taskId: string) {
  void router.push({ name: 'user-detail', params: { id: taskId } })
}

async function handleComplete(taskId: string) {
  try {
    await taskStore.completeTask(taskId)
    ElMessage.success('任务已标记完成')
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '操作失败')
  }
}

async function handleDelete(taskId: string) {
  const task = taskStore.getTaskById(taskId)

  if (!task) {
    return
  }

  try {
    await ElMessageBox.confirm(`确认删除任务“${task.title}”吗？`, '删除任务', {
      type: 'warning',
    })
    await taskStore.deleteTask(taskId)
    ElMessage.success('任务已删除')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error instanceof Error ? error.message : '删除失败')
    }
  }
}
</script>

<template>
  <section class="surface-card page-panel">
    <div class="section-title">
      <div>
        <h2>我的任务</h2>
      </div>
    </div>

    <el-tabs v-model="activeTab" class="task-tabs">
      <el-tab-pane :label="`已发布 (${publishedTasks.length})`" name="published">
        <div v-if="publishedTasks.length" class="responsive-grid">
          <TaskCard
            v-for="task in publishedTasks"
            :key="task.id"
            :task="task"
            :current-user-id="userStore.currentUser?.id"
            allow-delete
            @view="openDetail"
            @delete="handleDelete"
          />
        </div>
        <div v-else class="empty-wrap">
          <el-empty description="你还没有发布任务，去发一个试试。" />
        </div>
      </el-tab-pane>

      <el-tab-pane :label="`已接取 (${acceptedTasks.length})`" name="accepted">
        <div v-if="acceptedTasks.length" class="responsive-grid">
          <TaskCard
            v-for="task in acceptedTasks"
            :key="task.id"
            :task="task"
            :current-user-id="userStore.currentUser?.id"
            @view="openDetail"
            @complete="handleComplete"
          />
        </div>
        <div v-else class="empty-wrap">
          <el-empty description="暂时还没有接取中的任务。" />
        </div>
      </el-tab-pane>

      <el-tab-pane :label="`已完成 (${completedTasks.length})`" name="completed">
        <div v-if="completedTasks.length" class="completed-list">
          <article
            v-for="task in completedTasks"
            :key="task.id"
            class="completed-row"
          >
            <div class="completed-main">
              <h3>{{ task.title }}</h3>
              <p>{{ task.pickupLocation }} -> {{ task.deliveryLocation }}</p>
            </div>

            <div class="completed-meta">
              <span class="meta-pill">发布：{{ task.publisherName }}</span>
              <span class="meta-pill">接取：{{ task.assigneeName || '-' }}</span>
              <span class="meta-pill">取件码：{{ task.pickupCode }}</span>
              <span class="meta-pill">完成：{{ formatDateTime(task.completedAt || task.updatedAt) }}</span>
              <span class="meta-pill reward">{{ formatReward(task.reward) }}</span>
            </div>

            <div class="completed-actions">
              <el-button plain @click="openDetail(task.id)">查看详情</el-button>
            </div>
          </article>
        </div>
        <div v-else class="empty-wrap">
          <el-empty description="完成记录还为空，去接个顺路单吧。" />
        </div>
      </el-tab-pane>
    </el-tabs>
  </section>
</template>

<style scoped>
.page-panel {
  padding: 28px;
}

.task-tabs :deep(.el-tabs__header) {
  margin-bottom: 20px;
}

.completed-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.completed-row {
  display: grid;
  grid-template-columns: minmax(0, 1.35fr) minmax(0, 1.25fr) auto;
  align-items: center;
  gap: 16px;
  padding: 18px 20px;
  border-radius: 20px;
  border: 1px solid rgba(170, 180, 177, 0.22);
  background: linear-gradient(180deg, rgba(248, 249, 249, 0.96), rgba(241, 243, 243, 0.96));
}

.completed-main {
  min-width: 0;
}

.completed-main h3 {
  margin: 0 0 8px;
  font-size: 18px;
  color: #5e6b67;
}

.completed-main p {
  margin: 0;
  color: #8b9592;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.completed-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.meta-pill {
  display: inline-flex;
  align-items: center;
  min-height: 36px;
  padding: 8px 12px;
  border-radius: 999px;
  background: rgba(230, 234, 233, 0.92);
  color: #75817d;
  font-size: 13px;
}

.meta-pill.reward {
  color: #63716d;
  font-weight: 700;
}

.completed-actions {
  display: flex;
  justify-content: flex-end;
}

@media (max-width: 640px) {
  .page-panel {
    padding: 20px;
  }
}

@media (max-width: 900px) {
  .completed-row {
    grid-template-columns: 1fr;
    align-items: flex-start;
  }

  .completed-actions {
    width: 100%;
    justify-content: flex-start;
  }
}
</style>
