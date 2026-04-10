<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import StatCard from '@/components/StatCard.vue'
import { useHelpStore } from '@/stores/helpStore'

const helpStore = useHelpStore()
const dialogVisible = ref(false)
const saving = ref(false)
const currentIssueId = ref('')
const currentQuestion = ref('')
const formRef = ref<FormInstance>()

const form = reactive({
  reply: '',
  addToFaq: false,
})

const rules: FormRules<typeof form> = {
  reply: [{ required: true, message: '请输入回复内容', trigger: 'blur' }],
}

const statCards = computed(() => [
  {
    title: '全部反馈',
    value: helpStore.issues.length,
    summary: '用户提交的问题总数',
    accent: 'mint' as const,
  },
  {
    title: '待处理',
    value: helpStore.pendingIssues.length,
    summary: '还没有回复的问题',
    accent: 'sky' as const,
  },
  {
    title: '已处理',
    value: helpStore.resolvedIssues.length,
    summary: '已经完成处理的问题',
    accent: 'sand' as const,
  },
  {
    title: '已转 FAQ',
    value: helpStore.issues.filter((item) => item.addedToFaq).length,
    summary: '被加入常见问题的问题',
    accent: 'coral' as const,
  },
])

onMounted(() => {
  void Promise.all([helpStore.fetchIssues(), helpStore.fetchFaqs()])
})

function openDialog(issueId: string, content: string, addToFaq = false) {
  currentIssueId.value = issueId
  currentQuestion.value = content
  form.reply = ''
  form.addToFaq = addToFaq
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)

  if (!valid || !currentIssueId.value) {
    return
  }

  saving.value = true

  try {
    await helpStore.resolveIssue(currentIssueId.value, form)
    ElMessage.success(form.addToFaq ? '问题已处理并加入常见问题' : '问题已处理')
    dialogVisible.value = false
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '处理失败')
  } finally {
    saving.value = false
  }
}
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
      <div class="section-title">
        <div>
          <h2>问题反馈</h2>
        </div>
      </div>

      <el-table :data="helpStore.issues" stripe table-layout="auto">
        <el-table-column label="问题内容" min-width="320">
          <template #default="{ row }">
            <div class="content-cell">{{ row.content }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="createdByName" label="提交人" width="110" />
        <el-table-column prop="createdAt" label="提交时间" min-width="160" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="row.status === 'resolved' ? 'success' : 'warning'" effect="light">
              {{ row.status === 'resolved' ? '已处理' : '待处理' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="处理结果" min-width="220">
          <template #default="{ row }">
            <div class="reply-cell">
              <span v-if="row.reply">{{ row.reply }}</span>
              <span v-else class="muted-text">暂未回复</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <div class="inline-actions">
              <el-button
                size="small"
                type="primary"
                plain
                :disabled="row.status === 'resolved'"
                @click="openDialog(row.id, row.content, true)"
              >
                回复并加到 FAQ
              </el-button>
              <el-button
                size="small"
                plain
                :disabled="row.status === 'resolved'"
                @click="openDialog(row.id, row.content, false)"
              >
                已完成
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog v-model="dialogVisible" title="处理问题反馈" width="640px">
      <div class="dialog-question">
        <span>用户问题</span>
        <p>{{ currentQuestion }}</p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="回复内容" prop="reply">
          <el-input
            v-model="form.reply"
            type="textarea"
            :rows="5"
            maxlength="240"
            show-word-limit
            placeholder="请输入管理员回复内容"
          />
        </el-form-item>

        <el-form-item>
          <el-checkbox v-model="form.addToFaq">处理后加入常见问题列表</el-checkbox>
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="inline-actions">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="saving" @click="handleSubmit">提交处理</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page-panel {
  padding: 24px;
}

.content-cell,
.reply-cell {
  white-space: normal;
  word-break: break-word;
  line-height: 1.7;
}

.muted-text {
  color: var(--muted);
}

.dialog-question {
  margin-bottom: 18px;
  padding: 16px 18px;
  border-radius: 18px;
  background: rgba(245, 255, 252, 0.88);
}

.dialog-question span {
  display: block;
  margin-bottom: 8px;
  color: var(--muted);
}

.dialog-question p {
  margin: 0;
  line-height: 1.8;
  color: var(--ink);
}

@media (max-width: 640px) {
  .page-panel {
    padding: 20px;
  }
}
</style>
