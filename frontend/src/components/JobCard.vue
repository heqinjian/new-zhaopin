<script setup>
import { Building2, MapPin, ChevronRight, Bookmark } from 'lucide-vue-next'
import { types, salary, date } from '../api'

defineProps({ job: { type: Object, required: true }, removable: Boolean })
defineEmits(['remove'])

function palette(company) {
  return Array.from(company).reduce((sum, letter) => sum + letter.codePointAt(0), 0) % 4
}
</script>

<template>
  <article class="job-card">
    <div class="job-card-top">
      <span class="company-mark" :class="'palette-' + palette(job.company)"><Building2 :size="22" /></span>
      <span class="pill" :class="{ muted: job.status === 'CLOSED' }">
        {{ job.status === 'CLOSED' ? '已下架' : types[job.type] }}
      </span>
    </div>
    <div class="job-card-copy">
      <h3><RouterLink v-if="job.status === 'OPEN'" :to="'/jobs/' + job.id">{{ job.title }}</RouterLink><span v-else>{{ job.title }}</span></h3>
      <p>{{ job.company }}</p>
    </div>
    <div class="job-card-meta">
      <span><MapPin :size="16" />{{ job.city }}</span>
      <strong>{{ salary(job.salaryMin, job.salaryMax) }}</strong>
    </div>
    <div class="job-card-foot">
      <time :datetime="job.createdAt">{{ date(job.createdAt) }} 发布</time>
      <button v-if="removable" class="text-action" @click="$emit('remove', job.id)"><Bookmark :size="15" />取消收藏</button>
      <RouterLink v-else-if="job.status === 'OPEN'" class="text-action" :to="'/jobs/' + job.id">查看职位<ChevronRight :size="16" /></RouterLink>
    </div>
  </article>
</template>
