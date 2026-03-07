import { httpClient } from '@/services/http/client'
import type { ApiResponse, AuthMeData, LoginRequest, LoginResponseData, MenuSnapshotData } from '@/types/auth'

export const authService = {
  login(payload: LoginRequest) {
    return httpClient.post<ApiResponse<LoginResponseData>>('/api/v1/auth/login', payload)
  },
  logout() {
    return httpClient.post<ApiResponse<null>>('/api/v1/auth/logout')
  },
  getCurrentUser() {
    return httpClient.get<ApiResponse<AuthMeData>>('/api/v1/auth/me')
  },
  getMenus() {
    return httpClient.get<ApiResponse<MenuSnapshotData>>('/api/v1/auth/menus')
  },
}
