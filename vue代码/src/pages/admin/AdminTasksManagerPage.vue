<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import {
  Calendar,
  Location,
  Money,
  Search,
  Tickets,
  UserFilled,
} from '@element-plus/icons-vue'
import type { Task, TaskStatus } from '@/types'
import { TASK_STATUS_LABELS } from '@/types'
import { useTaskStore } from '@/stores/taskStore'
import { DATE_TIME_INPUT_FORMAT, formatDateTime, toLocalDateTimeValue } from '@/utils/format'

type StatusFilter = 'all' | TaskStatus

const taskStore = useTaskStore()

const keyword = ref('')
const status = ref<StatusFilter>('all')
const dialogVisible = ref(false)
const saving = ref(false)
const currentTaskId = ref('')
const editFormRef = ref<FormInstance>()

const editForm = reactive({
  title: '',
  pickupLocation: '',
  pickupCode: '',
  deliveryLocation: '',
  contact: '',
  deadline: '',
  reward: 1,
  description: '',
})

const rules: FormRules<typeof editForm> = {
  title: [{ required: true, message: '请输入任务标题', trigger: 'blur' }],
  pickupLocation: [{ required: true, message: '请输入取件位置', trigger: 'blur' }],
  pickupCode: [{ required: true, message: '请输入取件码', trigger: 'blur' }],
  deliveryLocation: [{ required: true, message: '请输入送达位置', trigger: 'blur' }],
  contact: [{ required: true, message: '请输入联系方式', trigger: 'blur' }],
}

const filteredTasks = computed(() => {
  return taskStore.sortedTasks.filter((task) => {
    const matchStatus = status.value === 'all' ? true : task.status === status.value
    const query = keyword.value.trim().toLowerCase()
    const matchKeyword =
      !query ||
      [
        task.title,
        task.publisherName,
        task.assigneeName ?? '',
        task.pickupLocation,
        task.pickupCode,
        task.deliveryLocation,
      ]
        .join(' ')
        .toLowerCase()
        .includes(query)

    return matchStatus && matchKeyword
  })
})

const currentTask = computed(() => {
  return currentTaskId.value ? taskStore.getTaskById(currentTaskId.value) : null
})

function statusType(statusValue: TaskStatus) {
  if (statusValue === 'completed') {
    return 'success'
  }

  if (statusValue === 'claimed') {
    return 'warning'
  }

  return ''
}

function openEdit(task: Task) {
  currentTaskId.value = task.id
  editForm.title = task.title
  editForm.pickupLocation = task.pickupLocation
  editForm.pickupCode = task.pickupCode
  editForm.deliveryLocation = task.deliveryLocation
  editForm.contact = task.contact
  editForm.deadline = toLocalDateTimeValue(task.deadline)
  editForm.reward = task.reward
  editForm.description = task.description
  dialogVisible.value = true
}

async function saveEdit() {
  const valid = await editFormRef.value?.validate().catch(() => false)

  if (!valid || !currentTaskId.value) {
    return
  }

  saving.value = true

  try {
    await taskStore.updateTask(currentTaskId.value, editForm)
    ElMessage.success('任务已更新')
    dialogVisible.value = false
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '更新失败')
  } finally {
    saving.value = false
  }
}

async function handleDelete(task: Task) {
  try {
    await ElMessageBox.confirm(`确认删除任务“${task.title}”吗？`, '删除任务', {
      type: 'warning',
    })
    await taskStore.deleteTask(task.id)
    ElMessage.success('任务已删除')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error instanceof Error ? error.message : '删除失败')
    }
  }
}

async function handleForceComplete(task: Task) {
  try {
    await taskStore.forceComplete(task.id)
    ElMessage.success('任务已强制完成')
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '操作失败')
  }
}

onMounted(() => {
  void taskStore.fetchTasks()
})
</script>

