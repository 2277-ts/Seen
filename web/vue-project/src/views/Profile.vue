<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api, {
  getMyInfo, updateMyInfo, uploadImage,
  listMyWorks, deleteWork,
  getMyFavorites,
  getMySections, createSection, deleteSection,
  imgUrl,
} from '../api'

const router = useRouter()
const activeTab = ref('works')
const user = ref<any>({})
const works = ref<any[]>([])
const favorites = ref<any[]>([])
const sections = ref<any[]>([])

const editingBio = ref(false)
const bioDraft = ref('')

const newSectionName = ref('')
const newSectionDesc = ref('')

onMounted(async () => {
  try {
    const [userRes, worksRes, favRes, secRes] = await Promise.all([
      getMyInfo(),
      listMyWorks(),
      getMyFavorites(),
      getMySections(),
    ])
    user.value = userRes.data
    works.value = worksRes.data.works || []
    favorites.value = favRes.data.items || favRes.data || []
    sections.value = secRes.data
  } catch (e) {
    console.log('加载个人中心失败', e)
  }
})

async function saveBio() {
  try {
    const res = await updateMyInfo({ bio: bioDraft.value })
    user.value.bio = res.data.bio
    editingBio.value = false
  } catch {
    alert('保存失败')
  }
}

async function handleAvatarUpload(event: Event) {
  const input = event.target as HTMLInputElement
  if (!input.files?.length) return
  const file = input.files[0]
  if (!file) return
  try {
    const uploadRes = await uploadImage(file)
    const res = await updateMyInfo({ avatar: uploadRes.data.url })
    user.value.avatar = res.data.avatar
  } catch {
    alert('头像上传失败')
  }
}

async function handleDeleteWork(workId: number) {
  if (!confirm('确定删除这个作品吗？')) return
  try {
    await deleteWork(workId)
    works.value = works.value.filter(w => w.id !== workId)
  } catch {
    alert('删除失败')
  }
}

async function handleAddSection() {
  if (!newSectionName.value.trim()) return
  try {
    const res = await createSection({ name: newSectionName.value.trim(), description: newSectionDesc.value.trim() })
    sections.value.push(res.data)
    newSectionName.value = ''
    newSectionDesc.value = ''
  } catch (e: any) {
    alert('创建分区失败: ' + (e.response?.data?.detail || e.message))
  }
}

async function handleDeleteSection(sectionId: number) {
  if (!confirm('确定删除这个分区吗？（作品不会被删除）')) return
  try {
    await deleteSection(sectionId)
    sections.value = sections.value.filter(s => s.id !== sectionId)
  } catch {
    alert('删除失败')
  }
}
</script>

<template>
  <div class="page-container" style="max-width: 800px">
    <!-- Profile Card -->
    <div class="profile-card">
      <div class="profile-avatar-wrap">
        <div
          class="profile-avatar"
          :style="{ backgroundImage: user.avatar ? `url(${imgUrl(user.avatar)})` : 'none' }"
        >
          {{ user.avatar ? '' : user.username?.charAt(0).toUpperCase() || '?' }}
        </div>
        <label class="avatar-upload">
          <input type="file" accept="image/*" @change="handleAvatarUpload" />
          <span class="avatar-upload-icon">📷</span>
        </label>
      </div>
      <div class="profile-info">
        <h1 class="profile-name">{{ user.username || '加载中...' }}</h1>
        <div class="profile-bio-wrap">
          <p v-if="!editingBio" class="profile-bio" @click="editingBio = true">
            {{ user.bio || '点击添加简介...' }}
          </p>
          <div v-else class="bio-edit">
            <textarea v-model="bioDraft" placeholder="写一段个人简介..." rows="3" class="input"></textarea>
            <div class="bio-actions">
              <button class="btn btn-primary btn-sm" @click="saveBio">保存</button>
              <button class="btn btn-ghost-sm" @click="editingBio = false">取消</button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Tabs -->
    <div class="tabs">
      <button class="tab" :class="{ active: activeTab === 'works' }" @click="activeTab = 'works'">
        <span>🎨</span> 我的作品
      </button>
      <button class="tab" :class="{ active: activeTab === 'favorites' }" @click="activeTab = 'favorites'">
        <span>⭐</span> 我的收藏
      </button>
      <button class="tab" :class="{ active: activeTab === 'sections' }" @click="activeTab = 'sections'">
        <span>📂</span> 分区管理
      </button>
    </div>

    <!-- Works -->
    <div v-if="activeTab === 'works'">
      <div class="work-list" v-if="works.length > 0">
        <div class="work-row card" v-for="w in works" :key="w.id">
          <div class="work-row-cover" :style="{ backgroundImage: w.cover ? `url(${imgUrl(w.cover)})` : 'none' }">
            <span v-if="!w.cover">{{ w.type === 'image' ? '📷' : '📝' }}</span>
          </div>
          <div class="work-row-body" @click="router.push('/work/' + w.id)">
            <h3>{{ w.title }}</h3>
            <div class="work-row-stats">
              <span>👁 {{ w.view_count }}</span>
              <span>❤️ {{ w.like_count }}</span>
              <span>⭐ {{ w.favorite_count }}</span>
            </div>
          </div>
          <button class="btn btn-danger" @click="handleDeleteWork(w.id)">删除</button>
        </div>
      </div>
      <div v-else class="empty-state">
        <p>还没有作品</p>
        <router-link to="/create" class="btn btn-primary" style="display:inline-block;text-decoration:none">去发布</router-link>
      </div>
    </div>

    <!-- Favorites -->
    <div v-if="activeTab === 'favorites'">
      <div class="work-list" v-if="favorites.length > 0">
        <div class="work-row card" v-for="f in favorites" :key="f.id" @click="router.push('/work/' + f.work_id)">
          <div class="work-row-cover" :style="{ backgroundImage: f.cover ? `url(${imgUrl(f.cover)})` : 'none' }">
            <span v-if="!f.cover">⭐</span>
          </div>
          <div class="work-row-body">
            <h3>{{ f.title }}</h3>
          </div>
        </div>
      </div>
      <div v-else class="empty-state"><p>还没有收藏的作品</p></div>
    </div>

    <!-- Sections -->
    <div v-if="activeTab === 'sections'">
      <div class="add-section">
        <input v-model="newSectionName" placeholder="分区名称" maxlength="100" class="input" />
        <input v-model="newSectionDesc" placeholder="分区描述（可选）" class="input" />
        <button class="btn btn-primary" @click="handleAddSection">创建</button>
      </div>
      <div class="section-list" v-if="sections.length > 0">
        <div class="section-row card" v-for="s in sections" :key="s.id">
          <div class="section-info">
            <h3>{{ s.name }}</h3>
            <p v-if="s.description">{{ s.description }}</p>
          </div>
          <button class="btn btn-danger" @click="handleDeleteSection(s.id)">删除</button>
        </div>
      </div>
      <div v-else class="empty-state"><p>还没有分区</p></div>
    </div>
  </div>
