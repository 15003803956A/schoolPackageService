<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { useNotificationStore } from '@/stores/notificationStore'
import { DATE_TIME_INPUT_FORMAT, formatDateTime, toLocalDateTimeValue } from '@/utils/format'

const notificationStore = useNotificationStore()
const formRef = ref<FormInstance>()
const saving = ref(false)

const form = reactive({
  content: '',
  publishAt: toLocalDateTimeValue(new Date()),
})

const rules: FormRules<typeof form> = {
  content: [{ required: true, message: '请输入通知内容', trigger: 'blur' }],
  publishAt: [{ required: true, message: '请选择通知时间', trigger: 'change' }],
}

onMounted(() => {
  void notificationStore.fetchNotifications()
})

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)

  if (!valid) {
    return
  }

  saving.value = true

  try {
    await notificationStore.createNotification(form)
    ElMessage.success('通知已发送')
    form.content = ''
    form.publishAt = toLocalDateTimeValue(new Date())
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '发送失败')
  } finally {
    saving.value = false
  }
}

async function handleDelete(notificationId: string) {
  try {
    await ElMessageBox.confirm('确认删除这条通知吗？', '删除通知', {
      type: 'warning',
    })
    await notificationStore.deleteNotification(notificationId)
    ElMessage.success('通知已删除')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error instanceof Error ? error.message : '删除失败')
    }
  }
}
</script>

<template>
  <div class="page-stack">
    <section class="split-grid">
      <article class="surface-card panel">
        <div class="section-title">
          <div>
            <h2>发送通知</h2>
            <p>管理员可以向用户端发布新的平台通知。</p>
          </div>
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
          <el-form-item label="通知内容" prop="content">
            <el-input
              v-model="form.content"
              type="textarea"
              :rows="6"
              maxlength="200"
              show-word-limit
              placeholder="请输入要发送给用户的通知内容"
            />
          </el-form-item>

          <el-form-item label="通知时间" prop="publishAt">
            <el-date-picker
              v-model="form.publishAt"
              type="datetime"
              :value-format="DATE_TIME_INPUT_FORMAT"
              style="width: 100%"
            />
          </el-form-item>

          <el-button type="primary" :loading="saving" @click="handleSubmit">发送通知</el-button>
        </el-form>
      </article>
    </section>

    <section class="surface-card panel">
      <div class="section-title">
        <div>
          <h2>通知列表</h2>
        </div>
      </div>

      <el-table :data="notificationStore.notifications" stripe table-layout="auto">
        <el-table-column label="通知内容" min-width="420" class-name="notification-content-column">
          <template #default="{ row }">
            <div class="notification-content">{{ row.content }}</div>
          </template>
        </el-table-column>
        <el-table-column label="通知时间" min-width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.publishAt) }}
          </template>
        </el-table-column>
        <el-table-column prop="createdByName" label="发送人" width="120" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button size="small" type="danger" plain @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>

<style scoped>
.panel {
  padding: 24px;
}

.notification-content {
  white-space: normal;
  word-break: break-word;
  line-height: 1.7;
}

:deep(.notification-content-column .cell) {
  white-space: normal;
  overflow: visible;
  text-overflow: unset;
}

@media (max-width: 640px) {
  .panel {
    padding: 20px;
  }
}
</style>
