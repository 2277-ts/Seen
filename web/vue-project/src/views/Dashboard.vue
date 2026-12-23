<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getDashboardStats, getDashboardTrend, getHotWorksDashboard } from '../api'
const maxCount = computed(() => Math.max(...trend.value.map(d => d.count), 1))

const router = useRouter()
const stats = ref<any>({})
const trend = ref<any[]>([])
const hotWorks = ref<any[]>([])
const loading = ref(true)

onMounted(async () => {
  try {
    const [statsRes, trendRes, hotRes] = await Promise.all([
      getDashboardStats(),
      getDashboardTrend(7),
      getHotWorksDashboard(10),
    ])
    stats.value = statsRes.data
    trend.value = trendRes.data.trend
    hotWorks.value = hotRes.data
  } catch (e: any) {
    console.log('加载看板失败', e)
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div class="page-container">
    <h1 class="page-heading">📊 数据看板</h1>

    <div v-if="loading" class="loading-state">加载中...</div>
    <template v-else>
      <!-- Stats Cards -->
      <div class="stats-row">
        <div class="stat-card" style="background: linear-gradient(135deg, #667eea, #764ba2, #a855f7)">
          <div class="stat-value">{{ stats.work_count || 0 }}</div>
          <div class="stat-label">作品总数</div>
        </div>
        <div class="stat-card" style="background: linear-gradient(135deg, #06b6d4, #3b82f6, #6366f1)">
          <div class="stat-value">{{ stats.total_views || 0 }}</div>
          <div class="stat-label">总访问量</div>
        </div>
        <div class="stat-card" style="background: linear-gradient(135deg, #f472b6, #ec4899, #ef4444)">
          <div class="stat-value">{{ stats.total_likes || 0 }}</div>
          <div class="stat-label">总点赞</div>
        </div>
        <div class="stat-card" style="background: linear-gradient(135deg, #fbbf24, #f59e0b, #ef4444)">
          <div class="stat-value">{{ stats.total_favorites || 0 }}</div>
          <div class="stat-label">总收藏</div>
        </div>
        <div class="stat-card" style="background: linear-gradient(135deg, #34d399, #10b981, #06b6d4)">
          <div class="stat-value">{{ stats.total_comments || 0 }}</div>
          <div class="stat-label">总评论</div>
        </div>
      </div>

      <!-- Trend Chart -->
      <section class="section-block">
        <h2 class="section-heading">📈 近7日访问趋势</h2>
        <div class="trend-chart">
          <div class="trend-item" v-for="d in trend" :key="d.date">
            <div class="trend-bar-wrap">
              <div
                class="trend-bar"
                :style="{ height: Math.max((d.count / maxCount) * 120, 4) + 'px' }"
              ></div>
            </div>
            <div class="trend-val">{{ d.count }}</div>
            <div class="trend-label">{{ d.date.slice(5) }}</div>
          </div>
        </div>
      </section>

      <!-- Hot Works Ranking -->
      <section class="section-block">
        <h2 class="section-heading">🔥 作品热度排行</h2>
        <div class="hot-list" v-if="hotWorks.length > 0">
          <div
            class="hot-item card"
            v-for="(w, i) in hotWorks"
            :key="w.id"
            @click="router.push('/work/' + w.id)"
          >
            <span class="hot-rank" :class="{ 'rank-gold': i === 0, 'rank-silver': i === 1, 'rank-bronze': i === 2 }">
              {{ i + 1 }}
            </span>
            <div class="hot-info">
              <div class="hot-title">{{ w.title }}</div>
              <div class="hot-stats">
                <span>👁 {{ w.view_count }}</span>
                <span>❤️ {{ w.like_count }}</span>
                <span>⭐ {{ w.favorite_count }}</span>
              </div>
            </div>
          </div>
        </div>
        <div v-else class="empty-state"><p>暂无作品数据</p></div>
      </section>
    </template>
  </div>
</template>

<style scoped>
.page-heading {
  font-size: 1.5em;
  font-weight: 600;
  margin-bottom: 32px;
}

.loading-state {
  text-align: center;
  padding: 80px 0;
  color: #94a3b8;
}

/* Stats */
.stats-row {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
  gap: 16px;
  margin-bottom: 40px;
}
.stat-card {
  color: white;
  padding: 24px;
  border-radius: 14px;
  text-align: center;
  box-shadow: 0 4px 16px rgba(0,0,0,0.1);
}
.stat-value {
  font-size: 2em;
  font-weight: 700;
  margin-bottom: 4px;
}
.stat-label {
  font-size: 0.85em;
  opacity: 0.8;
}

/* Section */
.section-block {
  margin-bottom: 40px;
}
.section-heading {
  font-size: 1.1em;
  font-weight: 600;
  color: #1a1a2e;
  margin-bottom: 20px;
}

/* Trend */
.trend-chart {
  display: flex;
  align-items: flex-end;
  gap: 12px;
  padding: 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
  height: 200px;
}
.trend-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-end;
  height: 100%;
}
.trend-bar-wrap {
  flex: 1;
  display: flex;
  align-items: flex-end;
  width: 100%;
  justify-content: center;
}
.trend-bar {
  width: 100%;
  max-width: 32px;
  background: linear-gradient(to top, #4f46e5, #818cf8);
  border-radius: 4px 4px 0 0;
  transition: height 0.3s;
  min-height: 4px;
}
.trend-val {
  font-size: 0.8em;
  color: #64748b;
  margin-top: 6px;
  font-weight: 500;
}
.trend-label {
  font-size: 0.75em;
  color: #94a3b8;
  margin-top: 2px;
}

/* Hot list */
.hot-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.hot-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  cursor: pointer;
  transition: all 0.2s;
}
.hot-item:hover {
  box-shadow: 0 4px 12px rgba(0,0,0,0.08);
  transform: translateX(4px);
}
.hot-rank {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: #f1f5f9;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 0.85em;
  color: #64748b;
  flex-shrink: 0;
}
.rank-gold { background: #fbbf24; color: white; }
.rank-silver { background: #d1d5db; color: white; }
.rank-bronze { background: #d97706; color: white; }

.hot-info { flex: 1; min-width: 0; }
.hot-title {
  font-weight: 500;
  color: #1a1a2e;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.hot-stats {
  display: flex;
  gap: 12px;
  font-size: 0.85em;
  color: #94a3b8;
}
</style>
