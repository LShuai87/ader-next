import type { Pinia } from 'pinia'
import { createRouter, createWebHistory } from 'vue-router'

import { registerAuthGuards } from '@/router/guards'
import { appRoutes } from '@/router/routes'

export function createAppRouter(pinia: Pinia) {
  const router = createRouter({
    history: createWebHistory(),
    routes: appRoutes,
  })

  registerAuthGuards(router, pinia)

  return router
}
