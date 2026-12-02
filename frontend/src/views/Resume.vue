<script setup>
import { onMounted, reactive, ref } from 'vue'
import { CircleUserRound, Upload } from 'lucide-vue-next'
import { api } from '../api'

const fields = [
  { key: 'fullName', label: '姓名', length: 50, hint: '例如：林晓' },
  { key: 'email', label: '联系邮箱', length: 100, hint: '用于接收招聘联系', type: 'email' },
  { key: 'school', label: '学校', length: 100, hint: '填写学校全称' },
  { key: 'major', label: '专业', length: 100, hint: '例如：软件工程' },
  { key: 'education', label: '学历', length: 30, hint: '例如：本科' },
]
const form = reactive({ fullName: '', email: '', school: '', major: '', education: '', summary: '', avatarUrl: null })
const loading = ref(true)
const saving = ref(false)
const uploading = ref(false)
const loadError = ref('')
const error = ref('')
const notice = ref('')

async function load() {
  loading.value = true
  loadError.value = ''
  try {
    const data = await api('/seeker/resume', { auth: true })
    if (data) Object.assign(form, data)
  } catch (err) {
    loadError.value = err.message
  } finally {
    loading.value = false
  }
}
onMounted(load)

async function upload(event) {
  const input = event.target
  const file = input.files[0]
  if (!file) return
  input.value = ''
  notice.value = ''
  error.value = ''
  if (file.size > 2 * 1024 * 1024) {
    error.value = '头像不能超过 2 MiB'
    return
  }
  uploading.value = true
  try {
    const body = new FormData()
    body.append('file', file)
    const data = await api('/seeker/avatar', { method: 'POST', body, auth: true })
    form.avatarUrl = data.avatarUrl
    notice.value = '头像已上传，保存简历后生效。'
  } catch (err) {
    error.value = err.message
  } finally {
    uploading.value = false
  }
}

async function save() {
  saving.value = true
  error.value = ''
  notice.value = ''
  try {
    const data = await api('/seeker/resume', { method: 'PUT', body: { ...form }, auth: true })
    Object.assign(form, data)
    notice.value = '简历已保存，可以投递开放职位。'
  } catch (err) {
    error.value = err.message
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <div class="shell inner-page">
    <header class="page-heading"><h1>我的简历</h1><p>完善个人信息，准备好后即可投递职位。</p></header>
    <div v-if="loading" class="state" role="status">正在读取简历…</div>
    <div v-else-if="loadError" class="state" role="alert"><p>{{ loadError }}</p><button class="button line" @click="load">重新加载</button></div>
    <form v-else class="surface workspace-form" @submit.prevent="save">
      <div class="avatar-row">
        <div class="avatar-preview">
          <img v-if="form.avatarUrl" :src="form.avatarUrl" alt="个人头像" /><CircleUserRound v-else :size="42" />
        </div>
        <div>
          <label class="button line compact upload-button" :class="{ disabled: uploading || saving }">
            <Upload :size="17" />{{ uploading ? '正在上传…' : '上传头像' }}
            <input class="sr-only" type="file" accept="image/png,image/jpeg,image/gif" :disabled="uploading || saving" @change="upload" />
          </label>
          <button v-if="form.avatarUrl" type="button" class="text-action remove-avatar" :disabled="uploading || saving" @click="form.avatarUrl = null; notice = '保存简历后将移除头像。'">移除</button>
          <p class="field-caption">PNG、JPEG 或 GIF，最多 2 MiB</p>
        </div>
      </div>
      <div class="form-grid">
        <label v-for="field in fields" :key="field.key" class="field">{{ field.label }}
          <input v-model.trim="form[field.key]" required :maxlength="field.length" :type="field.type || 'text'" :placeholder="field.hint" />
        </label>
        <label class="field full">个人简介
          <textarea v-model.trim="form.summary" rows="5" maxlength="3000" placeholder="介绍你的项目、技能和实习经历"></textarea>
        </label>
      </div>
      <p v-if="notice" class="notification success" role="status">{{ notice }}</p>
      <p v-if="error" class="notification failure" role="alert">{{ error }}</p>
      <button class="button lime" :disabled="saving || uploading">{{ saving ? '正在保存…' : '保存简历' }}</button>
    </form>
  </div>
</template>
