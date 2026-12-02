<script setup>
import { onMounted, reactive, ref } from 'vue'
import { BriefcaseBusiness, Pencil, Plus } from 'lucide-vue-next'
import { api, date, salary, types } from '../api'

const blank = () => ({ title: '', company: '', city: '', type: 'INTERNSHIP', salaryMin: null, salaryMax: null, description: '' })
const form = reactive(blank())
const jobs = ref([])
const loading = ref(true)
const busy = ref(false)
const showForm = ref(false)
const editing = ref(null)
const pendingClose = ref(null)
const error = ref('')
const actionError = ref('')
const notice = ref('')
const smallFields = [
  { key: 'title', label: '职位名称', length: 100, hint: '例如：Java 后端实习生' },
  { key: 'company', label: '公司名称', length: 100, hint: '填写招聘单位名称' },
  { key: 'city', label: '工作城市', length: 40, hint: '例如：杭州' },
]

async function load() {
  loading.value = true
  error.value = ''
  try {
    jobs.value = await api('/employer/jobs', { auth: true })
  } catch (err) {
    error.value = err.message
  } finally {
    loading.value = false
  }
}
onMounted(load)

function openForm(job) {
  pendingClose.value = null
  editing.value = job?.id ?? null
  const values = blank()
  if (job) for (const key of Object.keys(values)) values[key] = job[key]
  Object.assign(form, values)
  actionError.value = ''
  notice.value = ''
  showForm.value = true
}

async function save() {
  actionError.value = ''
  if (form.salaryMin > form.salaryMax) {
    actionError.value = '薪资上限须大于或等于下限。'
    return
  }
  busy.value = true
  const id = editing.value
  try {
    const result = await api(id ? '/employer/jobs/' + id : '/employer/jobs', {
      method: id ? 'PUT' : 'POST', body: { ...form }, auth: true,
    })
    jobs.value = id ? jobs.value.map(job => job.id === id ? result : job) : [result, ...jobs.value]
    showForm.value = false
    notice.value = id ? '职位已更新。' : '职位已发布，访客现在可以浏览了。'
  } catch (err) {
    actionError.value = err.message
  } finally {
    busy.value = false
  }
}
async function close() {
  const id = pendingClose.value.id
  busy.value = true
  actionError.value = ''
  notice.value = ''
  try {
    const result = await api('/employer/jobs/' + id + '/close', { method: 'PATCH', auth: true })
    jobs.value = jobs.value.map(job => job.id === id ? result : job)
    pendingClose.value = null
    notice.value = '职位已下架。'
  } catch (err) {
    actionError.value = err.message
  } finally {
    busy.value = false
  }
}
</script>

<template>
  <div class="shell inner-page">
    <header class="page-heading heading-action">
      <div><h1>招聘工作台</h1><p>发布职位，并管理你已发布的实习和全职机会。</p></div>
      <button class="button lime" :disabled="busy || loading || !!error" @click="openForm(null)"><Plus :size="18" />发布职位</button>
    </header>
    <div v-if="loading" class="state" role="status">正在加载职位…</div>
    <div v-else-if="error" class="state" role="alert"><p>{{ error }}</p><button class="button line" @click="load">重新加载</button></div>
    <template v-else>
      <p v-if="notice" class="notification success workspace-notice" role="status">{{ notice }}</p>
      <form v-if="showForm" class="surface workspace-form employer-form" @submit.prevent="save">
        <h2>{{ editing ? '编辑职位' : '新职位' }}</h2>
        <div class="form-grid">
          <label v-for="field in smallFields" :key="field.key" class="field">{{ field.label }}
            <input v-model.trim="form[field.key]" required :maxlength="field.length" :placeholder="field.hint" />
          </label>
          <label class="field">职位类型
            <select v-model="form.type"><option v-for="(label, value) in types" :key="value" :value="value">{{ label }}</option></select>
          </label>
          <label class="field">最低月薪（元）
            <input v-model.number="form.salaryMin" type="number" min="0" max="1000000" step="1" required />
          </label>
          <label class="field">最高月薪（元）
            <input v-model.number="form.salaryMax" type="number" min="0" max="1000000" step="1" required />
          </label>
          <label class="field full">职位描述
            <textarea v-model.trim="form.description" rows="5" maxlength="5000" required placeholder="填写工作内容、任职要求与申请说明"></textarea>
          </label>
        </div>
        <p v-if="actionError" class="notification failure" role="alert">{{ actionError }}</p>
        <div class="row-actions">
          <button class="button lime" :disabled="busy">{{ busy ? '正在保存…' : editing ? '保存修改' : '确认发布' }}</button>
          <button class="button line" type="button" :disabled="busy" @click="showForm = false; actionError = ''">取消</button>
        </div>
      </form>
      <section v-if="pendingClose" class="surface workspace-form employer-form" aria-label="确认下架">
        <h2>下架「{{ pendingClose.title }}」？</h2>
        <p>下架后职位将从公开列表移除，已有投递和收藏会保留。</p>
        <p v-if="actionError" class="notification failure" role="alert">{{ actionError }}</p>
        <div class="row-actions">
          <button class="button danger" :disabled="busy" @click="close">确认下架</button>
          <button class="button line" :disabled="busy" @click="pendingClose = null">取消</button>
        </div>
      </section>
      <section v-if="!jobs.length" class="state">
        <BriefcaseBusiness :size="28" /><p>你还没有发布职位。</p>
      </section>
      <div v-else class="surface record-list">
        <article v-for="job in jobs" :key="job.id" class="record-row">
          <div>
            <h2><RouterLink v-if="job.status === 'OPEN'" :to="'/jobs/' + job.id">{{ job.title }}</RouterLink><span v-else>{{ job.title }}</span></h2>
            <p>{{ job.company }} · {{ job.city }} · {{ types[job.type] }} · {{ salary(job.salaryMin, job.salaryMax) }}</p>
          </div>
          <div class="record-status">
            <span class="pill" :class="{ muted: job.status === 'CLOSED' }">{{ job.status === 'OPEN' ? '招聘中' : '已下架' }}</span>
            <time :datetime="job.createdAt">{{ date(job.createdAt) }}</time>
          </div>
          <div v-if="job.status === 'OPEN'" class="row-actions">
            <button class="button line compact" :disabled="busy" @click="openForm(job)"><Pencil :size="15" />编辑</button>
            <button class="button line compact" :disabled="busy" @click="pendingClose = job; showForm = false; actionError = ''">下架</button>
          </div>
        </article>
      </div>
    </template>
  </div>
</template>
