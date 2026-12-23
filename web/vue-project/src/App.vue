<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const router = useRouter()
const route = useRoute()

const isLoggedIn = computed(() => {
  route.fullPath
  return !!localStorage.getItem('token')
})
const username = computed(() => {
  route.fullPath
  return localStorage.getItem('username') || ''
})

function logout() {
  localStorage.removeItem('token')
  localStorage.removeItem('username')
  localStorage.removeItem('user_id')
  router.push('/')
}
</script>

<template>
  <div class="app">
    <header class="header">
      <div class="header-inner">
        <router-link to="/" class="logo">Seen</router-link>
        <nav class="nav">
          <router-link to="/" class="nav-link" :class="{ active: route.path === '/' }">首页</router-link>
          <router-link to="/ranking" class="nav-link" :class="{ active: route.path === '/ranking' }">排行榜</router-link>
          <template v-if="isLoggedIn">
            <router-link to="/create" class="nav-link">发布</router-link>
            <router-link to="/dashboard" class="nav-link">看板</router-link>
          </template>
        </nav>
        <div class="header-right">
          <template v-if="isLoggedIn">
            <router-link to="/profile" class="user-btn">
              <span class="user-avatar-small">{{ username.charAt(0).toUpperCase() }}</span>
              <span class="user-name">{{ username }}</span>
            </router-link>
            <button class="btn-ghost" @click="logout">退出</button>
          </template>
          <router-link v-else to="/login" class="btn-primary-sm">登录</router-link>
        </div>
      </div>
    </header>
    <main class="main">
      <router-view />
    </main>
  </div>
</template>

<style>
* { margin: 0; padding: 0; box-sizing: border-box; }
body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
  color: #1a1a2e;
  background: #f5f6fa;
  -webkit-font-smoothing: antialiased;
}

/* ===== Header ===== */
.header {
  background: rgba(255,255,255,0.85);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-bottom: 1px solid rgba(0,0,0,0.06);
  position: sticky;
  top: 0;
  z-index: 100;
}
.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 32px;
}

.logo {
  font-size: 1.5em;
  font-weight: 700;
  color: #1a1a2e;
  text-decoration: none;
  letter-spacing: -0.5px;
  background: linear-gradient(135deg, #1a1a2e 0%, #4f46e5 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  flex-shrink: 0;
}

.nav {
  display: flex;
  align-items: center;
  gap: 4px;
}
.nav-link {
  text-decoration: none;
  color: #64748b;
  font-weight: 500;
  font-size: 0.92em;
  padding: 8px 16px;
  border-radius: 8px;
  transition: all 0.2s;
}
.nav-link:hover {
  color: #1a1a2e;
  background: rgba(79,70,229,0.06);
}
.nav-link.active {
  color: #4f46e5;
  background: rgba(79,70,229,0.08);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.user-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  text-decoration: none;
  padding: 6px 12px;
  border-radius: 8px;
  transition: background 0.2s;
}
.user-btn:hover {
  background: rgba(0,0,0,0.04);
}
.user-avatar-small {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: linear-gradient(135deg, #4f46e5, #7c3aed);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.75em;
  font-weight: 600;
  flex-shrink: 0;
}
.user-name {
  color: #1a1a2e;
  font-weight: 500;
  font-size: 0.9em;
}

.btn-primary-sm {
  padding: 8px 20px;
  border-radius: 8px;
  background: #1a1a2e;
  color: white;
  text-decoration: none;
  font-size: 0.88em;
  font-weight: 500;
  transition: all 0.2s;
}
.btn-primary-sm:hover {
  background: #2d2d5e;
}

.btn-ghost {
  padding: 6px 14px;
  border: none;
  border-radius: 6px;
  background: transparent;
  color: #94a3b8;
  cursor: pointer;
  font-size: 0.88em;
  transition: all 0.2s;
}
.btn-ghost:hover {
  color: #ef4444;
  background: rgba(239,68,68,0.06);
}

.main {
  min-height: calc(100vh - 64px);
}

/* ===== Shared Utilities ===== */
.card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04), 0 1px 2px rgba(0,0,0,0.06);
  transition: box-shadow 0.2s;
}
.card:hover {
  box-shadow: 0 4px 12px rgba(0,0,0,0.08);
}

.page-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 24px;
}

.section-title {
  font-size: 1.25em;
  font-weight: 600;
  color: #1a1a2e;
  margin-bottom: 20px;
}

/* ===== Form Shared ===== */
.input {
  width: 100%;
  padding: 10px 14px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  font-size: 0.95em;
  font-family: inherit;
  outline: none;
  transition: border-color 0.2s, box-shadow 0.2s;
  background: white;
  box-sizing: border-box;
}
.input:focus {
  border-color: #4f46e5;
  box-shadow: 0 0 0 3px rgba(79,70,229,0.1);
}
.input::placeholder {
  color: #94a3b8;
}

textarea.input {
  resize: vertical;
  font-family: inherit;
  line-height: 1.6;
}

.btn {
  padding: 10px 24px;
  border: none;
  border-radius: 8px;
  font-size: 0.95em;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  font-family: inherit;
}
.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
.btn-primary {
  background: #1a1a2e;
  color: white;
}
.btn-primary:hover:not(:disabled) {
  background: #2d2d5e;
}
.btn-danger {
  padding: 6px 14px;
  border: none;
  border-radius: 6px;
  background: rgba(239,68,68,0.08);
  color: #ef4444;
  cursor: pointer;
  font-size: 0.85em;
  transition: all 0.2s;
  font-family: inherit;
}
.btn-danger:hover {
  background: rgba(239,68,68,0.15);
}

.empty-state {
  text-align: center;
  padding: 80px 20px;
  color: #94a3b8;
}
.empty-state p {
  margin-bottom: 16px;
}
</style>
