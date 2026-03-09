import axios from 'axios'

import { appRuntimeEnv } from '@/config/env'

export const httpClient = axios.create({
  baseURL: appRuntimeEnv.apiBaseUrl,
  timeout: appRuntimeEnv.apiTimeout,
})

httpClient.interceptors.request.use((config) => {
  const accessToken = sessionStorage.getItem('accessToken')
  const orgId = sessionStorage.getItem('orgId')

  if (accessToken) {
    config.headers.Authorization = `Bearer ${accessToken}`
  }

  if (orgId) {
    config.headers['X-Org-Id'] = orgId
  }

  return config
})
