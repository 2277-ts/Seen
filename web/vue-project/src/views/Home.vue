<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api, { imgUrl } from '../api'

const router = useRouter()

interface Work {
  id: number
  title: string
  type: string
  cover: string
  view_count: number
  like_count: number
  created_at: string
}

const hotWorks = ref<Work[]>([])

onMounted(async () => {
  try {
    const res = await api.get('/dashboard/public/hot-works', { params: { top_n: 6 } })
    hotWorks.value = res.data
  } catch (e) {
    console.log('获取热门作品失败', e)
  }
})
</script>

<template>
  <div class="home">
    <div class="home-inner">
      <!-- Hero -->
      <section class="hero">
        <div class="hero-bg"></div>
        <div class="hero-content">
          <div class="hero-badge">个人艺术展馆平台</div>
          <h1>展示你的创作，让世界看见</h1>
          <p class="hero-sub">上传摄影、绘画、文字作品，打造属于你自己的线上展馆</p>
          <div class="hero-actions">
            <router-link to="/gallery/1" class="btn-primary">浏览展馆</router-link>
            <router-link to="/ranking" class="btn-outline">排行榜</router-link>
          </div>
        </div>
      </section>

      <!-- Hot Works -->
      <section class="section">
        <div class="section-header">
          <h2 class="section-title">🔥 热门推荐</h2>
          <router-link to="/ranking" class="section-more">查看更多 →</router-link>
        </div>
        <div class="work-list" v-if="hotWorks.length > 0">
          <div
            class="work-card"
            v-for="work in hotWorks"
            :key="work.id"
            @click="router.push(`/work/${work.id}`)"
          >
            <div class="work-cover">
              <div
                class="work-cover-img"
                :style="{ backgroundImage: work.cover ? `url(${imgUrl(work.cover)})` : 'none' }"
              >
                <div class="work-cover-placeholder" v-if="!work.cover">
                  {{ work.type === 'image' ? '📷' : '📝' }}
                </div>
              </div>
            </div>
            <div class="work-info">
              <h3 class="work-title">{{ work.title }}</h3>
              <div class="work-meta">
                <span class="work-stat">👁 {{ work.view_count }}</span>
                <span class="work-stat">❤️ {{ work.like_count }}</span>
              </div>
            </div>
          </div>
        </div>
        <div v-else class="empty-state">
          <p>还没有作品，快去创作吧！</p>
        </div>
      </section>

      <!-- Features -->
      <section class="features-section">
        <h2 class="section-title" style="text-align:center">为什么选择 Seen</h2>
        <div class="features-grid">
          <div class="feature-card">
            <div class="feature-icon-wrapper" style="background: rgba(79,70,229,0.08)">
              <span class="feature-icon">🎨</span>
            </div>
            <h3>发布作品</h3>
            <p>支持图片和文字作品，多图上传，分类展示</p>
          </div>
          <div class="feature-card">
            <div class="feature-icon-wrapper" style="background: rgba(16,185,129,0.08)">
              <span class="feature-icon">📂</span>
            </div>
            <h3>分区管理</h3>
            <p>自定义分区，摄影区、文学区、绘画区随意创建</p>
          </div>
          <div class="feature-card">
            <div class="feature-icon-wrapper" style="background: rgba(245,158,11,0.08)">
              <span class="feature-icon">📊</span>
            </div>
            <h3>数据看板</h3>
            <p>访问统计、热度排行、趋势分析，一览无余</p>
          </div>
        </div>
      </section>

      <footer class="footer">
        <p class="footer-text">© 2026 Seen. All rights reserved.</p>
      </footer>
    </div>
  </div>
</template>

<style scoped>
.home {
  background: #f5f6fa;
}
.home-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
}

