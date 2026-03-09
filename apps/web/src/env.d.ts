/// <reference types="vite/client" />

interface ImportMetaEnv {
  readonly VITE_APP_ENV?: 'dev' | 'test' | 'pre'
  readonly VITE_APP_TITLE?: string
  readonly VITE_API_BASE_URL?: string
  readonly VITE_API_TIMEOUT?: string
  readonly VITE_ENABLE_TELEMETRY?: string
  readonly VITE_FILE_BASE_URL?: string
}

interface ImportMeta {
  readonly env: ImportMetaEnv
}

declare module '*.vue' {
  import type { DefineComponent } from 'vue'
  const component: DefineComponent<Record<string, never>, Record<string, never>, unknown>
  export default component
}

type AppPageType = 'workspace' | 'list' | 'detail' | 'form' | 'report' | 'flow'

declare module 'vue-router' {
  interface RouteMeta {
    title?: string
    description?: string
    requiresAuth?: boolean
    pageType?: AppPageType
    domainKey?: string
    navKey?: string
    breadcrumb?: string[]
    pagePermCode?: string
    hiddenInTabs?: boolean
  }
}
