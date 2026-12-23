<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import api, { imgUrl } from '../api'

const route = useRoute()
const router = useRouter()
const gallery = ref<any>(null)
const loading = ref(true)
const copied = ref(false)

function shareGallery() {
  const url = window.location.href
  navigator.clipboard.writeText(url)
  copied.value = true
  setTimeout(() => copied.value = false, 2000)
}

onMounted(async () => {
  try {
    const res = await api.get(`/gallery/${route.params.id}`)
    gallery.value = res.data
  } catch (e) {
    console.log('获取展馆失败', e)
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div class="page-container" style="max-width: 1000px">
    <div v-if="loading" class="loading-state">加载中...</div>
    <div v-else-if="!gallery" class="loading-state">展馆不存在</div>
    <template v-else>
      <!-- Action Bar -->
      <div class="action-bar">
        <button class="back-btn" @click="router.back()">← 返回</button>
        <button class="share-btn" @click="shareGallery">
          {{ copied ? '✅ 已复制' : '🔗 分享展馆' }}
        </button>
      </div>

      <!-- User Header -->
      <div class="user-header">
        <div
          class="user-avatar"
          :style="{ backgroundImage: gallery.user.avatar ? `url(${imgUrl(gallery.user.avatar)})` : 'none' }"
        >
          {{ gallery.user.avatar ? '' : gallery.user.username?.charAt(0).toUpperCase() || '?' }}
        </div>
        <div class="user-info">
          <h1 class="user-name">{{ gallery.user.username }} 的展馆</h1>
          <p class="user-bio">{{ gallery.user.bio || '这个人很懒，什么都没写...' }}</p>
          <div class="user-stats">
            <span>🎨 {{ gallery.works.length }} 件作品</span>
            <span>📂 {{ gallery.sections.length }} 个分区</span>
          </div>
        </div>
      </div>

      <!-- Sections -->
      <div class="sections-block" v-if="gallery.sections.length > 0">
        <h2 class="block-title">📂 分区</h2>
        <div class="section-grid">
          <div class="section-card" v-for="s in gallery.sections" :key="s.id">
            <div class="section-icon">📁</div>
            <div class="section-body">
              <h3>{{ s.name }}</h3>
              <p v-if="s.description">{{ s.description }}</p>
            </div>
          </div>
        </div>
      </div>

      <!-- Works -->
      <div class="works-block">
        <h2 class="block-title">🎨 作品</h2>
        <div class="work-list" v-if="gallery.works.length > 0">
          <div
            class="work-card"
            v-for="w in gallery.works"
            :key="w.id"
            @click="router.push(`/work/${w.id}`)"
          >
            <div class="work-cover">
              <div
                class="work-cover-img"
                :style="{ backgroundImage: w.cover ? `url(${imgUrl(w.cover)})` : 'none' }"
              >
                <span v-if="!w.cover" class="work-cover-placeholder">{{ w.type === 'image' ? '📷' : '📝' }}</span>
              </div>
            </div>
            <div class="work-info">
              <h3 class="work-title">{{ w.title }}</h3>
              <div class="work-stats">
                <span>👁 {{ w.view_count }}</span>
                <span>❤️ {{ w.like_count }}</span>
              </div>
            </div>
          </div>
        </div>
        <div v-else class="empty-state"><p>暂无作品</p></div>
      </div>
    </template>
  </div>
</template>

<style scoped>
.loading-state {
  text-align: center;
  padding: 80px 0;
  color: #94a3b8;
}

.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 28px;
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
.share-btn {
  padding: 8px 20px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  background: white;
  color: #64748b;
  cursor: pointer;
  font-size: 0.88em;
  transition: all 0.2s;
  font-family: inherit;
}
.share-btn:hover {
  border-color: #4f46e5;
  color: #4f46e5;
}

/* User Header */
.user-header {
  display: flex;
  gap: 28px;
  align-items: flex-start;
  padding: 32px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
  margin-bottom: 32px;
}
.user-avatar {
  width: 88px;
  height: 88px;
  border-radius: 50%;
  background: linear-gradient(135deg, #4f46e5, #7c3aed);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.8em;
  font-weight: 600;
  flex-shrink: 0;
  background-size: cover !important;
  background-position: center !important;
}
.user-info { flex: 1; }
.user-name {
  font-size: 1.5em;
  font-weight: 600;
  margin-bottom: 8px;
}
.user-bio {
  color: #64748b;
  margin-bottom: 12px;
  font-size: 0.92em;
}
.user-stats {
  display: flex;
  gap: 20px;
  font-size: 0.85em;
  color: #94a3b8;
}

/* Sections */
.sections-block { margin-bottom: 40px; }
.block-title {
  font-size: 1.1em;
  font-weight: 600;
  margin-bottom: 16px;
  color: #1a1a2e;
}
.section-grid {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}
.section-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 18px 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
  flex: 1;
  min-width: 200px;
  transition: box-shadow 0.2s;
}
.section-card:hover {
  box-shadow: 0 4px 12px rgba(0,0,0,0.08);
}
.section-icon {
  font-size: 1.5em;
  flex-shrink: 0;
}
.section-body h3 {
  font-size: 0.95em;
  font-weight: 600;
  margin-bottom: 4px;
}
.section-body p {
  color: #94a3b8;
  font-size: 0.85em;
}

/* Works Grid */
.works-block { margin-bottom: 40px; }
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
  width: 100px;
  height: 76px;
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
  font-size: 1.4em;
  opacity: 0.5;
}
.work-info {
  flex: 1;
  padding: 14px 18px;
  min-width: 0;
}
.work-title {
  font-size: 0.95em;
  font-weight: 600;
  margin-bottom: 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.work-stats {
  display: flex;
  gap: 16px;
  font-size: 0.82em;
  color: #94a3b8;
}
</style>
