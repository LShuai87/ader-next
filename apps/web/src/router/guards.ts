import type { Pinia } from 'pinia'
import type { Router } from 'vue-router'

import { useAuthStore } from '@/stores/auth.store'

export function registerAuthGuards(router: Router, pinia: Pinia) {
  router.beforeEach(async (to) => {
    const authStore = useAuthStore(pinia)
    const requiresAuth = to.matched.some((record) => record.meta.requiresAuth)
    const targetPagePermCode = to.meta.pagePermCode as string | undefined

    if (!authStore.initialized) {
      try {
        await authStore.initialize()
      } catch {
        return {
          name: 'auth.login',
          query: {
            redirect: to.fullPath,
          },
        }
      }
    }

    if (to.name === 'auth.login' && authStore.isAuthenticated) {
      return {
        name: authStore.defaultRoute,
      }
    }

    if (requiresAuth && !authStore.isAuthenticated) {
      return {
        name: 'auth.login',
        query: {
          redirect: to.fullPath,
        },
      }
    }

    if (requiresAuth && targetPagePermCode && !authStore.hasPagePermission(targetPagePermCode)) {
      return {
        name: 'dashboard.home',
      }
    }

    return true
  })
}
