import { computed, ref } from 'vue'
import { defineStore } from 'pinia'

import { authService } from '@/services/auth/auth.service'
import type {
  AuthMeData,
  CurrentUserSummary,
  LoginRequest,
  MenuNode,
  MenuSnapshotData,
  PermissionGrants,
} from '@/types/auth'

const EMPTY_GRANTS: PermissionGrants = {
  pagePermCodes: [],
  actionPermCodes: [],
  fieldRules: {},
  dataScopes: {},
}

export const useAuthStore = defineStore('auth', () => {
  const accessToken = ref<string | null>(sessionStorage.getItem('accessToken'))
  const sessionId = ref<string | null>(sessionStorage.getItem('sessionId'))
  const orgId = ref<string | null>(sessionStorage.getItem('orgId'))
  const currentUser = ref<CurrentUserSummary | null>(null)
  const roleCodes = ref<string[]>([])
  const currentOrg = ref<AuthMeData['currentOrg'] | null>(null)
  const permissionVersion = ref<string | null>(null)
  const defaultRoute = ref<string>('dashboard.home')
  const menus = ref<MenuNode[]>([])
  const grants = ref<PermissionGrants>(EMPTY_GRANTS)
  const initialized = ref(false)

  const isAuthenticated = computed(() => Boolean(accessToken.value))

  const persistSession = () => {
    if (accessToken.value) {
      sessionStorage.setItem('accessToken', accessToken.value)
    }

    if (sessionId.value) {
      sessionStorage.setItem('sessionId', sessionId.value)
    }

    if (orgId.value) {
      sessionStorage.setItem('orgId', orgId.value)
    }
  }

  const clearSession = () => {
    accessToken.value = null
    sessionId.value = null
    orgId.value = null
    currentUser.value = null
    roleCodes.value = []
    currentOrg.value = null
    permissionVersion.value = null
    defaultRoute.value = 'dashboard.home'
    menus.value = []
    grants.value = EMPTY_GRANTS
    initialized.value = true

    sessionStorage.removeItem('accessToken')
    sessionStorage.removeItem('sessionId')
    sessionStorage.removeItem('orgId')
  }

  const applyCurrentUser = (payload: AuthMeData) => {
    currentUser.value = payload.user
    roleCodes.value = payload.roleCodes
    currentOrg.value = payload.currentOrg
    permissionVersion.value = payload.permissionVersion
    orgId.value = String(payload.currentOrg.id)
    sessionId.value = payload.session.sessionId
    persistSession()
  }

  const applyMenus = (payload: MenuSnapshotData) => {
    permissionVersion.value = payload.permissionVersion
    defaultRoute.value = payload.defaultRoute
    menus.value = payload.menus
    grants.value = payload.grants
  }

  const initialize = async () => {
    if (!accessToken.value) {
      initialized.value = true
      return
    }

    try {
      const meResponse = await authService.getCurrentUser()
      applyCurrentUser(meResponse.data.data)

      const menuResponse = await authService.getMenus()
      applyMenus(menuResponse.data.data)
      initialized.value = true
    } catch (error) {
      clearSession()
      throw error
    }
  }

  const login = async (payload: LoginRequest) => {
    const loginResponse = await authService.login(payload)
    accessToken.value = loginResponse.data.data.accessToken
    sessionId.value = loginResponse.data.data.sessionId
    orgId.value = String(loginResponse.data.data.currentOrg.id)
    currentOrg.value = loginResponse.data.data.currentOrg
    persistSession()

    await initialize()
  }

  const logout = async () => {
    try {
      if (accessToken.value) {
        await authService.logout()
      }
    } finally {
      clearSession()
    }
  }

  const hasPagePermission = (permCode?: string) => {
    if (!permCode) {
      return true
    }

    return grants.value.pagePermCodes.includes(permCode)
  }

  const hasActionPermission = (permCode?: string) => {
    if (!permCode) {
      return true
    }

    return grants.value.actionPermCodes.includes(permCode)
  }

  return {
    accessToken,
    sessionId,
    orgId,
    currentUser,
    roleCodes,
    currentOrg,
    permissionVersion,
    defaultRoute,
    menus,
    grants,
    initialized,
    isAuthenticated,
    initialize,
    login,
    logout,
    clearSession,
    hasPagePermission,
    hasActionPermission,
  }
})
