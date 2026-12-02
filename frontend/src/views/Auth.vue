<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { BriefcaseBusiness, Eye, EyeOff, GraduationCap } from 'lucide-vue-next'
import { api, setSession } from '../api'

const route = useRoute()
const router = useRouter()
const registration = computed(() => route.path === '/register')
const form = reactive({ username: '', password: '', role: 'SEEKER' })
const busy = ref(false)
const visible = ref(false)
const error = ref('')
const notice = ref('')
const next = computed(() => typeof route.query.next === 'string' && /^\/(?!\/)/.test(route.query.next) ? route.query.next : '')
watch(() => route.path, () => { error.value = ''; notice.value = ''; visible.value = false })

async function submit() {
  busy.value = true
  error.value = ''
  notice.value = ''
  try {
    const credentials = { username: form.username, password: form.password }
    if (registration.value) {
      await api('/auth/register', { method: 'POST', body: { ...credentials, role: form.role } })
      form.password = ''
      await router.replace({ path: '/login', query: next.value ? { next: next.value } : {} })
      notice.value = '注册成功，请登录。'
    } else {
      const data = await api('/auth/login', { method: 'POST', body: credentials })
      setSession(data)
      await router.replace(next.value || (data.user.role === 'EMPLOYER' ? '/employer' : '/'))
    }
  } catch (err) {
    error.value = err.message
  } finally {
    busy.value = false
  }
}
</script>

<template>
  <div class="shell auth-page">
    <section class="surface auth-card" :aria-label="registration ? '注册账号' : '登录'">
      <span class="brand-mark"><GraduationCap :size="28" /></span>
      <h1>{{ registration ? '创建账号' : '登录校园职聘' }}</h1>
      <p class="lede">{{ registration ? '选择身份，开始找工作或发布职位。' : '登录后即可继续你的求职或招聘流程。' }}</p>
      <form class="field-stack" @submit.prevent="submit">
        <fieldset v-if="registration" class="role-choices">
          <legend>选择身份</legend>
          <label :class="{ selected: form.role === 'SEEKER' }">
            <input v-model="form.role" type="radio" name="role" value="SEEKER" /> <GraduationCap :size="18" /> 求职者
          </label>
          <label :class="{ selected: form.role === 'EMPLOYER' }">
            <input v-model="form.role" type="radio" name="role" value="EMPLOYER" /> <BriefcaseBusiness :size="18" /> 招聘者
          </label>
        </fieldset>
        <label class="field">用户名
          <input v-model.trim="form.username" required minlength="4" maxlength="30" pattern="[A-Za-z0-9_]{4,30}"
                 autocomplete="username" placeholder="4–30 位字母、数字或下划线" />
        </label>
        <label class="field">密码
          <span class="password-field">
            <input v-model="form.password" required minlength="8" maxlength="72" :type="visible ? 'text' : 'password'"
                   :autocomplete="registration ? 'new-password' : 'current-password'" placeholder="输入至少 8 位密码" />
            <button class="icon-button" type="button" :aria-label="visible ? '隐藏密码' : '显示密码'" @click="visible = !visible">
              <EyeOff v-if="visible" :size="19" /><Eye v-else :size="19" />
            </button>
          </span>
        </label>
        <p v-if="error" class="notification failure" role="alert">{{ error }}</p>
        <p v-if="notice" class="notification success" role="status">{{ notice }}</p>
        <button class="button lime" :disabled="busy">{{ busy ? '正在提交…' : registration ? '注册账号' : '登录' }}</button>
      </form>
      <p class="auth-switch">
        {{ registration ? '已有账号？' : '还没有账号？' }}
        <RouterLink :to="{ path: registration ? '/login' : '/register', query: next ? { next } : {} }">
          {{ registration ? '前往登录' : '注册账号' }}
        </RouterLink>
      </p>
    </section>
  </div>
</template>
