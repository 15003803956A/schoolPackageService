<script setup lang="ts">
import { reactive, ref } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { useRouter } from 'vue-router'
import { useTaskStore } from '@/stores/taskStore'
import { DATE_TIME_INPUT_FORMAT, toLocalDateTimeValue } from '@/utils/format'

const router = useRouter()
const taskStore = useTaskStore()

const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive({
  title: '',
  pickupLocation: '',
  pickupCode: '',
  deliveryLocation: '',
  contact: '',
  deadline: toLocalDateTimeValue(new Date(Date.now() + 3 * 3_600_000)),
  reward: 5,
  description: '',
})

const rules: FormRules<typeof form> = {
  title: [{ required: true, message: '请输入任务标题', trigger: 'blur' }],
  pickupLocation: [{ required: true, message: '请输入快递位置', trigger: 'blur' }],
  pickupCode: [{ required: true, message: '请输入取件码', trigger: 'blur' }],
  deliveryLocation: [{ required: true, message: '请输入送达位置', trigger: 'blur' }],
  contact: [{ required: true, message: '请输入联系方式', trigger: 'blur' }],
  deadline: [
    {
      validator: (_rule, value: string, callback) => {
        if (!value) {
          callback(new Error('请选择截止时间'))
          return
        }

        if (new Date(value).getTime() <= Date.now()) {
          callback(new Error('截止时间必须晚于当前时间'))
          return
        }

        callback()
      },
      trigger: ['blur', 'change'],
    },
  ],
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)

  if (!valid) {
    return
  }

  loading.value = true

  try {
    const task = await taskStore.publishTask(form)
    ElMessage.success('任务发布成功')
    await router.push({ name: 'user-detail', params: { id: task.id } })
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '发布失败')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="split-grid">
    <section class="surface-card page-panel">
      <div class="section-title">
        <div>
          <h2>发布代取任务</h2>
        </div>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
        <el-form-item label="任务标题" prop="title">
          <el-input v-model="form.title" placeholder="例如：南门快递代取，晚饭前送到宿舍" />
        </el-form-item>

        <el-form-item label="快递位置" prop="pickupLocation">
          <el-input v-model="form.pickupLocation" placeholder="例如：东区菜鸟驿站 3 号架" />
        </el-form-item>

        <el-form-item label="取件码" prop="pickupCode">
          <el-input v-model="form.pickupCode" placeholder="例如：A1286 或短信中的取件码" />
        </el-form-item>

        <el-form-item label="送达位置" prop="deliveryLocation">
          <el-input v-model="form.deliveryLocation" placeholder="例如：5 号宿舍楼门口" />
        </el-form-item>

        <el-form-item label="联系方式" prop="contact">
          <el-input v-model="form.contact" placeholder="微信、QQ 或手机号" />
        </el-form-item>

        <div class="dual-grid">
          <el-form-item label="截止时间" prop="deadline">
            <el-date-picker
              v-model="form.deadline"
              type="datetime"
              placeholder="选择截止时间"
              :value-format="DATE_TIME_INPUT_FORMAT"
              style="width: 100%"
            />
          </el-form-item>

          <el-form-item label="跑腿酬劳">
            <el-input-number v-model="form.reward" :min="1" :max="99" style="width: 100%" />
          </el-form-item>
        </div>

        <el-form-item label="补充说明">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="5"
            maxlength="140"
            show-word-limit
            placeholder="例如：包裹较轻，到了后电话联系即可。"
          />
        </el-form-item>

        <div class="form-actions">
          <el-button type="primary" :loading="loading" @click="handleSubmit">立即发布</el-button>
          <el-button plain @click="router.push('/user/tasks')">返回大厅</el-button>
        </div>
      </el-form>
    </section>

    <aside class="surface-card note-panel">
      <div class="section-title">
        <div>
          <h3>发布提示</h3>
        </div>
      </div>

      <div class="note-item">
        <strong>1. 描述尽量明确</strong>
        <p>写清楚驿站位置、楼栋、交接方式，能显著提高接单效率。</p>
      </div>

      <div class="note-item">
        <strong>2. 截止时间要合理</strong>
        <p>建议至少预留 1 小时，便于同学安排顺路配送。</p>
      </div>

      <div class="note-item">
        <strong>3. 联系方式可直达</strong>
        <p>建议填微信或手机号，接单同学在任务详情页能直接查看。</p>
      </div>
    </aside>
  </div>
</template>

<style scoped>
.page-panel,
.note-panel {
  padding: 28px;
}

.dual-grid {
  display: grid;
  grid-template-columns: 1.2fr 0.8fr;
  gap: 16px;
}

.form-actions {
  display: flex;
  gap: 12px;
}

.note-panel {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.note-item {
  padding: 18px;
  border-radius: 20px;
  background: rgba(245, 255, 252, 0.88);
}

.note-item strong {
  display: block;
  margin-bottom: 8px;
}

.note-item p {
  margin: 0;
  color: var(--muted);
}

@media (max-width: 720px) {
  .page-panel,
  .note-panel {
    padding: 20px;
  }

  .dual-grid {
    grid-template-columns: 1fr;
  }

  .form-actions {
    flex-wrap: wrap;
  }
}
</style>
