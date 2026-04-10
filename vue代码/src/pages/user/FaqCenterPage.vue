<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { useHelpStore } from '@/stores/helpStore'

const helpStore = useHelpStore()
const formRef = ref<FormInstance>()
const saving = ref(false)
const activeNames = ref<string[]>([])

const form = reactive({
  content: '',
})

const rules: FormRules<typeof form> = {
  content: [{ required: true, message: '请输入你想反馈的问题', trigger: 'blur' }],
}

const faqs = computed(() => helpStore.faqs)
const myIssues = computed(() => helpStore.issues)

function statusLabel(status: string) {
  return status === 'resolved' ? '已处理' : '待处理'
}

function statusType(status: string) {
  return status === 'resolved' ? 'success' : 'warning'
}

onMounted(async () => {
  await Promise.all([helpStore.fetchFaqs(), helpStore.fetchIssues()])
  activeNames.value = helpStore.faqs.slice(0, 1).map((item) => item.id)
})

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)

  if (!valid) {
    return
  }

  saving.value = true

  try {
    await helpStore.submitIssue(form)
    ElMessage.success('问题反馈已提交')
    form.content = ''
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '提交失败')
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <div class="page-stack">
    <section class="surface-card hero-card">
      <p class="eyebrow">FAQ</p>
      <h2>常见问题集中在这里，如果没找到答案，也可以直接反馈。</h2>
    </section>

    <section class="split-grid">
      <article class="surface-card section-card">
        <div class="section-title">
          <div>
            <h3>常见问题</h3>
          </div>
        </div>

        <el-collapse v-model="activeNames">
          <el-collapse-item
            v-for="item in faqs"
            :key="item.id"
            :name="item.id"
            :title="item.question"
          >
            <p class="faq-answer">{{ item.answer }}</p>
          </el-collapse-item>
        </el-collapse>
      </article>

      <article class="surface-card section-card">
        <div class="section-title">
          <div>
            <h3>反馈问题</h3>
          </div>
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
          <el-form-item label="问题内容" prop="content">
            <el-input
              v-model="form.content"
              type="textarea"
              :rows="6"
              maxlength="220"
              show-word-limit
              placeholder="例如：我希望能增加某个筛选方式，或者某块信息展示得更清楚。"
            />
          </el-form-item>

          <el-button type="primary" :loading="saving" @click="handleSubmit">提交反馈</el-button>
        </el-form>
      </article>
    </section>

    <section class="surface-card section-card">
      <div class="section-title">
        <div>
          <h3>我的反馈记录</h3>
        </div>
      </div>

      <div v-if="myIssues.length" class="issue-list">
        <article v-for="item in myIssues" :key="item.id" class="issue-item">
          <div class="issue-head">
            <el-tag :type="statusType(item.status)" effect="light">
              {{ statusLabel(item.status) }}
            </el-tag>
            <span class="issue-time">{{ item.createdAt }}</span>
          </div>

          <p class="issue-content">{{ item.content }}</p>

          <div v-if="item.reply" class="reply-box">
            <strong>管理员回复</strong>
            <p>{{ item.reply }}</p>
          </div>
        </article>
      </div>

      <div v-else class="empty-wrap">
        <el-empty description="暂时还没有提交过问题反馈。" />
      </div>
    </section>
  </div>
</template>

<style scoped>
.hero-card,
.section-card {
  padding: 28px;
}

.eyebrow {
  margin: 0 0 12px;
  color: var(--brand-deep);
  letter-spacing: 0.18em;
  text-transform: uppercase;
  font-size: 12px;
}

.hero-card h2 {
  margin: 0;
  font-size: 34px;
  line-height: 1.24;
}

.faq-answer,
.issue-content,
.reply-box p {
  margin: 0;
  color: var(--muted);
  line-height: 1.8;
}

.issue-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.issue-item {
  padding: 18px;
  border-radius: 20px;
  background: rgba(245, 255, 252, 0.88);
}

.issue-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
}

.issue-time {
  color: var(--muted);
  font-size: 13px;
}

.reply-box {
  margin-top: 14px;
  padding: 14px 16px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.86);
}

.reply-box strong {
  display: block;
  margin-bottom: 8px;
  color: var(--ink);
}

@media (max-width: 640px) {
  .hero-card,
  .section-card {
    padding: 20px;
  }

  .hero-card h2 {
    font-size: 28px;
  }

  .issue-head {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
