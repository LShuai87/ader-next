import { computed, ref } from 'vue'
import { defineStore } from 'pinia'

export const useAppShellStore = defineStore('app-shell', () => {
  const sidebarCollapsed = ref(false)

  const toggleSidebar = () => {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  const sidebarClassName = computed(() =>
    sidebarCollapsed.value ? 'app-shell__sidebar app-shell__sidebar--collapsed' : 'app-shell__sidebar',
  )

  return {
    sidebarCollapsed,
    sidebarClassName,
    toggleSidebar,
  }
})
