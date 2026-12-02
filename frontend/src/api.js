import { reactive } from 'vue'

const KEY = 'campus-job-session'
function restore() {
  try {
    const saved = JSON.parse(localStorage.getItem(KEY) || '{}')
    if (typeof saved.token === 'string' && typeof saved.user?.username === 'string'
      && ['SEEKER', 'EMPLOYER'].includes(saved.user.role)) return saved
  } catch {
    // The site can still run when browser storage is unavailable.
  }
  return { token: '', user: null }
}

export const session = reactive(restore())

export function setSession(value) {
  Object.assign(session, value || { token: '', user: null })
  try {
    if (value) localStorage.setItem(KEY, JSON.stringify(value))
    else localStorage.removeItem(KEY)
  } catch {
    // The session remains valid in this tab.
  }
}

export async function api(path, { method = 'GET', body, signal, auth = false } = {}) {
  const token = auth ? session.token : ''
  const headers = { Accept: 'application/json' }
  if (token) headers.Authorization = `Bearer ${token}`
  let payload = body
  if (body !== undefined && !(body instanceof FormData)) {
    headers['Content-Type'] = 'application/json'
    payload = JSON.stringify(body)
  }
  let response
  try {
    response = await fetch('/api' + path, { method, headers, body: payload, signal })
  } catch (error) {
    if (error.name === 'AbortError') throw error
    throw new Error('无法连接服务，请稍后重试。')
  }
  if (response.status === 401 && token && token === session.token) setSession(null)
  const result = await response.json().catch(() => null)
  if (!response.ok || result?.code !== 0) throw new Error(result?.message || '服务暂时不可用，请稍后重试。')
  return result.data
}

export const types = { INTERNSHIP: '实习', FULL_TIME: '全职' }
export const salary = (min, max) => {
  if (!min && !max) return '薪资面议'
  const amount = n => Number((n / 1000).toFixed(2)) + 'k'
  return min === max ? amount(min) + '/月' : amount(min) + '–' + amount(max) + '/月'
}
export const date = value => value?.slice(0, 10).replaceAll('-', '.') || ''
