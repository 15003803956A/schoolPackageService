<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Lock, Message, User as UserIcon } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import { useTaskStore } from '@/stores/taskStore'
import { useUserStore } from '@/stores/userStore'

const router = useRouter()
const userStore = useUserStore()
const taskStore = useTaskStore()

const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive({
  username: '',
  email: '',
  password: '',
  confirmPassword: '',
})

const rules: FormRules<typeof form> = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    {
      validator: (_rule, value: string, callback) => {
        const nextName = (value ?? '').trim()
        const currentName = userStore.currentUser?.username ?? ''

        if (nextName === 'admin' && currentName !== 'admin') {
          callback(new Error('admin 为保留用户名'))
          return
        }

        callback()
      },
      trigger: ['blur', 'change'],
    },
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: ['blur', 'change'] },
  ],
  password: [
    {
      validator: (_rule, value: string, callback) => {
        if (value && value.length <= 6) {
          callback(new Error('新密码长度必须大于 6 位'))
          return
        }

        callback()
      },
      trigger: ['blur', 'change'],
    },
  ],
  confirmPassword: [
    {
      validator: (_rule, value: string, callback) => {
        if (form.password && value !== form.password) {
          callback(new Error('两次输入的密码不一致'))
          return
        }

        callback()
      },
      trigger: ['blur', 'change'],
    },
  ],
}

onMounted(() => {
  form.username = userStore.currentUser?.username ?? ''
  form.email = userStore.currentUser?.email ?? ''
})

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)

  if (!valid) {
    return
  }

  loading.value = true

  try {
    await userStore.updateProfile({
      username: form.username,
      email: form.email,
      password: form.password || undefined,
    })

    await taskStore.fetchTasks()
    ElMessage.success('个人信息已保存')

    if (userStore.isAdmin) {
      await router.replace('/admin/dashboard')
      return
    }

    form.password = ''
    form.confirmPassword = ''
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '保存失败')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="split-grid">
    <section class="surface-card profile-panel">
      <div class="section-title">
        <div>
          <h2>个人信息</h2>
          <p>修改用户名、邮箱和登录密码。</p>
        </div>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" :prefix-icon="UserIcon" placeholder="请输入用户名" />
        </el-form-item>

        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" :prefix-icon="Message" placeholder="请输入邮箱" />
        </el-form-item>

        <el-form-item label="新密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            show-password
            :prefix-icon="Lock"
            placeholder="不修改可留空"
          />
        </el-form-item>

        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input
            v-model="form.confirmPassword"
            type="password"
            show-password
            :prefix-icon="Lock"
            placeholder="再次输入新密码"
          />
        </el-form-item>

        <div class="form-actions">
          <el-button type="primary" :loading="loading" @click="handleSubmit">保存修改</el-button>
          <el-button plain @click="router.push('/user/tasks')">返回首页</el-button>
        </div>
      </el-form>
    </section>

    <aside class="surface-card profile-side">
      <div class="profile-card">
        <div class="avatar-mark">
          {{ (userStore.currentUser?.username?.slice(0, 1) || '我').toUpperCase() }}
        </div>
        <div>
          <h3>{{ userStore.currentUser?.username }}</h3>
          <p>{{ userStore.currentUser?.email }}</p>
        </div>
      </div>
    </aside>
  </div>
</template>

<style scoped>
.profile-panel,
.profile-side {
  padding: 28px;
}

.form-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.profile-side {
  display: flex;
  flex-direction: column;
  align-self: start;
}

.profile-card {
  padding: 20px;
  border-radius: 22px;
  background: rgba(245, 255, 252, 0.88);
}

.profile-card {
  display: flex;
  align-items: center;
  gap: 16px;
}

.avatar-mark {
  display: grid;
  place-items: center;
  width: 64px;
  height: 64px;
  border-radius: 22px;
  background: linear-gradient(135deg, #63c3af, #8fd4ee);
  color: #fff;
  font-size: 24px;
  font-weight: 700;
}

.profile-card h3 {
  display: block;
  margin: 0 0 8px;
}

.profile-card p {
  margin: 0;
  color: var(--muted);
  line-height: 1.7;
}

@media (max-width: 720px) {
  .profile-panel,
  .profile-side {
    padding: 20px;
  }
}
</style>
