<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRoute, useRouter } from 'vue-router'
import { TASK_STATUS_LABELS } from '@/types'
import { useTaskStore } from '@/stores/taskStore'
import { useUserStore } from '@/stores/userStore'
import { formatDateTime, formatReward, getDeadlineHint } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const taskStore = useTaskStore()
const userStore = useUserStore()

const taskId = computed(() => String(route.params.id))
const task = computed(() => taskStore.getTaskById(taskId.value))

const canClaim = computed(() => {
  return task.value?.status === 'open' && task.value.publisherId !== userStore.currentUser?.id
})

const canComplete = computed(() => {
  return task.value?.status === 'claimed' && task.value.assigneeId === userStore.currentUser?.id
})

const canDelete = computed(() => {
  return task.value?.status === 'open' && task.value.publisherId === userStore.currentUser?.id
})

onMounted(() => {
  void taskStore.fetchTasks()
})

async function handleClaim() {
  if (!task.value) {
    return
  }

  try {
    await taskStore.claimTask(task.value.id)
    ElMessage.success('接单成功')
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '接单失败')
  }
}

async function handleComplete() {
  if (!task.value) {
    return
  }

  try {
    await taskStore.completeTask(task.value.id)
    ElMessage.success('任务已完成')
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '操作失败')
  }
}

async function handleDelete() {
  if (!task.value) {
    return
  }

  try {
    await ElMessageBox.confirm(`确认删除任务“${task.value.title}”吗？`, '删除任务', {
      type: 'warning',
    })
    await taskStore.deleteTask(task.value.id)
    ElMessage.success('任务已删除')
    await router.push('/user/mine')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error instanceof Error ? error.message : '删除失败')
    }
  }
}

async function copyContact() {
  if (!task.value?.contact) {
    return
  }

  try {
    await navigator.clipboard.writeText(task.value.contact)
    ElMessage.success('联系方式已复制')
  } catch {
    ElMessage.warning('当前环境不支持自动复制，请手动查看')
  }
}
</script>

<template>
  <div v-if="task" class="page-stack">
    <section class="surface-card hero-card">
      <div class="hero-head">
        <div>
          <p class="eyebrow">Task Detail</p>
          <h2>{{ task.title }}</h2>
          <p class="hero-copy">{{ getDeadlineHint(task.deadline) }}</p>
        </div>
        <div class="hero-actions">
          <el-tag effect="light" :type="task.status === 'completed' ? 'success' : task.status === 'claimed' ? 'warning' : ''">
            {{ TASK_STATUS_LABELS[task.status] }}
          </el-tag>
          <div class="reward-chip">{{ formatReward(task.reward) }}</div>
        </div>
      </div>
    </section>

    <div class="split-grid">
      <section class="surface-card detail-card">
        <div class="section-title">
          <div>
            <h3>任务信息</h3>
            <p>完整展示取件、送达、联系和状态字段。</p>
          </div>
        </div>

        <div class="detail-grid">
          <div class="detail-item">
            <span>取件位置</span>
            <strong>{{ task.pickupLocation }}</strong>
          </div>
          <div class="detail-item">
            <span>取件码</span>
            <strong>{{ task.pickupCode }}</strong>
          </div>
          <div class="detail-item">
            <span>送达位置</span>
            <strong>{{ task.deliveryLocation }}</strong>
          </div>
          <div class="detail-item">
            <span>发布时间</span>
            <strong>{{ formatDateTime(task.createdAt) }}</strong>
          </div>
          <div class="detail-item">
            <span>截止时间</span>
            <strong>{{ formatDateTime(task.deadline) }}</strong>
          </div>
          <div class="detail-item">
            <span>发布人</span>
            <strong>{{ task.publisherName }}</strong>
          </div>
          <div class="detail-item">
            <span>接单人</span>
            <strong>{{ task.assigneeName || '暂未接单' }}</strong>
          </div>
        </div>

        <div class="description-block">
          <span>补充说明</span>
          <p>{{ task.description || '发布者没有补充说明。' }}</p>
        </div>
      </section>

      <aside class="surface-card action-card">
        <div class="section-title">
          <div>
            <h3>联系与操作</h3>
            <p>任务状态会实时同步到本地 Mock 数据。</p>
          </div>
        </div>

        <div class="contact-box">
          <span>联系发布者</span>
          <strong>{{ task.contact }}</strong>
          <el-button plain @click="copyContact">复制联系方式</el-button>
        </div>

        <div class="action-stack">
          <el-button v-if="canClaim" type="primary" size="large" @click="handleClaim">
            立即接单
          </el-button>
          <el-button v-if="canComplete" type="success" size="large" @click="handleComplete">
            标记完成
          </el-button>
          <el-button v-if="canDelete" type="danger" plain size="large" @click="handleDelete">
            删除任务
          </el-button>
          <el-button plain size="large" @click="router.push('/user/mine')">查看我的任务</el-button>
        </div>
      </aside>
    </div>
  </div>

  <section v-else class="surface-card empty-wrap">
    <el-empty description="没有找到这个任务，可能已经被删除。" />
    <div class="empty-actions">
      <el-button type="primary" @click="router.push('/user/tasks')">返回任务大厅</el-button>
    </div>
  </section>
</template>

<style scoped>
.hero-card,
.detail-card,
.action-card {
  padding: 28px;
}

.hero-head {
  display: flex;
  justify-content: space-between;
  gap: 18px;
}

.eyebrow {
  margin: 0 0 12px;
  color: var(--brand-deep);
  letter-spacing: 0.16em;
  text-transform: uppercase;
  font-size: 12px;
}

.hero-head h2 {
  margin: 0 0 10px;
  font-size: 34px;
}

.hero-copy {
  margin: 0;
  color: var(--muted);
}

.hero-actions {
  display: flex;
  align-items: flex-start;
  gap: 12px;
}

.reward-chip {
  padding: 10px 14px;
  border-radius: 999px;
  background: rgba(255, 249, 239, 0.94);
  color: #b26b00;
  font-weight: 700;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(190px, 1fr));
  gap: 16px;
}

.detail-item,
.contact-box {
  padding: 18px;
  border-radius: 20px;
  background: rgba(245, 255, 252, 0.88);
}

.detail-item span,
.contact-box span,
.description-block span {
  display: block;
  margin-bottom: 8px;
  color: var(--muted);
}

.detail-item strong,
.contact-box strong {
  color: var(--ink);
}

.description-block {
  margin-top: 18px;
  padding: 18px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.82);
}

.description-block p {
  margin: 0;
  color: var(--muted);
  line-height: 1.75;
}

.action-card {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.contact-box {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.action-stack {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.empty-actions {
  display: flex;
  justify-content: center;
  margin-top: 16px;
}

@media (max-width: 720px) {
  .hero-card,
  .detail-card,
  .action-card {
    padding: 20px;
  }

  .hero-head {
    flex-direction: column;
  }

  .hero-actions {
    align-items: center;
  }
}
</style>
