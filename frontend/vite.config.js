import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), 'CAMPUS_JOB_')
  const target = process.env.CAMPUS_JOB_API || env.CAMPUS_JOB_API || 'http://127.0.0.1:8080'
  const proxy = { '/api': target, '/uploads': target }
  return { plugins: [vue()], server: { host: '127.0.0.1', proxy }, preview: { host: '127.0.0.1', proxy } }
})
