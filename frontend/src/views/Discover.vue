<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { BriefcaseBusiness, ChevronLeft, ChevronRight, MapPin, Search, SlidersHorizontal } from 'lucide-vue-next'
import { api, types } from '../api'
import JobCard from '../components/JobCard.vue'

const route = useRoute()
const router = useRouter()
const keyword = ref('')
const city = ref('')
const selectedType = ref('')
const result = ref(null)
const loading = ref(true)
const error = ref('')
const reload = ref(0)
const jobsHeading = ref(null)
const pageSize = 9
const page = computed(() => Math.max(1, Math.min(100000, Number.parseInt(route.query.page, 10) || 1)))
const pages = computed(() => Math.max(1, Math.ceil((result.value?.total ?? 0) / pageSize)))
const textQuery = (value, max) => typeof value === 'string' ? value.slice(0, max) : ''

watch([() => route.query, reload], async ([query], previous, cleanup) => {
  const controller = new AbortController()
  cleanup(() => controller.abort())
  keyword.value = textQuery(query.keyword, 100)
  city.value = textQuery(query.city, 40)
  selectedType.value = Object.hasOwn(types, query.type) ? query.type : ''
  const params = new URLSearchParams({ page: page.value, size: pageSize })
  for (const [key, value] of [['keyword', keyword.value], ['city', city.value], ['type', selectedType.value]]) {
    if (value) params.set(key, value)
  }
  loading.value = true
  error.value = ''
  try {
    result.value = await api('/jobs?' + params, { signal: controller.signal })
    if (page.value > pages.value) router.replace({ query: { ...query, page: String(pages.value) } })
  } catch (err) {
    if (!controller.signal.aborted) error.value = err.message
  } finally {
    if (!controller.signal.aborted) loading.value = false
  }
}, { immediate: true })

function search(type = selectedType.value) {
  const query = {}
  if (keyword.value.trim()) query.keyword = keyword.value.trim()
  if (city.value.trim()) query.city = city.value.trim()
  if (type) query.type = type
  router.push({ path: '/', query })
}
function go(next) {
  router.push({ query: { ...route.query, page: String(next) } })
  jobsHeading.value?.scrollIntoView({ block: 'start', behavior: 'smooth' })
}
function reset() {
  keyword.value = ''
  city.value = ''
  search('')
}
</script>

<template>
  <div class="shell discovery">
    <section class="hero" aria-labelledby="hero-heading">
      <div class="hero-copy">
        <div class="hero-label"><BriefcaseBusiness :size="16" /> 实习与校园招聘</div>
        <h1 id="hero-heading">下一站，<br /><span>我的职场。</span></h1>
        <p>从第一份实习到第一份全职，<br class="wide-only" />找到适合你的校园招聘机会。</p>
      </div>
      <div class="hero-art" role="img" aria-label="大学生在校园图书馆外交流"></div>
    </section>

    <form class="search-panel" role="search" @submit.prevent="search()">
      <label class="search-field">
        <Search :size="21" />
        <span class="sr-only">职位或公司关键词</span>
        <input v-model="keyword" maxlength="100" placeholder="搜索职位或公司" />
      </label>
      <label class="search-field city-field">
        <MapPin :size="20" />
        <span class="sr-only">城市</span>
        <input v-model="city" maxlength="40" placeholder="输入城市" />
      </label>
      <button class="button lime search-submit" type="submit">搜索职位</button>
    </form>

    <section class="listings" aria-labelledby="jobs-heading" :aria-busy="loading">
      <div ref="jobsHeading" class="section-heading">
        <div>
          <h2 id="jobs-heading">探索职位</h2>
          <p v-if="!error && !loading" aria-live="polite">共 {{ result?.total ?? 0 }} 个开放职位</p>
        </div>
        <div class="filters" aria-label="职位类型">
          <SlidersHorizontal :size="17" class="filters-icon" />
          <button v-for="(label, value) in { '': '全部职位', ...types }" :key="value"
                  :class="{ active: selectedType === value }" :aria-pressed="selectedType === value"
                  @click="search(value)">{{ label }}</button>
        </div>
      </div>
      <div v-if="loading" class="state" role="status">正在加载职位…</div>
      <div v-else-if="error" class="state" role="alert"><p>{{ error }}</p><button class="button line" @click="reload++">重新加载</button></div>
      <div v-else-if="!result?.items.length" class="state">
        <BriefcaseBusiness :size="28" />
        <p>暂无匹配的职位</p>
        <button v-if="Object.keys(route.query).length" class="button line" @click="reset">清空筛选</button>
      </div>
      <div v-else class="card-grid">
        <JobCard v-for="job in result.items" :key="job.id" :job="job" />
      </div>
      <nav v-if="!loading && !error && pages > 1" class="pagination" aria-label="职位翻页">
        <button class="button line compact" :disabled="page <= 1" @click="go(page - 1)"><ChevronLeft :size="17" />上一页</button>
        <span aria-live="polite">第 {{ page }} / {{ pages }} 页</span>
        <button class="button line compact" :disabled="page >= pages" @click="go(page + 1)">下一页<ChevronRight :size="17" /></button>
      </nav>
    </section>
  </div>
</template>
