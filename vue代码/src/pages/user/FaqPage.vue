<script setup lang="ts">
import { ref } from 'vue'

const activeNames = ref(['1'])

const faqs = [
  {
    name: '1',
    title: '发布后多久会有人接单？',
    content: '这和时间段、点位位置以及任务描述清晰度有关。中午和傍晚通常更容易被顺路接取。',
  },
  {
    name: '2',
    title: '我发布错了任务怎么办？',
    content: '如果任务还处于待接取状态，你可以在“我的任务”或任务详情页直接删除这条任务。',
  },
  {
    name: '3',
    title: '任务完成后为什么还保留记录？',
    content: '已完成任务会保留在历史记录里，方便发布者和接单者后续查看信息和互助轨迹。',
  },
  {
    name: '4',
    title: '为什么一定要写取件码？',
    content: '取件码是线下取件的关键字段，补全后可以减少来回确认，也能提高接单效率。',
  },
]

const quickNotes = [
  '任务大厅只展示当前可接的任务。',
  '自己接取的任务会自动进入“我的任务 - 已接取”。',
  '通知页面会集中展示管理员发布的平台消息。',
]
</script>

<template>
  <div class="page-stack">
    <section class="surface-card hero-card">
      <p class="eyebrow">FAQ</p>
      <h2>把常见问题集中放在一页，第一次使用也不会乱。</h2>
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
            :key="item.name"
            :name="item.name"
            :title="item.title"
          >
            <p class="faq-answer">{{ item.content }}</p>
          </el-collapse-item>
        </el-collapse>
      </article>

      <article class="surface-card section-card">
        <div class="section-title">
          <div>
            <h3>快速说明</h3>
          </div>
        </div>

        <div class="note-list">
          <div v-for="item in quickNotes" :key="item" class="note-item">
            {{ item }}
          </div>
        </div>
      </article>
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

.faq-answer {
  margin: 0;
  color: var(--muted);
  line-height: 1.8;
}

.note-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.note-item {
  padding: 18px;
  border-radius: 20px;
  background: rgba(245, 255, 252, 0.88);
  color: var(--muted);
  line-height: 1.8;
}

@media (max-width: 640px) {
  .hero-card,
  .section-card {
    padding: 20px;
  }

  .hero-card h2 {
    font-size: 28px;
  }
}
</style>
