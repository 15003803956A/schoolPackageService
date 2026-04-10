<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()
</script>

<template>
  <div class="page-container not-found">
    <section class="surface-card panel">
      <p class="eyebrow">404</p>
      <h1>页面走丢了</h1>
      <p>你访问的地址不存在，可能已经被重定向，或者还没接上对应页面。</p>
      <div class="actions">
        <el-button type="primary" @click="router.push('/')">返回首页</el-button>
        <el-button plain @click="router.back()">返回上一页</el-button>
      </div>
    </section>
  </div>
</template>

<style scoped>
.not-found {
  display: grid;
  min-height: 100vh;
  place-items: center;
}

.panel {
  max-width: 560px;
  padding: 42px;
}

.eyebrow {
  margin: 0 0 14px;
  color: var(--brand-deep);
  letter-spacing: 0.16em;
  text-transform: uppercase;
}

.panel h1 {
  margin: 0 0 14px;
  font-size: 40px;
}

.panel p {
  margin: 0;
  color: var(--muted);
}

.actions {
  display: flex;
  gap: 12px;
  margin-top: 24px;
}
</style>
