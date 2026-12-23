<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from '../api'

const router = useRouter()
const period = ref('week')
const works = ref<any[]>([])

async function loadRanking() {
  try {
    const res = await api.get('/dashboard/public/ranking', {
      params: { period: period.value, top_n: 20 }
    })
    works.value = res.data
  } catch (e) {
    console.log('获取排行榜失败', e)
  }
}

onMounted(() => loadRanking())

function switchPeriod(p: string) {
  period.value = p
  loadRanking()
}
</script>

<template>
  <div class="page-container" style="max-width: 800px">
    <div class="page-header">
      <h1 class="page-heading">🏆 排行榜</h1>
      <button class="back-btn" @click="router.push('/')">← 返回首页</button>
    </div>

    <div class="tabs">
      <button class="tab" :class="{ active: period === 'week' }" @click="switchPeriod('week')">本周</button>
      <button class="tab" :class="{ active: period === 'month' }" @click="switchPeriod('month')">本月</button>
    </div>

    <div class="rank-list" v-if="works.length > 0">
      <div
        class="rank-item card"
        v-for="w in works"
        :key="w.id"
        @click="router.push('/work/' + w.id)"
        :class="{ 'rank-top': w.rank <= 3 }"
      >
        <span class="rank-num" :class="{ 'rank-gold': w.rank === 1, 'rank-silver': w.rank === 2, 'rank-bronze': w.rank === 3 }">
          <template v-if="w.rank === 1">🥇</template>
          <template v-else-if="w.rank === 2">🥈</template>
          <template v-else-if="w.rank === 3">🥉</template>
          <template v-else>{{ w.rank }}</template>
        </span>
        <div class="rank-info">
          <div class="rank-title">{{ w.title }}</div>
          <div class="rank-stats">
            <span>👁 {{ w.view_count }}</span>
            <span>❤️ {{ w.like_count }}</span>
          </div>
        </div>
        <span class="rank-type">{{ w.type === 'image' ? '📷' : '📝' }}</span>
      </div>
    </div>
    <div v-else class="empty-state"><p>暂无数据</p></div>
  </div>
</template>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}
.page-heading {
  font-size: 1.5em;
  font-weight: 600;
}
.back-btn {
  border: none;
  background: none;
  color: #64748b;
  cursor: pointer;
  font-size: 0.9em;
  font-family: inherit;
  transition: color 0.2s;
}
.back-btn:hover { color: #4f46e5; }

.tabs {
  display: flex;
  gap: 12px;
  margin-bottom: 28px;
}
.tab {
  flex: 1;
  padding: 12px;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  background: white;
  cursor: pointer;
  font-size: 0.95em;
  font-weight: 500;
  color: #64748b;
  text-align: center;
  transition: all 0.2s;
  font-family: inherit;
}
.tab:hover {
  border-color: #cbd5e1;
}
.tab.active {
  border-color: #1a1a2e;
  background: #1a1a2e;
  color: white;
}

.rank-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.rank-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  cursor: pointer;
  transition: all 0.2s;
}
.rank-item:hover {
  transform: translateX(4px);
}
.rank-item.rank-top {
  background: linear-gradient(135deg, rgba(251,191,36,0.04), rgba(251,191,36,0.01));
  border-left: 3px solid #fbbf24;
}
.rank-num {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 1em;
  color: #64748b;
  flex-shrink: 0;
}
.rank-gold, .rank-silver, .rank-bronze {
  font-size: 1.5em;
}
.rank-info { flex: 1; min-width: 0; }
.rank-title {
  font-weight: 500;
  color: #1a1a2e;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.rank-stats {
  display: flex;
  gap: 16px;
  font-size: 0.85em;
  color: #94a3b8;
  white-space: nowrap;
}
.rank-type {
  font-size: 1.3em;
  flex-shrink: 0;
}
</style>
