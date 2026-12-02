<script setup>
import { computed, ref, watch } from 'vue'
import { Bookmark, Send } from 'lucide-vue-next'
import { api, date, salary, types } from '../api'
import JobCard from '../components/JobCard.vue'

const props = defineProps({ kind: { type: String, required: true } })
const favorites = computed(() => props.kind === 'favorites')
const rows = ref([])
const loading = ref(true)
const error = ref('')
const actionError = ref('')
const removing = new Set()
const reload = ref(0)
watch([() => props.kind, reload], async ([kind], previous, cleanup) => {
  const request = new AbortController()
  cleanup(() => request.abort())
  loading.value = true
  error.value = ''
  actionError.value = ''
  try {
    rows.value = await api('/seeker/' + kind, { auth: true, signal: request.signal })
  } catch (err) {
    if (!request.signal.aborted) error.value = err.message
  } finally {
    if (!request.signal.aborted) loading.value = false
  }
}, { immediate: true })

async function remove(id) {
  if (removing.has(id)) return
  removing.add(id)
  actionError.value = ''
  try {
    await api('/seeker/favorites/' + id, { method: 'DELETE', auth: true })
    if (favorites.value) rows.value = rows.value.filter(item => item.id !== id)
  } catch (err) {
    if (favorites.value) actionError.value = err.message
  } finally {
    removing.delete(id)
  }
}
</script>

<template>
  <div class="shell inner-page">
    <header class="page-heading"><h1>{{ favorites ? '我的收藏' : '我的投递' }}</h1>
      <p>{{ favorites ? '回顾你保存的职位。' : '在这里查看你已提交的投递。' }}</p></header>
    <div v-if="loading" class="state" role="status">正在加载…</div>
    <div v-else-if="error" class="state" role="alert"><p>{{ error }}</p><button class="button line" @click="reload++">重新加载</button></div>
    <div v-else-if="!rows.length" class="state">
      <Bookmark v-if="favorites" :size="27" /><Send v-else :size="27" />
      <p>{{ favorites ? '还没有收藏的职位' : '还没有投递记录' }}</p>
      <RouterLink class="button line" to="/">浏览职位</RouterLink>
    </div>
    <template v-else-if="favorites">
      <p v-if="actionError" class="notification failure" role="alert">{{ actionError }}</p>
      <div class="card-grid"><JobCard v-for="job in rows" :key="job.id" :job="job" removable @remove="remove" /></div>
    </template>
    <div v-else class="record-list surface">
      <article v-for="item in rows" :key="item.id" class="record-row">
        <div>
          <h2><RouterLink v-if="item.job.status === 'OPEN'" :to="'/jobs/' + item.job.id">{{ item.job.title }}</RouterLink><span v-else>{{ item.job.title }}</span></h2>
          <p>{{ item.job.company }} · {{ item.job.city }} · {{ types[item.job.type] }} · {{ salary(item.job.salaryMin, item.job.salaryMax) }}</p>
        </div>
        <div class="record-status">
          <span class="pill">已投递</span>
          <time :datetime="item.appliedAt">{{ date(item.appliedAt) }}</time>
        </div>
      </article>
    </div>
  </div>
</template>
