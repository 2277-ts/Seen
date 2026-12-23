import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'

const routes = [
    { path: '/', name: 'Home', component: Home },
    { path: '/login', name: 'Login', component: () => import('../views/Login.vue') },
    { path: '/work/:id', name: 'WorkDetail', component: () => import('../views/WorkDetail.vue') },
    { path: '/ranking', name: 'Leaderboard', component: () => import('../views/Leaderboard.vue') },
    { path: '/gallery/:id', name: 'Gallery', component: () => import('../views/Gallery.vue') },
    { path: '/create', name: 'CreateWork', component: () => import('../views/CreateWork.vue') },
    { path: '/dashboard', name: 'Dashboard', component: () => import('../views/Dashboard.vue') },
    { path: '/profile', name: 'Profile', component: () => import('../views/Profile.vue') },
  ]
const router = createRouter({
    history: createWebHistory(),
    routes,
  })

export default router
