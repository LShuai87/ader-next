import axios from 'axios'

const apiBaseUrl = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080'

export const httpClient = axios.create({
  baseURL: apiBaseUrl,
  timeout: 10000,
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