/* ===== Hero ===== */
.hero {
  position: relative;
  padding: 80px 48px;
  text-align: center;
  overflow: hidden;
  background: linear-gradient(135deg, #f5f6fa 0%, #eef0ff 100%);
  border-radius: 20px;
  margin-top: 24px;
}
.hero-bg {
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background:
    radial-gradient(ellipse at 20% 50%, rgba(79,70,229,0.08) 0%, transparent 50%),
    radial-gradient(ellipse at 80% 50%, rgba(124,58,237,0.06) 0%, transparent 50%);
  pointer-events: none;
}
.hero-content { position: relative; }
.hero-badge {
  display: inline-block;
  padding: 4px 16px;
  border-radius: 20px;
  background: rgba(79,70,229,0.08);
  color: #4f46e5;
  font-size: 0.85em;
  font-weight: 500;
  margin-bottom: 20px;
}
.hero h1 {
  font-size: 2.8em;
  font-weight: 700;
  color: #1a1a2e;
  margin-bottom: 16px;
  letter-spacing: -0.5px;
}
.hero-sub {
  font-size: 1.05em;
  color: #64748b;
  line-height: 1.6;
  margin-bottom: 32px;
  max-width: 500px;
  margin-left: auto;
  margin-right: auto;
}
.hero-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
}
.btn-primary {
  padding: 12px 32px;
  border-radius: 10px;
  background: #1a1a2e;
  color: white;
  text-decoration: none;
  font-weight: 500;
  font-size: 0.95em;
  transition: all 0.2s;
}
.btn-primary:hover {
  background: #2d2d5e;
  transform: translateY(-1px);
}
.btn-outline {
  padding: 12px 32px;
  border-radius: 10px;
  border: 1.5px solid #e2e8f0;
  color: #1a1a2e;
  text-decoration: none;
  font-weight: 500;
  font-size: 0.95em;
  transition: all 0.2s;
}
.btn-outline:hover {
  border-color: #1a1a2e;
  transform: translateY(-1px);
}

/* ===== Section ===== */
.section {
  padding: 48px 0;
}
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.section-title {
  font-size: 1.25em;
  font-weight: 600;
  color: #1a1a2e;
}
.section-more {
  color: #4f46e5;
  text-decoration: none;
  font-size: 0.88em;
  font-weight: 500;
  white-space: nowrap;
}
.section-more:hover {
  text-decoration: underline;
}

/* ===== Work List ===== */
.work-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.work-card {
  display: flex;
  align-items: center;
  background: white;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.25s;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
}
.work-card:hover {
  transform: translateX(4px);
  box-shadow: 0 4px 16px rgba(0,0,0,0.08);
}
.work-cover {
  width: 120px;
  height: 84px;
  flex-shrink: 0;
  overflow: hidden;
  background: #f1f5f9;
}
.work-cover-img {
  width: 100%;
  height: 100%;
  background-size: cover;
  background-position: center;
  display: flex;
  align-items: center;
  justify-content: center;
}
.work-cover-placeholder {
  font-size: 1.5em;
  opacity: 0.5;
}
.work-info {
  flex: 1;
  padding: 14px 20px;
  min-width: 0;
}
.work-title {
  font-size: 1em;
  font-weight: 600;
  color: #1a1a2e;
  margin-bottom: 6px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.work-meta {
  display: flex;
  gap: 20px;
  color: #94a3b8;
  font-size: 0.85em;
  white-space: nowrap;
}

/* ===== Features ===== */
.features-section {
  padding: 48px 0;
}
.features-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  margin-top: 24px;
}
.feature-card {
  text-align: center;
  padding: 36px 20px;
  background: white;
  border-radius: 14px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
  transition: all 0.2s;
}
.feature-card:hover {
  box-shadow: 0 8px 24px rgba(0,0,0,0.06);
  transform: translateY(-2px);
}
.feature-icon-wrapper {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
}
.feature-icon { font-size: 1.5em; }
.feature-card h3 {
  font-size: 1em;
  font-weight: 600;
  margin-bottom: 8px;
  color: #1a1a2e;
}
.feature-card p {
  color: #64748b;
  font-size: 0.88em;
  line-height: 1.6;
}

/* ===== Footer ===== */
.footer {
  padding: 24px 0;
  text-align: center;
  border-top: 1px solid #e2e8f0;
}
.footer-text {
  color: #94a3b8;
  font-size: 0.82em;
}

@media (max-width: 768px) {
  .hero { padding: 48px 24px; }
  .hero h1 { font-size: 1.8em; }
  .features-grid { grid-template-columns: 1fr; }
  .home-inner { padding: 0 16px; }
}
</style>
