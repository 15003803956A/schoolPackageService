<script setup lang="ts">
const spots = [
  {
    name: '东区菜鸟驿站',
    area: '教学区与宿舍区之间',
    peak: '11:30 - 13:30',
    tip: '中午包裹集中，建议发布时把货架号和短信取件码一起写清楚。',
  },
  {
    name: '南门丰巢柜',
    area: '南门进校口右侧',
    peak: '18:00 - 20:00',
    tip: '晚间接单量高，适合填写更具体的宿舍楼和交接点。',
  },
  {
    name: '西区快递服务中心',
    area: '实验楼与创新楼附近',
    peak: '15:00 - 17:30',
    tip: '如果是文件或资料包，可以在描述里补充重量和体积。',
  },
  {
    name: '图书馆临时自提点',
    area: '图书馆北门外侧',
    peak: '09:00 - 11:00',
    tip: '适合教学楼同学顺路帮带，发布时尽量写明送达楼层。',
  },
]

const deliveryTips = [
  '宿舍楼门口：适合快递件和日用品，信息写法最简单。',
  '教学楼大厅：适合上课前后顺路交接，建议写清楼栋编号。',
  '图书馆门口：适合资料类物品，建议附上大概到达时间。',
]
</script>

<template>
  <div class="page-stack">
    <section class="surface-card hero-card">
      <p class="eyebrow">Pickup Spots</p>
      <h2>常见取件点位先看一眼，发布任务会更顺手。</h2>
      <p class="hero-copy">这一页不做地图导航，主要整理校内常见取件点和发布描述建议。</p>
    </section>

    <section class="surface-card section-card">
      <div class="section-title">
        <div>
          <h3>校内常见点位</h3>
        </div>
      </div>

      <div class="spot-grid">
        <article v-for="item in spots" :key="item.name" class="spot-card">
          <div class="spot-head">
            <h4>{{ item.name }}</h4>
            <span>{{ item.area }}</span>
          </div>
          <p class="spot-time">高峰时段：{{ item.peak }}</p>
          <p class="spot-tip">{{ item.tip }}</p>
        </article>
      </div>
    </section>

    <section class="surface-card section-card">
      <div class="section-title">
        <div>
          <h3>送达位置写法建议</h3>
        </div>
      </div>

      <div class="delivery-list">
        <div v-for="item in deliveryTips" :key="item" class="delivery-item">
          {{ item }}
        </div>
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

.spot-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 16px;
}

.spot-card,
.delivery-item {
  padding: 18px;
  border-radius: 20px;
  background: rgba(245, 255, 252, 0.88);
}

.spot-head {
  margin-bottom: 10px;
}

.spot-head h4 {
  margin: 0 0 6px;
}

.spot-head span,
.spot-time,
.spot-tip,
.delivery-item {
  color: var(--muted);
}

.spot-time,
.spot-tip {
  margin: 0;
  line-height: 1.8;
}

.delivery-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.delivery-item {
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
