<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { Bookmark, Building2, CalendarDays, ChevronLeft, MapPin, Send } from 'lucide-vue-next'
import { api, date, salary, session, types } from '../api'

const route = useRoute()
const job = ref(null)
const loading = ref(true)
const busy = ref(false)
const checking = ref(false)
const error = ref('')
const message = ref('')
const actionError = ref('')
const favorite = ref(false)
const applied = ref(false)
const reload = ref(0)
const seeker = computed(() => session.user?.role === 'SEEKER')

watch([() => route.params.id, reload, seeker], async ([id], previous, cleanup) => {
  const request = new AbortController()
  cleanup(() => request.abort())
  const options = { signal: request.signal, auth: true }
  job.value = null
  favorite.value = false
  applied.value = false
  loading.value = true
  checking.value = seeker.value
  error.value = ''
  message.value = ''
  actionError.value = ''
  try {
    job.value = await api('/jobs/' + encodeURIComponent(id), { signal: request.signal })
  } catch (err) {
    if (!request.signal.aborted) {
      error.value = err.message
      checking.value = false
    }
  } finally {
    if (!request.signal.aborted) loading.value = false
  }
  if (!request.signal.aborted && seeker.value && job.value) {
    try {
      const [favorites, applications] = await Promise.all([api('/seeker/favorites', options), api('/seeker/applications', options)])
      if (request.signal.aborted) return
      favorite.value = favorites.some(item => item.id === job.value.id)
      applied.value = applications.some(item => item.job.id === job.value.id)
    } catch (err) {
      if (!request.signal.aborted) actionError.value = err.message
    } finally {
      if (!request.signal.aborted) checking.value = false
    }
  }
}, { immediate: true })

async function act(kind) {
  busy.value = true
  actionError.value = ''
  message.value = ''
  const id = job.value.id
  try {
    if (kind === 'apply') {
      await api('/seeker/applications/' + id, { method: 'POST', auth: true })
      if (job.value?.id !== id) return
      applied.value = true
      message.value = '投递成功'
    } else {
      const method = favorite.value ? 'DELETE' : 'PUT'
      await api('/seeker/favorites/' + id, { method, auth: true })
      if (job.value?.id !== id) return
      favorite.value = method === 'PUT'
      message.value = favorite.value ? '已收藏职位' : '已取消收藏'
    }
  } catch (err) {
    if (job.value?.id === id) actionError.value = err.message
  } finally {
    busy.value = false
  }
}
</script>

<template>
  <div class="shell inner-page">
    <RouterLink class="back-link" to="/"><ChevronLeft :size="18" />返回职位列表</RouterLink>
    <div v-if="loading" class="state" role="status">正在加载职位…</div>
    <div v-else-if="error" class="state" role="alert"><p>{{ error }}</p><button class="button line" @click="reload++">重新加载</button></div>
    <div v-else-if="job" class="detail-grid">
      <article class="surface detail-main">
        <span class="pill">{{ types[job.type] }}</span>
        <h1>{{ job.title }}</h1>
        <p class="detail-company"><Building2 :size="19" />{{ job.company }}</p>
        <div class="detail-meta"><span><MapPin :size="17" />{{ job.city }}</span>
          <span><CalendarDays :size="17" />{{ date(job.createdAt) }} 发布</span></div>
        <h2>职位描述</h2>
        <p class="formatted">{{ job.description }}</p>
      </article>
      <aside class="surface detail-aside">
        <span class="field-caption">月薪</span>
        <strong class="detail-salary">{{ salary(job.salaryMin, job.salaryMax) }}</strong>
        <template v-if="seeker">
          <button class="button lime" :disabled="busy || checking || applied" @click="act('apply')"><Send :size="18" />{{ applied ? '已投递' : '投递简历' }}</button>
          <button class="button line" :disabled="busy || checking" @click="act('favorite')"><Bookmark :size="18" />{{ favorite ? '取消收藏' : '收藏职位' }}</button>
          <RouterLink v-if="applied" class="text-action" to="/applications">查看我的投递</RouterLink>
          <RouterLink v-else class="text-action" to="/resume">查看我的简历</RouterLink>
        </template>
        <RouterLink v-else-if="!session.user" class="button lime" :to="{ path: '/login', query: { next: route.fullPath } }">登录后投递</RouterLink>
        <p v-if="message" class="notification success" role="status">{{ message }}</p>
        <p v-if="actionError" class="notification failure" role="alert">{{ actionError }}</p>
      </aside>
    </div>
  </div>
</template>
