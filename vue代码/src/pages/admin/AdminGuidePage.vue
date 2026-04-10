<script setup lang="ts">
const checklist = [
  '先看任务状态，再判断是否需要编辑或强制完成。',
  '通知内容尽量简短，方便用户端在列表中快速浏览。',
  '用户状态变更前先确认是否是误操作，避免影响正常登录。',
]

const scenarios = [
  {
    title: '任务堆积时',
    text: '优先检查待接单任务是否存在描述不清、截止时间过近或联系方式缺失的情况。',
  },
  {
    title: '通知发布前',
    text: '尽量只发送明确、统一的平台说明，避免同时发布多条重复提醒。',
  },
  {
    title: '用户咨询时',
    text: '可以先引导查看通知页、个人页和我的任务页，再做具体协助。',
  },
]

const dailyBlocks = [
  '早间：查看昨晚未完成任务和今日首批通知。',
  '中午：关注高峰时段的待接单数量与内容完整度。',
  '晚间：清理异常状态任务，确认当天通知是否需要补充说明。',
]
</script>

<template>
  <div class="page-stack">
    <section class="surface-card hero-card">
      <p class="eyebrow">Admin Guide</p>
      <h2>把后台常见操作整理成一页，日常查看会更顺手。</h2>
      <p class="hero-copy">这个页面不接额外管理逻辑，主要补充后台使用说明和运营节奏参考。</p>
    </section>

    <section class="split-grid">
      <article class="surface-card section-card">
        <div class="section-title">
          <div>
            <h3>日常检查清单</h3>
          </div>
        </div>

        <div class="list-wrap">
          <div v-for="item in checklist" :key="item" class="list-item">
            {{ item }}
          </div>
        </div>
      </article>

      <article class="surface-card section-card">
        <div class="section-title">
          <div>
            <h3>运营节奏</h3>
          </div>
        </div>

        <div class="list-wrap">
          <div v-for="item in dailyBlocks" :key="item" class="list-item soft">
            {{ item }}
          </div>
        </div>
      </article>
    </section>

    <section class="surface-card section-card">
      <div class="section-title">
        <div>
          <h3>常见场景建议</h3>
        </div>
      </div>

      <div class="scenario-grid">
        <article v-for="item in scenarios" :key="item.title" class="scenario-item">
          <h4>{{ item.title }}</h4>
          <p>{{ item.text }}</p>
        </article>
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
  margin: 0 0 12px;
  font-size: 34px;
  line-height: 1.24;
}

.hero-copy {
  margin: 0;
  color: var(--muted);
  line-height: 1.8;
}

.list-wrap {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.list-item,
.scenario-item {
  padding: 18px;
  border-radius: 20px;
  background: rgba(245, 255, 252, 0.88);
  color: var(--muted);
  line-height: 1.8;
}

.list-item.soft {
  background: rgba(250, 248, 240, 0.88);
}

.scenario-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 16px;
}

.scenario-item h4 {
  margin: 0 0 10px;
  color: var(--ink);
}

.scenario-item p {
  margin: 0;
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
