<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { GraduationCap, Menu, X } from 'lucide-vue-next'
import { session, setSession } from './api'

const route = useRoute()
const router = useRouter()
const menu = ref(false)
const main = ref(null)
const links = computed(() => [
  { to: '/', text: '发现职位' },
  ...(session.user?.role === 'SEEKER' ? [
    { to: '/resume', text: '我的简历' }, { to: '/favorites', text: '我的收藏' }, { to: '/applications', text: '我的投递' },
  ] : []),
  ...(session.user?.role === 'EMPLOYER' ? [{ to: '/employer', text: '招聘工作台' }] : []),
])
watch(() => route.fullPath, () => { menu.value = false })
watch(() => session.token, token => {
  if (!token && route.meta.role) router.replace({ path: '/login', query: { next: route.fullPath } })
})
function signOut() {
  router.push('/').then(() => setSession(null))
}
</script>

<template>
  <a class="skip-link" href="#main-content" @click.prevent="main?.focus()">跳到主要内容</a>
  <header class="site-header">
    <div class="shell nav-wrap">
      <RouterLink to="/" class="brand" aria-label="校园职聘首页">
        <span class="brand-mark"><GraduationCap :size="25" /></span>
        <span>校园职聘</span>
      </RouterLink>
      <button class="icon-button mobile-menu" type="button" :aria-expanded="menu" aria-controls="top-nav"
              :aria-label="menu ? '关闭菜单' : '打开菜单'" @click="menu = !menu">
        <X v-if="menu" :size="23" /><Menu v-else :size="23" />
      </button>
      <div id="top-nav" class="nav-body" :class="{ expanded: menu }">
        <nav aria-label="主导航">
          <RouterLink v-for="link in links" :key="link.to" :to="link.to" active-class="" exact-active-class="active">
            {{ link.text }}
          </RouterLink>
        </nav>
        <div v-if="session.user" class="nav-actions">
          <span class="account-name">{{ session.user.username }}</span>
          <button class="button line compact" @click="signOut">退出登录</button>
        </div>
        <div v-else class="nav-actions">
          <RouterLink class="button link compact" to="/login">登录</RouterLink>
          <RouterLink class="button dark compact" to="/register">注册账号</RouterLink>
        </div>
      </div>
    </div>
  </header>
  <main id="main-content" ref="main" tabindex="-1" class="site-main">
    <RouterView />
  </main>
  <footer class="site-footer">
    <div class="shell footer-inner">
      <RouterLink to="/" class="brand"><span class="brand-mark"><GraduationCap :size="21" /></span>校园职聘</RouterLink>
      <span>大学生实习与校园招聘平台</span>
    </div>
  </footer>
</template>
