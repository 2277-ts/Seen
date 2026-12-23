<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import api, { imgUrl } from '../api'

const route = useRoute()
const work = ref<any>(null)
const loading = ref(true)
const copied = ref(false)
const isLiked = ref(false)
const isFavorited = ref(false)
const comments = ref<any[]>([])
const commentText = ref('')
const isLoggedIn = computed(() => !!localStorage.getItem('token'))
const currentUserId = computed(() => Number(localStorage.getItem('user_id')))

onMounted(async () => {
  try {
    const res = await api.get(`/work/${route.params.id}`)
    work.value = res.data
    loadComments()
    if (isLoggedIn.value) {
      loadInteractionStatus()
    }
  } catch (e) {
    console.log('获取作品失败', e)
  } finally {
    loading.value = false
  }
})

async function loadInteractionStatus() {
  try {
    const [likeRes, favRes] = await Promise.all([
      api.get(`/interaction/like/${route.params.id}`),
      api.get(`/interaction/favorite/${route.params.id}`),
    ])
    isLiked.value = likeRes.data.is_liked
    isFavorited.value = favRes.data.is_favorited
  } catch {}
}

async function loadComments() {
  try {
    const res = await api.get(`/interaction/comment/${route.params.id}`)
    comments.value = res.data.comments
  } catch {}
}

async function toggleLike() {
  if (!isLoggedIn.value) return alert('请先登录')
  try {
    const res = await api.post(`/interaction/like/${route.params.id}`)
    isLiked.value = res.data.is_liked
    if (work.value) work.value.like_count = res.data.like_count
  } catch {}
}

async function toggleFavorite() {
  if (!isLoggedIn.value) return alert('请先登录')
  try {
    const res = await api.post(`/interaction/favorite/${route.params.id}`)
    isFavorited.value = res.data.is_favorited
    if (work.value) work.value.favorite_count = res.data.favorite_count
  } catch {}
}

async function submitComment() {
  if (!isLoggedIn.value) return alert('请先登录')
  if (!commentText.value.trim()) return
  try {
    const res = await api.post(`/interaction/comment/${route.params.id}`, {
      content: commentText.value.trim()
    })
    comments.value.unshift(res.data)
    if (work.value) work.value.comment_count++
    commentText.value = ''
  } catch {}
}

async function handleDeleteComment(commentId: number) {
  if (!confirm('确定删除这条评论？')) return
  try {
    await api.delete(`/interaction/comment/${commentId}`)
    comments.value = comments.value.filter(c => c.id !== commentId)
    if (work.value) work.value.comment_count = Math.max(0, work.value.comment_count - 1)
  } catch {}
}

function shareLink() {
  const url = window.location.href
  navigator.clipboard.writeText(url)
  copied.value = true
  setTimeout(() => copied.value = false, 2000)
}
</script>

<template>
  <div class="page-container" style="max-width: 800px">
    <div v-if="loading" class="loading-state">加载中...</div>
    <div v-else-if="!work" class="loading-state">作品不存在</div>
    <template v-else>
      <!-- Back -->
      <button class="back-btn" @click="$router.back()">← 返回</button>

      <!-- Header -->
      <div class="work-header">
        <div class="work-type-badge">{{ work.type === 'image' ? '📷 图片' : '📝 文字' }}</div>
        <h1 class="work-title">{{ work.title }}</h1>
      </div>

      <!-- Action Bar -->
      <div class="action-bar">
        <button class="action-btn" :class="{ 'is-active': isLiked }" @click="toggleLike">
          <span class="action-icon">{{ isLiked ? '❤️' : '🤍' }}</span>
          <span>{{ work.like_count }}</span>
        </button>
        <button class="action-btn" :class="{ 'is-active': isFavorited }" @click="toggleFavorite">
          <span class="action-icon">{{ isFavorited ? '⭐' : '☆' }}</span>
          <span>{{ work.favorite_count }}</span>
        </button>
        <button class="action-btn share-btn" @click="shareLink">
          <span class="action-icon">🔗</span>
          <span>{{ copied ? '已复制' : '分享' }}</span>
        </button>
        <div class="action-stats-right">
          <span class="stat-item">👁 {{ work.view_count }}</span>
          <span class="stat-item">💬 {{ work.comment_count }}</span>
        </div>
      </div>

      <!-- Description -->
      <p class="work-desc" v-if="work.description">{{ work.description }}</p>

      <!-- Content -->
      <div v-if="work.type === 'image' && work.images" class="work-images">
        <img v-for="img in work.images.split(',')" :key="img" :src="imgUrl(img)" class="work-image" />
      </div>
      <div v-else-if="work.type === 'text'" class="work-text">{{ work.content }}</div>

      <!-- Comments -->
      <section class="comments-section">
        <h2 class="comments-heading">💬 评论 ({{ work.comment_count }})</h2>

        <div v-if="isLoggedIn" class="comment-form">
          <textarea v-model="commentText" placeholder="写下你的评论..." rows="3" class="input"></textarea>
          <button class="btn btn-primary" @click="submitComment">发表评论</button>
        </div>
        <p v-else class="comment-login-hint">
          <router-link to="/login" class="comment-login-link">登录</router-link>后可以评论
        </p>

        <div class="comment-list" v-if="comments.length > 0">
          <div class="comment-item" v-for="c in comments" :key="c.id">
            <div class="comment-avatar">
              {{ c.username?.charAt(0).toUpperCase() || '?' }}
            </div>
            <div class="comment-body">
              <div class="comment-header">
                <span class="comment-user">{{ c.username }}</span>
                <span class="comment-time">{{ c.created_at?.slice(0, 10) }}</span>
                <span v-if="c.user_id === work.user_id" class="comment-badge">作者</span>
                <button
                  v-if="c.user_id === currentUserId"
                  class="comment-del"
                  @click="handleDeleteComment(c.id)"
                >删除</button>
              </div>
              <div class="comment-content">{{ c.content }}</div>
            </div>
          </div>
        </div>
        <div v-else class="empty-state" style="padding: 40px 0">
          <p>暂无评论</p>
        </div>
      </section>
    </template>
  </div>
