import { createApp } from 'vue'
import { createRouter, createWebHashHistory } from 'vue-router'
import App from './App.vue'
import Discover from './views/Discover.vue'
import JobDetail from './views/JobDetail.vue'
import Auth from './views/Auth.vue'
import Resume from './views/Resume.vue'
import Personal from './views/Personal.vue'
import Employer from './views/Employer.vue'
import { session } from './api'
import './style.css'

const router = createRouter({
  history: createWebHashHistory(),
  routes: [
    { path: '/', component: Discover },
    { path: '/jobs/:id', component: JobDetail },
    { path: '/login', component: Auth },
    { path: '/register', component: Auth },
    { path: '/resume', component: Resume, meta: { role: 'SEEKER' } },
    { path: '/favorites', component: Personal, props: { kind: 'favorites' }, meta: { role: 'SEEKER' } },
    { path: '/applications', component: Personal, props: { kind: 'applications' }, meta: { role: 'SEEKER' } },
    { path: '/employer', component: Employer, meta: { role: 'EMPLOYER' } },
    { path: '/:pathMatch(.*)*', redirect: '/' },
  ],
  scrollBehavior(to, from) {
    if (to.path !== from.path) return { top: 0 }
  },
})

router.beforeEach(to => {
  if (!to.meta.role) return
  if (!session.token) return { path: '/login', query: { next: to.fullPath } }
  if (session.user?.role !== to.meta.role) return '/'
})

createApp(App).use(router).mount('#app')
