<script setup lang="ts">
import { reactive, ref } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Lock, User as UserIcon } from '@element-plus/icons-vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/userStore'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
})

const rules: FormRules<typeof form> = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)

  if (!valid) {
    return
  }

  loading.value = true

  try {
    await userStore.login(form)
    ElMessage.success('登录成功')

    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : ''

    if (redirect) {
      await router.replace(redirect)
      return
    }

    await router.replace(userStore.isAdmin ? '/admin/dashboard' : '/user/tasks')
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="auth-shell">
    <section class="auth-hero">
      <p class="eyebrow">Campus Express</p>
      <h1>校园快递代取</h1>
      <p class="hero-copy">轻松发布任务，快速查看代取进度。</p>
    </section>

    <section class="surface-card auth-panel">
      <div class="section-title">
        <div>
          <h2>登录</h2>
        </div>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" :prefix-icon="UserIcon" />
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            show-password
            placeholder="请输入登录密码"
            :prefix-icon="Lock"
          />
        </el-form-item>

        <div class="form-actions">
          <el-button type="primary" :loading="loading" @click="handleSubmit">登录</el-button>
          <el-button plain @click="router.push('/register')">去注册</el-button>
        </div>
      </el-form>
    </section>
  </div>
</template>

<style scoped>
.auth-shell {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 1.2fr 0.9fr;
  gap: 28px;
  align-items: center;
  width: min(1160px, calc(100% - 32px));
  margin: 0 auto;
  padding: 28px 0;
}

.auth-hero {
  padding: 20px 10px 20px 0;
}

.eyebrow {
  margin: 0 0 12px;
  color: var(--brand-deep);
  letter-spacing: 0.18em;
  text-transform: uppercase;
  font-size: 12px;
}

.auth-hero h1 {
  margin: 0 0 16px;
  font-size: 56px;
  line-height: 1.06;
}

.hero-copy {
  margin: 0;
  max-width: 580px;
  color: var(--muted);
  font-size: 18px;
}

.auth-panel {
  padding: 30px;
}

.form-actions {
  display: flex;
  gap: 12px;
  margin-top: 8px;
}

@media (max-width: 920px) {
  .auth-shell {
    grid-template-columns: 1fr;
    gap: 18px;
  }

  .auth-hero {
    padding: 8px 0;
  }

  .auth-hero h1 {
    font-size: 40px;
  }
}
</style>