<template>
  <section class="surface-card page-panel">
    <div class="table-toolbar">
      <div class="section-title">
        <div>
          <h2>任务管理</h2>
        </div>
      </div>

      <div class="actions">
        <el-input
          v-model="keyword"
          placeholder="搜索任务 / 发布人 / 地点"
          :prefix-icon="Search"
          clearable
        />
      </div>
    </div>

    <div class="filter-row">
      <el-radio-group v-model="status">
        <el-radio-button label="全部" value="all" />
        <el-radio-button label="待接单" value="open" />
        <el-radio-button label="进行中" value="claimed" />
        <el-radio-button label="已完成" value="completed" />
      </el-radio-group>
    </div>

    <el-table :data="filteredTasks" stripe>
      <el-table-column prop="title" label="任务标题" min-width="180" />
      <el-table-column label="状态" width="110">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" effect="light">
            {{ TASK_STATUS_LABELS[row.status as keyof typeof TASK_STATUS_LABELS] }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="publisherName" label="发布人" width="110" />
      <el-table-column prop="assigneeName" label="接单人" width="110" />
      <el-table-column label="截止时间" min-width="150">
        <template #default="{ row }">
          {{ formatDateTime(row.deadline) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="270" fixed="right">
        <template #default="{ row }">
          <div class="inline-actions">
            <el-button size="small" plain @click="openEdit(row)">编辑</el-button>
            <el-button
              v-if="row.status !== 'completed'"
              size="small"
              type="success"
              plain
              @click="handleForceComplete(row)"
            >
              强制完成
            </el-button>
            <el-button size="small" type="danger" plain @click="handleDelete(row)">删除</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog
      v-model="dialogVisible"
      class="admin-task-dialog"
      width="1100px"
      append-to-body
      align-center
      destroy-on-close
    >
      <template #header>
        <div class="dialog-header">
          <div>
            <h3>编辑任务</h3>
            <p>调整任务信息后，列表内容会立即同步更新。</p>
          </div>
          <el-tag v-if="currentTask" :type="statusType(currentTask.status)" effect="light">
            {{ TASK_STATUS_LABELS[currentTask.status as keyof typeof TASK_STATUS_LABELS] }}
          </el-tag>
        </div>
      </template>

      <div v-if="currentTask" class="task-overview">
        <div class="overview-card">
          <div class="overview-icon mint">
            <el-icon><UserFilled /></el-icon>
          </div>
          <div>
            <span>发布人</span>
            <strong>{{ currentTask.publisherName }}</strong>
          </div>
        </div>

        <div class="overview-card">
          <div class="overview-icon sky">
            <el-icon><UserFilled /></el-icon>
          </div>
          <div>
            <span>接单人</span>
            <strong>{{ currentTask.assigneeName || '暂未接取' }}</strong>
          </div>
        </div>

        <div class="overview-card">
          <div class="overview-icon sand">
            <el-icon><Calendar /></el-icon>
          </div>
          <div>
            <span>截止时间</span>
            <strong>{{ formatDateTime(currentTask.deadline) }}</strong>
          </div>
        </div>

        <div class="overview-card">
          <div class="overview-icon coral">
            <el-icon><Money /></el-icon>
          </div>
          <div>
            <span>当前酬劳</span>
            <strong>￥{{ currentTask.reward }}</strong>
          </div>
        </div>
      </div>

      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="rules"
        label-position="top"
        class="edit-form"
      >
        <section class="form-section">
          <div class="section-heading">
            <el-icon><Tickets /></el-icon>
            <span>基础信息</span>
          </div>

          <div class="form-grid">
            <el-form-item label="任务标题" prop="title" class="span-2">
              <el-input
                v-model="editForm.title"
                clearable
                placeholder="例如：南门快递代取，晚饭前送到宿舍"
              />
            </el-form-item>

            <el-form-item label="取件位置" prop="pickupLocation">
              <el-input
                v-model="editForm.pickupLocation"
                clearable
                placeholder="例如：东区菜鸟驿站 3 号架"
              />
            </el-form-item>

            <el-form-item label="送达位置" prop="deliveryLocation">
              <el-input
                v-model="editForm.deliveryLocation"
                clearable
                placeholder="例如：5 号宿舍楼门口"
              />
            </el-form-item>

            <el-form-item label="取件码" prop="pickupCode">
              <el-input
                v-model="editForm.pickupCode"
                clearable
                placeholder="例如：A1286 或短信中的取件码"
              />
            </el-form-item>

            <el-form-item label="联系方式" prop="contact">
              <el-input v-model="editForm.contact" clearable placeholder="微信、QQ 或手机号" />
            </el-form-item>
          </div>
        </section>

        <section class="form-section">
          <div class="section-heading">
            <el-icon><Calendar /></el-icon>
            <span>时间与酬劳</span>
          </div>

          <div class="form-grid compact">
            <el-form-item label="截止时间">
              <el-date-picker
                v-model="editForm.deadline"
                type="datetime"
                :value-format="DATE_TIME_INPUT_FORMAT"
                style="width: 100%"
              />
            </el-form-item>

            <el-form-item label="跑腿酬劳">
              <el-input-number
                v-model="editForm.reward"
                :min="1"
                :max="99"
                controls-position="right"
                style="width: 100%"
              />
            </el-form-item>
          </div>
        </section>

        <section class="form-section">
          <div class="section-heading">
            <el-icon><Location /></el-icon>
            <span>补充说明</span>
          </div>

          <el-form-item label="备注信息">
            <el-input
              v-model="editForm.description"
              type="textarea"
              :rows="4"
              maxlength="140"
              show-word-limit
              placeholder="补充包裹体积、联系偏好或交接提醒"
            />
          </el-form-item>
        </section>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="saving" @click="saveEdit">保存修改</el-button>
        </div>
      </template>
    </el-dialog>
  </section>
</template>

<style scoped>
.page-panel {
  padding: 24px;
}

.filter-row {
  margin-bottom: 18px;
}

:deep(.admin-task-dialog) {
  width: min(1100px, calc(100vw - 48px)) !important;
  max-width: none;
  margin: 0 auto;
  border-radius: 28px;
}

:deep(.admin-task-dialog .el-dialog__header) {
  padding: 28px 32px 0;
}

:deep(.admin-task-dialog .el-dialog__body) {
  padding: 20px 32px 12px;
  overflow: visible;
}

:deep(.admin-task-dialog .el-dialog__footer) {
  padding: 0 32px 28px;
}

:deep(.admin-task-dialog .el-dialog__headerbtn) {
  top: 24px;
  right: 24px;
}

.dialog-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.dialog-header h3 {
  margin: 0 0 8px;
  font-size: 22px;
}

.dialog-header p {
  margin: 0;
  color: var(--muted);
}

.task-overview {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
  margin-bottom: 20px;
}

.overview-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  border-radius: 18px;
  background: rgba(245, 255, 252, 0.9);
  border: 1px solid rgba(144, 203, 191, 0.22);
}

.overview-icon {
  display: grid;
  place-items: center;
  width: 42px;
  height: 42px;
  border-radius: 14px;
  font-size: 18px;
  color: var(--brand-deep);
}

.overview-icon.mint {
  background: rgba(204, 244, 233, 0.85);
}

.overview-icon.sky {
  background: rgba(214, 236, 255, 0.88);
}

.overview-icon.sand {
  background: rgba(250, 236, 205, 0.88);
}

.overview-icon.coral {
  background: rgba(255, 229, 221, 0.9);
}

.overview-card span {
  display: block;
  margin-bottom: 4px;
  font-size: 13px;
  color: var(--muted);
}

.overview-card strong {
  color: var(--brand-deep);
}

.edit-form {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.form-section {
  padding: 18px;
  border-radius: 22px;
  background: rgba(251, 255, 254, 0.94);
  border: 1px solid rgba(144, 203, 191, 0.18);
}

.section-heading {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 14px;
  font-size: 16px;
  font-weight: 700;
  color: var(--brand-deep);
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0 16px;
}

.form-grid.compact {
  grid-template-columns: minmax(0, 1fr) 180px;
}

.span-2 {
  grid-column: span 2;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

@media (max-width: 860px) {
  .task-overview,
  .form-grid,
  .form-grid.compact {
    grid-template-columns: 1fr;
  }

  .span-2 {
    grid-column: span 1;
  }
}

@media (max-width: 720px) {
  .page-panel {
    padding: 20px;
  }

  :deep(.admin-task-dialog) {
    width: calc(100vw - 20px) !important;
  }

  :deep(.admin-task-dialog .el-dialog__header) {
    padding: 24px 20px 0;
  }

  :deep(.admin-task-dialog .el-dialog__body) {
    padding: 18px 20px 8px;
  }

  :deep(.admin-task-dialog .el-dialog__footer) {
    padding: 0 20px 20px;
  }

  .dialog-header {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