</template>

<style scoped>
/* Profile Card */
.profile-card {
  display: flex;
  gap: 28px;
  align-items: center;
  padding: 32px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
  margin-bottom: 28px;
}
.profile-avatar-wrap {
  position: relative;
  flex-shrink: 0;
}
.profile-avatar {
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
  background-size: cover !important;
  background-position: center !important;
}
.avatar-upload {
  position: absolute;
  bottom: 0;
  right: 0;
  cursor: pointer;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: white;
  box-shadow: 0 2px 8px rgba(0,0,0,0.12);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.85em;
  transition: transform 0.2s;
}
.avatar-upload:hover {
  transform: scale(1.1);
}
.avatar-upload input {
  display: none;
}
.profile-info { flex: 1; min-width: 0; }
.profile-name {
  font-size: 1.4em;
  font-weight: 600;
  margin-bottom: 8px;
}
.profile-bio {
  color: #64748b;
  cursor: pointer;
  padding: 4px 0;
  font-size: 0.92em;
}
.profile-bio:hover {
  color: #4f46e5;
}
.bio-edit textarea {
  width: 100%;
  box-sizing: border-box;
}
.bio-actions {
  display: flex;
  gap: 8px;
  margin-top: 8px;
}
.btn-sm {
  padding: 6px 16px;
  font-size: 0.88em;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-family: inherit;
}
.btn-ghost-sm {
  padding: 6px 16px;
  font-size: 0.88em;
  border: 1px solid #e2e8f0;
  border-radius: 6px;
  background: white;
  color: #64748b;
  cursor: pointer;
  font-family: inherit;
}

/* Tabs */
.tabs {
  display: flex;
  gap: 4px;
  margin-bottom: 24px;
  background: white;
  border-radius: 10px;
  padding: 4px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04);
}
.tab {
  flex: 1;
  padding: 10px 20px;
  border: none;
  border-radius: 8px;
  background: transparent;
  cursor: pointer;
  font-size: 0.9em;
  color: #64748b;
  font-family: inherit;
  transition: all 0.2s;
}
.tab:hover {
  color: #1a1a2e;
}
.tab.active {
  background: #1a1a2e;
  color: white;
}

/* Work List */
.work-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.work-row {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 14px;
  cursor: default;
}
.work-row-cover {
  width: 60px;
  height: 60px;
  border-radius: 10px;
  flex-shrink: 0;
  background: #f1f5f9;
  background-size: cover !important;
  background-position: center !important;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.3em;
}
.work-row-body {
  flex: 1;
  min-width: 0;
  cursor: pointer;
}
.work-row-body h3 {
  font-size: 0.95em;
  font-weight: 500;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.work-row-stats {
  display: flex;
  gap: 12px;
  font-size: 0.82em;
  color: #94a3b8;
}

/* Add Section */
.add-section {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}
.add-section .input {
  flex: 1;
  min-width: 140px;
}

/* Section List */
.section-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.section-row {
  display: flex;
  align-items: center;
  padding: 16px;
}
.section-info { flex: 1; }
.section-info h3 {
  font-size: 0.95em;
  font-weight: 500;
  margin-bottom: 4px;
}
.section-info p {
  color: #94a3b8;
  font-size: 0.85em;
}
</style>
