<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import api from '../api'

const router = useRouter()
const isLogin = ref(true)
const username = ref('')
const password = ref('')
const confirmPassword = ref('')
const errorMsg = ref('')
const loading = ref(false)

function switchMode() {
  isLogin.value = !isLogin.value
  errorMsg.value = ''
}

async function handleSubmit() {
  errorMsg.value = ''

  if (!username.value.trim() || !password.value.trim()) {
    errorMsg.value = '请填写用户名和密码'
    return
  }

  if (!isLogin.value && password.value !== confirmPassword.value) {
    errorMsg.value = '两次密码不一致'
    return
  }

  loading.value = true
  try {
    const endpoint = isLogin.value ? '/auth/login' : '/auth/register'
    const res = await api.post(endpoint, {
      username: username.value.trim(),
      password: password.value,
    })
    localStorage.setItem('token', res.data.access_token)
    localStorage.setItem('username', res.data.username)
    localStorage.setItem('user_id', String(res.data.user_id))
    router.push('/')
  } catch (e: any) {
    errorMsg.value = e.response?.data?.detail || '操作失败，请重试'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-header">
        <h1>{{ isLogin ? '欢迎回来' : '创建账号' }}</h1>
        <p class="login-sub">{{ isLogin ? '登录到你的 Seen 展馆' : '加入 Seen，开始展示你的创作' }}</p>
      </div>

      <form @submit.prevent="handleSubmit">
        <div class="form-group">
          <label>用户名</label>
          <input
            v-model="username"
            type="text"
            placeholder="输入用户名"
            class="input"
          />
        </div>
        <div class="form-group">
          <label>密码</label>
          <input
            v-model="password"
            type="password"
            placeholder="输入密码"
            class="input"
          />
        </div>
        <div class="form-group" v-if="!isLogin">
          <label>确认密码</label>
          <input
            v-model="confirmPassword"
            type="password"
            placeholder="再次输入密码"
            class="input"
          />
        </div>

        <div class="error-msg" v-if="errorMsg">{{ errorMsg }}</div>

        <button type="submit" class="btn btn-primary btn-full" :disabled="loading">
          <span v-if="loading" class="spinner"></span>
          {{ loading ? '处理中...' : (isLogin ? '登录' : '注册') }}
        </button>
      </form>

      <div class="login-footer">
        <span>{{ isLogin ? '没有账号？' : '已有账号？' }}</span>
        <a @click.prevent="switchMode" href="#">{{ isLogin ? '注册' : '登录' }}</a>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-page {
  min-height: calc(100vh - 64px);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
}

.login-card {
  width: 100%;
  max-width: 400px;
  background: white;
  border-radius: 16px;
  padding: 40px;
  box-shadow: 0 4px 24px rgba(0,0,0,0.06);
}

.login-header {
  text-align: center;
  margin-bottom: 32px;
}
.login-logo {
  font-size: 2em;
  color: #4f46e5;
  margin-bottom: 16px;
}
.login-header h1 {
  font-size: 1.5em;
  font-weight: 600;
  color: #1a1a2e;
  margin-bottom: 8px;
}
.login-sub {
  color: #64748b;
  font-size: 0.9em;
}

.form-group {
  margin-bottom: 20px;
}
.form-group label {
  display: block;
  margin-bottom: 6px;
  font-size: 0.88em;
  font-weight: 500;
  color: #374151;
}

.error-msg {
  color: #ef4444;
  font-size: 0.88em;
  text-align: center;
  margin-bottom: 16px;
  padding: 8px 12px;
  background: rgba(239,68,68,0.06);
  border-radius: 8px;
}

.btn-full {
  width: 100%;
  padding: 12px;
  font-size: 0.95em;
}

.login-footer {
  text-align: center;
  margin-top: 24px;
  font-size: 0.88em;
  color: #64748b;
}
.login-footer a {
  color: #4f46e5;
  text-decoration: none;
  font-weight: 500;
  cursor: pointer;
}
.login-footer a:hover {
  text-decoration: underline;
}

.spinner {
  display: inline-block;
  width: 16px;
  height: 16px;
  border: 2px solid rgba(255,255,255,0.3);
  border-top-color: white;
  border-radius: 50%;
  animation: spin 0.6s linear infinite;
  margin-right: 6px;
  vertical-align: middle;
}
@keyframes spin {
  to { transform: rotate(360deg); }
}
</style>
