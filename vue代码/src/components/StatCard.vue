<script setup lang="ts">
withDefaults(
  defineProps<{
    title: string
    value: string | number
    summary: string
    accent?: 'mint' | 'sky' | 'sand' | 'coral'
  }>(),
  {
    accent: 'mint',
  },
)
</script>

<template>
  <article :class="['stat-card', accent]">
    <p class="label">{{ title }}</p>
    <strong class="value">{{ value }}</strong>
    <p class="summary">{{ summary }}</p>
  </article>
</template>

<style scoped>
.stat-card {
  padding: 22px;
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.9);
  border: 1px solid rgba(95, 182, 167, 0.16);
  box-shadow: 0 18px 34px rgba(78, 140, 127, 0.1);
}

.label {
  margin: 0 0 12px;
  color: var(--muted);
}

.value {
  display: block;
  font-size: 34px;
  color: var(--ink);
}

.summary {
  margin: 10px 0 0;
  color: var(--muted);
}

.mint {
  background: linear-gradient(180deg, rgba(240, 255, 251, 0.94), rgba(229, 250, 244, 0.94));
}

.sky {
  background: linear-gradient(180deg, rgba(242, 251, 255, 0.96), rgba(228, 245, 255, 0.92));
}

.sand {
  background: linear-gradient(180deg, rgba(255, 250, 241, 0.96), rgba(255, 242, 217, 0.94));
}

.coral {
  background: linear-gradient(180deg, rgba(255, 247, 243, 0.96), rgba(255, 233, 223, 0.92));
}
</style>
