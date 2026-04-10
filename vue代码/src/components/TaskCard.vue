<script setup lang="ts">
import { computed } from 'vue'
import { Clock, Location, Money, User as UserIcon } from '@element-plus/icons-vue'
import { TASK_STATUS_LABELS, type Task } from '@/types'
import { formatDateTime, formatReward, getDeadlineHint } from '@/utils/format'

const props = withDefaults(
  defineProps<{
    task: Task
    currentUserId?: string
    showPublisher?: boolean
    showAssignee?: boolean
    allowDelete?: boolean
    readonly?: boolean
    muted?: boolean
  }>(),
  {
    showPublisher: true,
    showAssignee: true,
    allowDelete: false,
    readonly: false,
    muted: false,
  },
)

const emit = defineEmits<{
  view: [taskId: string]
  claim: [taskId: string]
  complete: [taskId: string]
  delete: [taskId: string]
}>()

const canClaim = computed(() => {
  return props.task.status === 'open' && !!props.currentUserId && props.currentUserId !== props.task.publisherId
})

const canComplete = computed(() => {
  return props.task.status === 'claimed' && props.task.assigneeId === props.currentUserId
})

const canDelete = computed(() => {
  return props.allowDelete && props.task.status === 'open' && props.task.publisherId === props.currentUserId
})

const isReadonlyCompleted = computed(() => {
  return props.readonly || (props.task.status === 'completed' && props.currentUserId === props.task.publisherId)
})

const statusType = computed(() => {
  if (props.task.status === 'completed') {
    return 'success'
  }

  if (props.task.status === 'claimed') {
    return 'warning'
  }

  return ''
})
</script>

<template>
  <el-card
    :class="['task-card', { 'is-muted': muted || isReadonlyCompleted, 'is-readonly': isReadonlyCompleted }]"
    :shadow="muted || isReadonlyCompleted ? 'never' : 'hover'"
  >
    <div class="card-head">
      <div>
        <div class="headline-row">
          <h3>{{ task.title }}</h3>
          <el-tag :type="statusType" effect="light">
            {{ TASK_STATUS_LABELS[task.status] }}
          </el-tag>
        </div>
        <p class="subtitle">{{ getDeadlineHint(task.deadline) }}</p>
      </div>
      <div class="reward-chip">{{ formatReward(task.reward) }}</div>
    </div>

    <div class="detail-list">
      <div class="detail-item">
        <el-icon><Location /></el-icon>
        <div>
          <span>取件位置</span>
          <strong>{{ task.pickupLocation }}</strong>
        </div>
      </div>

      <div class="detail-item">
        <el-icon><Location /></el-icon>
        <div>
          <span>取件码</span>
          <strong>{{ task.pickupCode }}</strong>
        </div>
      </div>

      <div class="detail-item">
        <el-icon><Location /></el-icon>
        <div>
          <span>送达位置</span>
          <strong>{{ task.deliveryLocation }}</strong>
        </div>
      </div>

      <div class="detail-item">
        <el-icon><Clock /></el-icon>
        <div>
          <span>截止时间</span>
          <strong>{{ formatDateTime(task.deadline) }}</strong>
        </div>
      </div>

      <div v-if="showPublisher" class="detail-item">
        <el-icon><UserIcon /></el-icon>
        <div>
          <span>发布人</span>
          <strong>{{ task.publisherName }}</strong>
        </div>
      </div>

      <div v-if="showAssignee && task.assigneeName" class="detail-item">
        <el-icon><UserIcon /></el-icon>
        <div>
          <span>接单人</span>
          <strong>{{ task.assigneeName }}</strong>
        </div>
      </div>

      <div class="detail-item">
        <el-icon><Money /></el-icon>
        <div>
          <span>联系方式</span>
          <strong>{{ task.contact }}</strong>
        </div>
      </div>
    </div>

    <p class="description">{{ task.description || '发布者没有补充更多说明。' }}</p>

    <p v-if="isReadonlyCompleted" class="readonly-note">该任务已完成，当前仅保留记录展示。</p>

    <div v-if="!isReadonlyCompleted" class="actions">
      <el-button plain @click="emit('view', task.id)">查看详情</el-button>
      <el-button v-if="canDelete" type="danger" plain @click="emit('delete', task.id)">
        删除任务
      </el-button>
      <el-button v-if="canClaim" type="primary" @click="emit('claim', task.id)">
        立即接单
      </el-button>
      <el-button v-if="canComplete" type="success" @click="emit('complete', task.id)">
        标记完成
      </el-button>
    </div>
  </el-card>
</template>

<style scoped>
.task-card {
  border-radius: 24px;
  border: 1px solid rgba(95, 182, 167, 0.18);
}

.task-card.is-muted {
  border-color: rgba(160, 172, 170, 0.22);
  background: linear-gradient(180deg, rgba(250, 250, 250, 0.96), rgba(242, 245, 244, 0.96));
}

.card-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 18px;
}

.headline-row {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.headline-row h3 {
  margin: 0;
  font-size: 20px;
  color: var(--ink);
}

.subtitle {
  margin: 0;
  color: var(--muted);
}

.reward-chip {
  flex-shrink: 0;
  padding: 10px 14px;
  border-radius: 999px;
  background: linear-gradient(135deg, rgba(95, 182, 167, 0.16), rgba(126, 197, 235, 0.18));
  color: var(--brand-deep);
  font-weight: 700;
}

.detail-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(210px, 1fr));
  gap: 14px;
  margin: 18px 0;
}

.detail-item {
  display: flex;
  gap: 10px;
  align-items: flex-start;
  padding: 14px;
  border-radius: 18px;
  background: rgba(244, 255, 252, 0.78);
}

.detail-item .el-icon {
  margin-top: 2px;
  color: var(--brand);
}

.detail-item span {
  display: block;
  margin-bottom: 4px;
  color: var(--muted);
  font-size: 13px;
}

.detail-item strong {
  color: var(--ink);
}

.description {
  margin: 0;
  color: var(--muted);
  line-height: 1.7;
}

.readonly-note {
  margin: 18px 0 0;
  color: #8b9592;
  font-size: 14px;
}

.actions {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 18px;
}

.is-readonly .headline-row h3,
.is-readonly .detail-item strong,
.is-readonly .reward-chip {
  color: #6f7b78;
}

.is-readonly .subtitle,
.is-readonly .description,
.is-readonly .detail-item span {
  color: #96a19d;
}

.is-readonly .reward-chip {
  background: rgba(226, 231, 229, 0.9);
}

.is-readonly .detail-item {
  background: rgba(243, 246, 245, 0.9);
}

.is-readonly .detail-item .el-icon {
  color: #a3afab;
}

@media (max-width: 640px) {
  .card-head {
    flex-direction: column;
  }

  .reward-chip {
    align-self: flex-start;
  }

  .actions {
    justify-content: stretch;
  }

  .actions :deep(.el-button) {
    flex: 1;
  }
}
</style>
