<template>
  <div class="app-shell">
    <aside :class="appShellStore.sidebarClassName">
      <div class="app-shell__brand">
        <div>
          <strong>Ader Next</strong>
          <span>Week 1 MVP Skeleton</span>
        </div>
        <PButton text rounded icon="pi pi-bars" @click="appShellStore.toggleSidebar" />
      </div>

      <nav class="app-shell__nav">
        <div v-for="menu in authStore.menus" :key="menu.menuKey" class="app-shell__menu-group">
          <p class="app-shell__menu-title">{{ menu.title }}</p>
          <RouterLink
            v-for="child in menu.children ?? []"
            :key="child.menuKey"
            class="app-shell__menu-link"
            :to="routeLocation(child.routeName)"
          >
            {{ child.title }}
          </RouterLink>
        </div>
      </nav>
    </aside>

    <main class="app-shell__main">
      <header class="app-shell__header">
        <div>
          <h1>{{ currentPageTitle }}</h1>
          <p>
            {{ authStore.currentOrg?.name }} · {{ authStore.currentUser?.displayName }}
          </p>
        </div>
        <div class="app-shell__header-actions">
          <PTag severity="info" :value="authStore.roleCodes.join(', ') || 'NO_ROLE'" />
          <PButton label="退出登录" icon="pi pi-sign-out" outlined @click="handleLogout" />
        </div>
      </header>

      <section class="app-shell__content">
        <RouterView />
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import { useAppShellStore } from '@/stores/app-shell.store'
import { useAuthStore } from '@/stores/auth.store'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const appShellStore = useAppShellStore()

const currentPageTitle = computed(() => String(route.meta.title ?? 'Ader Next'))

const routeLocation = (routeName?: string) => {
  if (!routeName) {
    return { name: 'dashboard.home' }
  }

  return { name: routeName }
}

const handleLogout = async () => {
  await authStore.logout()
  await router.replace({ name: 'auth.login' })
}
</script>
