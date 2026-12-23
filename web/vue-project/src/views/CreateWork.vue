<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api, { getMySections, uploadImage, createWork, imgUrl } from '../api'

const router = useRouter()

const workType = ref<'image' | 'text'>('image')
const title = ref('')
const description = ref('')
const content = ref('')
const sectionId = ref<number | null>(null)
const sections = ref<any[]>([])
const images = ref<string[]>([])
const uploading = ref(false)
const submitting = ref(false)

onMounted(async () => {
  try {
    const res = await getMySections()
    sections.value = res.data
  } catch {}
})

async function handleUpload(event: Event) {
  const input = event.target as HTMLInputElement
  if (!input.files?.length) return

  uploading.value = true
  for (const file of input.files) {
    try {
      const res = await uploadImage(file)
      images.value.push(res.data.url)
    } catch (e: any) {
      alert('上传失败: ' + (e.response?.data?.detail || e.message))
      break
    }
  }
  uploading.value = false
  input.value = ''
}

function removeImage(idx: number) {
  images.value.splice(idx, 1)
}

async function handleSubmit() {
  if (!title.value.trim()) {
    alert('请输入作品标题')
    return
  }
  if (workType.value === 'image' && images.value.length === 0) {
    alert('请至少上传一张图片')
    return
  }
  if (workType.value === 'text' && !content.value.trim()) {
    alert('请输入作品正文')
    return
  }

  submitting.value = true
  try {
    const data: any = {
      type: workType.value,
      title: title.value.trim(),
      description: description.value.trim(),
      cover: images.value[0] || '',
      images: images.value.join(','),
    }
    if (workType.value === 'text') {
      data.content = content.value.trim()
      data.images = ''
      data.cover = ''
    }
    if (sectionId.value) data.section_id = sectionId.value

    const res = await createWork(data)
    router.push(`/work/${res.data.id}`)
  } catch (e: any) {
    alert('发布失败: ' + (e.response?.data?.detail || e.message))
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="page-container" style="max-width: 720px">
    <h1 class="page-heading">发布作品</h1>

    <div class="card p-6">
      <div class="type-tabs">
        <button
          class="type-tab"
          :class="{ active: workType === 'image' }"
          @click="workType = 'image'"
        >
          <span class="type-tab-icon">📷</span>
          <span>图片作品</span>
        </button>
        <button
          class="type-tab"
          :class="{ active: workType === 'text' }"
          @click="workType = 'text'"
        >
          <span class="type-tab-icon">📝</span>
          <span>文字作品</span>
        </button>
      </div>

      <form @submit.prevent="handleSubmit">
        <div class="form-group">
          <label>标题 <span class="required">*</span></label>
          <input v-model="title" type="text" placeholder="作品标题" maxlength="200" class="input" />
        </div>

        <div class="form-group">
          <label>分区</label>
          <select v-model="sectionId" class="input">
            <option :value="null">无分区</option>
            <option v-for="s in sections" :key="s.id" :value="s.id">{{ s.name }}</option>
          </select>
        </div>

        <div class="form-group">
          <label>描述</label>
          <textarea v-model="description" placeholder="写一段作品描述..." rows="3" class="input"></textarea>
        </div>

        <!-- Image upload -->
        <template v-if="workType === 'image'">
          <div class="form-group">
            <label>上传图片 <span class="required">*</span></label>
            <div class="upload-area">
              <input
                type="file"
                accept="image/*"
                multiple
                @change="handleUpload"
                :disabled="uploading"
                id="file-input"
              />
              <label for="file-input" class="upload-label">
                <span class="upload-icon">+</span>
                <span>{{ uploading ? '上传中...' : '点击选择图片' }}</span>
                <span class="upload-hint">支持 jpg/png/gif/webp，单张最大 10MB</span>
              </label>
            </div>
          </div>
          <div class="preview-list" v-if="images.length > 0">
            <div class="preview-item" v-for="(img, idx) in images" :key="idx">
              <img :src="imgUrl(img)" />
              <button type="button" class="preview-remove" @click="removeImage(idx)">✕</button>
            </div>
          </div>
        </template>

        <!-- Text content -->
        <div class="form-group" v-if="workType === 'text'">
          <label>正文 <span class="required">*</span></label>
          <textarea v-model="content" placeholder="写下你的文字作品..." rows="12" class="input"></textarea>
        </div>

        <div class="form-actions">
          <button type="button" class="btn btn-ghost" @click="router.back()">取消</button>
          <button type="submit" class="btn btn-primary" :disabled="submitting || uploading">
            {{ submitting ? '发布中...' : '发布作品' }}
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<style scoped>
.page-heading {
  font-size: 1.5em;
  font-weight: 600;
  margin-bottom: 24px;
}
.p-6 { padding: 32px; }

.type-tabs {
  display: flex;
  gap: 12px;
  margin-bottom: 28px;
}
.type-tab {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 14px;
  border: 1.5px solid #e2e8f0;
  border-radius: 10px;
  background: white;
  cursor: pointer;
  font-size: 0.95em;
  font-weight: 500;
  color: #64748b;
  transition: all 0.2s;
  font-family: inherit;
}
.type-tab:hover {
  border-color: #cbd5e1;
}
.type-tab.active {
  border-color: #4f46e5;
  background: rgba(79,70,229,0.04);
  color: #4f46e5;
}
.type-tab-icon { font-size: 1.3em; }

.form-group { margin-bottom: 20px; }
.form-group label {
  display: block;
  margin-bottom: 6px;
  font-size: 0.88em;
  font-weight: 500;
  color: #374151;
}
.required { color: #ef4444; }

.upload-area {
  position: relative;
}
.upload-area input[type="file"] {
  display: none;
}
.upload-label {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 32px;
  border: 2px dashed #e2e8f0;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s;
  color: #64748b;
}
.upload-label:hover {
  border-color: #4f46e5;
  background: rgba(79,70,229,0.03);
}
.upload-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: #f1f5f9;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.5em;
  color: #94a3b8;
}
.upload-hint {
  font-size: 0.8em;
  color: #94a3b8;
}

.preview-list {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 24px;
}
.preview-item {
  width: 120px;
  height: 120px;
  border-radius: 10px;
  overflow: hidden;
  position: relative;
  border: 1px solid #f1f5f9;
}
.preview-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.preview-remove {
  position: absolute;
  top: 6px;
  right: 6px;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  border: none;
  background: rgba(0,0,0,0.6);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  font-size: 0.75em;
}

.form-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
  margin-top: 32px;
  padding-top: 20px;
  border-top: 1px solid #f1f5f9;
}
.btn-ghost {
  padding: 10px 24px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  background: white;
  color: #64748b;
  cursor: pointer;
  font-size: 0.95em;
  font-family: inherit;
  transition: all 0.2s;
}
.btn-ghost:hover {
  border-color: #cbd5e1;
}
</style>
