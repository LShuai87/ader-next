import axios from 'axios'

import { appRuntimeEnv } from '@/config/env'

export const httpClient = axios.create({
  baseURL: appRuntimeEnv.apiBaseUrl,
  timeout: appRuntimeEnv.apiTimeout,
})

function createTraceId() {
  if (typeof crypto !== 'undefined' && typeof crypto.randomUUID === 'function') {
    return crypto.randomUUID().replaceAll('-', '').slice(0, 16)
  }

  return `${Date.now().toString(16)}${Math.random().toString(16).slice(2, 10)}`.slice(0, 16)
}

function isAuthEntrypoint(url?: string) {
  return url?.includes('/api/v1/auth/login') ?? false
}

httpClient.interceptors.request.use((config) => {
  const accessToken = sessionStorage.getItem('accessToken')
  const orgId = sessionStorage.getItem('orgId')
  const traceId = createTraceId()

  config.headers ??= {}

  if (accessToken) {
    config.headers.Authorization = `Bearer ${accessToken}`
  }

  if (orgId) {
    config.headers['X-Org-Id'] = orgId
  }

  config.headers['X-Trace-Id'] = traceId

  return config
})

httpClient.interceptors.response.use(
  (response) => response,
  async (error) => {
    const status = error.response?.status as number | undefined
    const requestUrl = error.config?.url as string | undefined
    const isLoginPage = window.location.pathname === '/login'

    if (status === 401 && !isAuthEntrypoint(requestUrl) && !isLoginPage) {
      const redirect = `${window.location.pathname}${window.location.search}${window.location.hash}`
      sessionStorage.removeItem('accessToken')
      sessionStorage.removeItem('sessionId')
      sessionStorage.removeItem('orgId')
      window.location.replace(`/login?redirect=${encodeURIComponent(redirect)}`)
    }

    return Promise.reject(error)
  },
)
