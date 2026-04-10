<script setup lang="ts">
const steps = [
  {
    title: '1. 发布任务',
    description: '填写取件位置、取件码、送达位置和联系方式，任务会立即进入大厅等待接单。',
  },
  {
    title: '2. 等待接单',
    description: '发布后可以在“我的任务”中持续查看状态变化，待接取任务也支持自行删除。',
  },
  {
    title: '3. 线下交接',
    description: '接单同学会根据任务详情联系你，建议提前说明包裹大小和楼栋位置。',
  },
  {
    title: '4. 完成留档',
    description: '任务完成后记录会保留在已完成列表，方便后续回看历史互助信息。',
  },
]

const reminders = [
  '取件码建议直接复制短信原文，避免数字或字母填错。',
  '联系方式尽量填写能即时联系到你的方式，比如微信或手机号。',
  '截止时间建议至少预留 1 小时，方便顺路接单。',
]

const scenes = [
  {
    title: '午间顺路代取',
    text: '适合教学楼到宿舍的短距离任务，发布后通常更容易被快速接单。',
  },
  {
    title: '晚间宿舍配送',
    text: '建议在描述中写清宿舍楼号、门口特征和希望送达时段。',
  },
  {
    title: '资料包或文件类',
    text: '可以补充“较轻”“不易碎”等信息，帮助接单同学快速判断是否顺路。',
  },
]
</script>

<template>
  <div class="page-stack">
    <section class="surface-card hero-card">
      <p class="eyebrow">Service Guide</p>
      <h2>把发布、接取、完成串成一个更清楚的流程。</h2>
      <p class="hero-copy">这一页主要帮助第一次使用平台的同学快速理解整个代取服务怎么走。</p>
    </section>

    <section class="surface-card section-card">
      <div class="section-title">
        <div>
          <h3>使用流程</h3>
        </div>
      </div>

      <div class="guide-grid">
        <article v-for="item in steps" :key="item.title" class="guide-item">
          <h4>{{ item.title }}</h4>
          <p>{{ item.description }}</p>
        </article>
      </div>
    </section>

    <section class="split-grid">
      <article class="surface-card section-card">
        <div class="section-title">
          <div>
            <h3>发布前提醒</h3>
          </div>
        </div>

        <div class="bullet-list">
          <div v-for="item in reminders" :key="item" class="bullet-item">
            {{ item }}
          </div>
        </div>
      </article>

      <article class="surface-card section-card">
        <div class="section-title">
          <div>
            <h3>常见场景</h3>
          </div>
        </div>

        <div class="scene-list">
          <div v-for="item in scenes" :key="item.title" class="scene-item">
            <strong>{{ item.title }}</strong>
            <p>{{ item.text }}</p>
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
  margin: 0 0 12px;
  font-size: 36px;
  line-height: 1.2;
}

.hero-copy {
  margin: 0;
  max-width: 720px;
  color: var(--muted);
  line-height: 1.8;
}

.guide-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 16px;
}

.guide-item,
.scene-item,
.bullet-item {
  padding: 18px;
  border-radius: 20px;
  background: rgba(245, 255, 252, 0.88);
}

.guide-item h4,
.scene-item strong {
  display: block;
  margin: 0 0 10px;
  color: var(--ink);
}

.guide-item p,
.scene-item p {
  margin: 0;
  color: var(--muted);
  line-height: 1.8;
}

.bullet-list,
.scene-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.bullet-item {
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
