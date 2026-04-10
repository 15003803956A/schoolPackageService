<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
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
        <el-input v-model="keyword" placeholder="搜索任务 / 发布人 / 地点" :prefix-icon="Search" clearable />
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

    <el-dialog v-model="dialogVisible" title="编辑任务" width="640px">
      <el-form ref="editFormRef" :model="editForm" :rules="rules" label-position="top">
        <el-form-item label="任务标题" prop="title">
          <el-input v-model="editForm.title" />
        </el-form-item>

        <el-form-item label="取件位置" prop="pickupLocation">
          <el-input v-model="editForm.pickupLocation" />
        </el-form-item>

        <el-form-item label="取件码" prop="pickupCode">
          <el-input v-model="editForm.pickupCode" />
        </el-form-item>

        <el-form-item label="送达位置" prop="deliveryLocation">
          <el-input v-model="editForm.deliveryLocation" />
        </el-form-item>

        <el-form-item label="联系方式" prop="contact">
          <el-input v-model="editForm.contact" />
        </el-form-item>

        <div class="dual-grid">
          <el-form-item label="截止时间">
            <el-date-picker
              v-model="editForm.deadline"
              type="datetime"
              :value-format="DATE_TIME_INPUT_FORMAT"
              style="width: 100%"
            />
          </el-form-item>

          <el-form-item label="酬劳">
            <el-input-number v-model="editForm.reward" :min="1" :max="99" style="width: 100%" />
          </el-form-item>
        </div>

        <el-form-item label="补充说明">
          <el-input v-model="editForm.description" type="textarea" :rows="4" />
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="inline-actions">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="saving" @click="saveEdit">保存</el-button>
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

.dual-grid {
  display: grid;
  grid-template-columns: 1fr 180px;
  gap: 16px;
}

@media (max-width: 720px) {
  .page-panel {
    padding: 20px;
  }

  .dual-grid {
    grid-template-columns: 1fr;
  }
}
</style>
