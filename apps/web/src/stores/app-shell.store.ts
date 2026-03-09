import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { RouteLocationNormalizedLoaded } from 'vue-router'

export const useAppShellStore = defineStore('app-shell', () => {
  type ShellTab = {
    routeName: string
    title: string
    fullPath: string
    domainKey: string
    closable: boolean
  }

  const HOME_ROUTE_NAME = 'dashboard.home'
  const sidebarCollapsed = ref(false)
  const mobileSidebarOpen = ref(false)
  const activeDomainKey = ref('dashboard')
  const tabs = ref<ShellTab[]>([])

  const resolveRouteName = (route: RouteLocationNormalizedLoaded) => {
    return typeof route.name === 'string' ? route.name : null
  }

  const resolveTabTitle = (route: RouteLocationNormalizedLoaded) => {
    if (typeof route.meta.title === 'string' && route.meta.title.trim()) {
      return route.meta.title
    }

    return '未命名页面'
  }

  const resolveDomainKey = (route: RouteLocationNormalizedLoaded) => {
    if (typeof route.meta.domainKey === 'string' && route.meta.domainKey.trim()) {
      return route.meta.domainKey
    }

    return activeDomainKey.value || 'dashboard'
  }

  const toggleSidebar = () => {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  const toggleMobileSidebar = () => {
    mobileSidebarOpen.value = !mobileSidebarOpen.value
  }

  const closeMobileSidebar = () => {
    mobileSidebarOpen.value = false
  }

  const setActiveDomain = (domainKey: string) => {
    activeDomainKey.value = domainKey || 'dashboard'
  }

  const syncRoute = (route: RouteLocationNormalizedLoaded) => {
    const routeName = resolveRouteName(route)
    const domainKey = resolveDomainKey(route)

    activeDomainKey.value = domainKey

    if (!routeName || route.meta.hiddenInTabs) {
      return
    }

    const nextTab: ShellTab = {
      routeName,
      title: resolveTabTitle(route),
      fullPath: route.fullPath,
      domainKey,
      closable: routeName !== HOME_ROUTE_NAME,
    }

    const existingTab = tabs.value.find((tab) => tab.routeName === routeName)
    if (existingTab) {
      existingTab.title = nextTab.title
      existingTab.fullPath = nextTab.fullPath
      existingTab.domainKey = nextTab.domainKey
      existingTab.closable = nextTab.closable
      return
    }

    tabs.value.push(nextTab)
  }

  const closeTab = (routeName: string) => {
    const tabIndex = tabs.value.findIndex((tab) => tab.routeName === routeName)
    if (tabIndex === -1) {
      return undefined
    }

    const targetTab = tabs.value[tabIndex]
    if (!targetTab.closable) {
      return targetTab
    }

    tabs.value.splice(tabIndex, 1)

    if (!tabs.value.length) {
      return undefined
    }

    return tabs.value[Math.max(0, tabIndex - 1)] ?? tabs.value[0]
  }

  const reset = () => {
    sidebarCollapsed.value = false
    mobileSidebarOpen.value = false
    activeDomainKey.value = 'dashboard'
    tabs.value = []
  }

  return {
    sidebarCollapsed,
    mobileSidebarOpen,
    activeDomainKey,
    tabs,
    toggleSidebar,
    toggleMobileSidebar,
    closeMobileSidebar,
    setActiveDomain,
    syncRoute,
    closeTab,
    reset,
  }
})