</template>

<style scoped>
.loading-state {
  text-align: center;
  padding: 80px 0;
  color: #94a3b8;
}

.back-btn {
  border: none;
  background: none;
  color: #64748b;
  cursor: pointer;
  font-size: 0.9em;
  padding: 0;
  margin-bottom: 20px;
  font-family: inherit;
  transition: color 0.2s;
}
.back-btn:hover { color: #4f46e5; }

/* Header */
.work-header { margin-bottom: 20px; }
.work-type-badge {
  display: inline-block;
  padding: 2px 12px;
  border-radius: 6px;
  background: #f1f5f9;
  font-size: 0.8em;
  color: #64748b;
  margin-bottom: 12px;
}
.work-title {
  font-size: 2em;
  font-weight: 700;
  line-height: 1.3;
  color: #1a1a2e;
}

/* Action Bar */
.action-bar {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 16px 0;
  border-top: 1px solid #f1f5f9;
  border-bottom: 1px solid #f1f5f9;
  margin-bottom: 24px;
}
.action-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  background: white;
  cursor: pointer;
  font-size: 0.9em;
  color: #64748b;
  transition: all 0.2s;
  font-family: inherit;
}
.action-btn:hover {
  border-color: #cbd5e1;
  background: #f8fafc;
}
.action-btn.is-active {
  border-color: #f43f5e;
  background: rgba(244,63,94,0.04);
  color: #f43f5e;
}
.action-icon { font-size: 1em; }
.share-btn.is-active {
  border-color: #10b981;
  color: #10b981;
}
.action-stats-right {
  margin-left: auto;
  display: flex;
  gap: 16px;
  color: #94a3b8;
  font-size: 0.9em;
}

/* Content */
.work-desc {
  color: #475569;
  line-height: 1.8;
  margin-bottom: 24px;
  font-size: 0.95em;
}
.work-images {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-bottom: 40px;
}
.work-image {
  max-width: 100%;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
}
.work-text {
  line-height: 1.8;
  font-size: 1.05em;
  color: #1a1a2e;
  white-space: pre-wrap;
  margin-bottom: 40px;
}

/* Comments */
.comments-section { margin-top: 40px; }
.comments-heading {
  font-size: 1.15em;
  font-weight: 600;
  margin-bottom: 20px;
}
.comment-form {
  margin-bottom: 24px;
}
.comment-form textarea {
  width: 100%;
  box-sizing: border-box;
  margin-bottom: 8px;
}
.comment-login-hint {
  color: #94a3b8;
  margin-bottom: 24px;
  font-size: 0.9em;
}
.comment-login-link {
  color: #4f46e5;
  text-decoration: none;
  font-weight: 500;
}
.comment-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.comment-item {
  display: flex;
  gap: 12px;
  padding: 16px;
  background: #f8fafc;
  border-radius: 12px;
}
.comment-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, #4f46e5, #7c3aed);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.85em;
  font-weight: 600;
  flex-shrink: 0;
}
.comment-body { flex: 1; min-width: 0; }
.comment-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
  font-size: 0.88em;
  flex-wrap: wrap;
}
.comment-user {
  font-weight: 600;
  color: #1a1a2e;
}
.comment-time {
  color: #94a3b8;
  font-size: 0.92em;
}
.comment-badge {
  padding: 1px 8px;
  border-radius: 4px;
  background: rgba(79,70,229,0.08);
  color: #4f46e5;
  font-size: 0.85em;
  font-weight: 500;
}
.comment-del {
  margin-left: auto;
  border: none;
  background: none;
  color: #94a3b8;
  cursor: pointer;
  font-size: 0.92em;
  padding: 0;
  font-family: inherit;
}
.comment-del:hover {
  color: #ef4444;
}
.comment-content {
  line-height: 1.6;
  color: #475569;
  font-size: 0.92em;
}
</style>
