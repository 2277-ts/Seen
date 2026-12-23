import axios from 'axios'

const API_BASE = ''

export function imgUrl(path: string | null | undefined): string {
  if (!path) return ''
  if (path.startsWith('http://') || path.startsWith('https://')) return path
  return `${API_BASE}${path}`
}

const api = axios.create({
  baseURL: `${API_BASE}/api`,
  timeout: 10000,
})

api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

api.interceptors.response.use(
  res => res,
  err => {
    if (err.response?.status === 401) {
      localStorage.clear()
      window.location.href = '/#/login'
    }
    return Promise.reject(err)
  }
)

// ── 用户 ──
export const getMyInfo = () => api.get('/user/me')
export const updateMyInfo = (data: any) => api.put('/user/me', data)

// ── 作品 ──
export const createWork = (data: any) => api.post('/work', data)
export const listMyWorks = () => api.get('/work')
export const deleteWork = (id: number) => api.delete(`/work/${id}`)

// ── 收藏 ──
export const getMyFavorites = () => api.get('/interaction/favorite')

// ── 分区 ──
export const getMySections = () => api.get('/section/my')
export const createSection = (data: any) => api.post('/section', data)
export const deleteSection = (id: number) => api.delete(`/section/${id}`)

// ── 上传 ──
export const uploadImage = (file: File) => {
  const form = new FormData()
  form.append('file', file)
  return api.post('/upload/image', form, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
}

// ── 看板 ──
export const getDashboardStats = () => api.get('/dashboard/stats')
export const getDashboardTrend = (days = 7) => api.get('/dashboard/trend', { params: { days } })
export const getHotWorksDashboard = (topN = 5) => api.get('/dashboard/hot-works', { params: { top_n: topN } })

export default api
