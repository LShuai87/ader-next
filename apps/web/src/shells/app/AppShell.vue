<template>
  <div class="erp-shell">
    <header class="erp-shell__topbar">
      <div class="erp-shell__topbar-start">
        <button class="erp-shell__mobile-toggle" type="button" @click="appShellStore.toggleMobileSidebar">
          <i class="pi pi-bars" aria-hidden="true"></i>
        </button>

        <button class="erp-shell__brand" type="button" @click="navigateToDomain(currentDomainMenu ?? rootMenus[0])">
          <span class="erp-shell__brand-mark" aria-hidden="true">AN</span>
          <span class="erp-shell__brand-copy">
            <strong>Ader Next</strong>
            <span>Week 1 Shell Foundation</span>
          </span>
        </button>

        <nav class="erp-shell__domain-nav" aria-label="业务域导航">
          <button
            v-for="menu in rootMenus"
            :key="menu.menuKey"
            :class="['erp-shell__domain-tab', { 'erp-shell__domain-tab--active': isDomainActive(menu) }]"
            type="button"
            @click="navigateToDomain(menu)"
          >
            <i v-if="menu.icon" :class="menu.icon" aria-hidden="true"></i>
            <span>{{ menu.title }}</span>
          </button>
        </nav>
      </div>

      <div class="erp-shell__topbar-end">
        <div class="erp-shell__utility-group" aria-label="效率工具区">
          <button class="erp-shell__utility-button" type="button">
            <i class="pi pi-search" aria-hidden="true"></i>
            <span>搜索</span>
          </button>
          <button class="erp-shell__utility-button" type="button">
            <i class="pi pi-bell" aria-hidden="true"></i>
            <span>通知</span>
          </button>
          <button class="erp-shell__utility-button" type="button">
            <i class="pi pi-history" aria-hidden="true"></i>
            <span>最近访问</span>
          </button>
        </div>

        <div class="erp-shell__identity">
          <div class="erp-shell__identity-copy">
            <strong>{{ authStore.currentUser?.displayName ?? '未登录用户' }}</strong>
            <span>{{ authStore.currentOrg?.name ?? '未选择组织' }}</span>
          </div>
          <PTag severity="info" :value="roleLabel" />
          <PButton label="退出" icon="pi pi-sign-out" text @click="handleLogout" />
        </div>
      </div>
    </header>

    <div class="erp-shell__body">
      <button
        v-if="appShellStore.mobileSidebarOpen"
        class="erp-shell__backdrop"
        type="button"
        aria-label="关闭侧边导航"
        @click="appShellStore.closeMobileSidebar"
      ></button>

      <aside
        :class="[
          'erp-shell__sidebar',
          {
            'erp-shell__sidebar--collapsed': appShellStore.sidebarCollapsed,
            'erp-shell__sidebar--mobile-open': appShellStore.mobileSidebarOpen,
          },
        ]"
      >
        <div class="erp-shell__sidebar-header">
          <div class="erp-shell__sidebar-copy">
            <p class="erp-shell__sidebar-eyebrow">Current Domain</p>
            <h2>{{ currentDomainMenu?.title ?? '工作台' }}</h2>
            <p>{{ currentDomainSummary }}</p>
          </div>
          <PButton
            class="erp-shell__sidebar-collapse"
            text
            rounded
            :icon="appShellStore.sidebarCollapsed ? 'pi pi-angle-right' : 'pi pi-angle-left'"
            @click="appShellStore.toggleSidebar"
          />
        </div>

        <nav class="erp-shell__side-nav" aria-label="当前业务域导航">
          <div v-for="item in currentDomainItems" :key="item.menuKey" class="erp-shell__nav-block">
            <button
              v-if="item.routeName"
              :class="['erp-shell__nav-link', { 'erp-shell__nav-link--active': isNavItemActive(item) }]"
              type="button"
              @click="navigateToRoute(item.routeName)"
            >
              <span class="erp-shell__nav-link-copy">
                <i v-if="item.icon" :class="item.icon" aria-hidden="true"></i>
                <span>{{ item.title }}</span>
              </span>
              <i class="pi pi-angle-right" aria-hidden="true"></i>
            </button>

            <div v-else class="erp-shell__nav-section">
              <p class="erp-shell__nav-section-title">{{ item.title }}</p>
              <button
                v-for="child in item.children ?? []"
                :key="child.menuKey"
                :class="['erp-shell__nav-link', { 'erp-shell__nav-link--active': isNavItemActive(child) }]"
                type="button"
                @click="navigateToRoute(child.routeName)"
              >
                <span class="erp-shell__nav-link-copy">
                  <i v-if="child.icon" :class="child.icon" aria-hidden="true"></i>
                  <span>{{ child.title }}</span>
                </span>
                <i class="pi pi-angle-right" aria-hidden="true"></i>
              </button>
            </div>
          </div>
        </nav>
      </aside>

      <main class="erp-shell__workspace">
        <section class="erp-shell__workspace-bar">
          <div class="erp-shell__tabs" role="tablist" aria-label="已打开页面">
            <div
              v-for="tab in appShellStore.tabs"
              :key="tab.routeName"
              :class="['erp-shell__tab', { 'erp-shell__tab--active': tab.routeName === currentRouteName }]"
              role="tab"
              :aria-selected="tab.routeName === currentRouteName"
            >
              <button class="erp-shell__tab-trigger" type="button" @click="navigateToTab(tab.fullPath)">
                <span>{{ tab.title }}</span>
              </button>
              <button
                v-if="tab.closable"
                class="erp-shell__tab-close"
                type="button"
                :aria-label="`关闭 ${tab.title}`"
                @click.stop="handleCloseTab(tab.routeName)"
              >
                <i class="pi pi-times" aria-hidden="true"></i>
              </button>
            </div>
          </div>

          <div class="erp-shell__workspace-meta">
            <span class="erp-shell__meta-chip">权限版本 {{ authStore.permissionVersion ?? '--' }}</span>
            <span class="erp-shell__meta-chip">Session {{ authStore.sessionId ?? '--' }}</span>
          </div>
        </section>

        <section class="erp-shell__content">
          <RouterView />
        </section>
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import { useAppShellStore } from '@/stores/app-shell.store'
import { useAuthStore } from '@/stores/auth.store'
import type { MenuNode } from '@/types/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const appShellStore = useAppShellStore()

const domainDescriptions: Record<string, string> = {
  dashboard: '进入个人工作台与 Week 1 验收入口。',
  system: '承载系统配置类页面与权限验证页面。',
  sales: '承载销售域入口、订单列表与动作权限校验。',
  inventory: '承载库存事务、库存余额与导出权限验证。',
}

const rootMenus = computed(() => authStore.menus)
const currentRouteName = computed(() => (typeof route.name === 'string' ? route.name : ''))
const roleLabel = computed(() => authStore.roleCodes.join(' / ') || 'NO_ROLE')

const getDomainKey = (menu: MenuNode) => {
  return menu.menuKey.replace(/^menu\./, '').split('.')[0] || 'dashboard'
}

const pruneNavNodes = (nodes: MenuNode[] = []): MenuNode[] => {
  return nodes.map((node) => ({
    ...node,
    children: pruneNavNodes(
      (node.children ?? []).filter(
        (child) => child.routeName !== node.routeName || child.pagePermCode !== node.pagePermCode,
      ),
    ),
  }))
}

const resolveFirstRoute = (node?: MenuNode): string | undefined => {
  if (!node) {
    return undefined
  }

  if (node.routeName) {
    return node.routeName
  }

  for (const child of node.children ?? []) {
    const matchedRoute = resolveFirstRoute(child)
    if (matchedRoute) {
      return matchedRoute
    }
  }

  return undefined
}

const currentDomainMenu = computed(() => {
  return (
    rootMenus.value.find((menu) => getDomainKey(menu) === appShellStore.activeDomainKey) ?? rootMenus.value[0] ?? null
  )
})

const currentDomainItems = computed(() => {
  const domainMenu = currentDomainMenu.value
  if (!domainMenu) {
    return []
  }

  const domainChildren = pruneNavNodes(domainMenu.children ?? [])
  if (domainChildren.length) {
    return domainChildren
  }

  return domainMenu.routeName ? [domainMenu] : []
})

const currentDomainSummary = computed(() => {
  const domainKey = currentDomainMenu.value ? getDomainKey(currentDomainMenu.value) : 'dashboard'
  return domainDescriptions[domainKey] ?? '当前域菜单和页面将以登录后权限快照为准。'
})

const isDomainActive = (menu: MenuNode) => {
  return getDomainKey(menu) === appShellStore.activeDomainKey
}

const isNavItemActive = (menu: MenuNode): boolean => {
  const currentNavKey = typeof route.meta.navKey === 'string' ? route.meta.navKey : ''
  if (currentNavKey && menu.menuKey === currentNavKey) {
    return true
  }

  if (menu.routeName && menu.routeName === currentRouteName.value) {
    return true
  }

  return (menu.children ?? []).some((child) => isNavItemActive(child))
}

const navigateToRoute = async (routeName?: string) => {
  if (!routeName) {
    return
  }

  appShellStore.closeMobileSidebar()
  await router.push({ name: routeName })
}

const navigateToDomain = async (menu?: MenuNode) => {
  if (!menu) {
    return
  }

  appShellStore.setActiveDomain(getDomainKey(menu))
  await navigateToRoute(resolveFirstRoute(menu) ?? authStore.defaultRoute)
}

const navigateToTab = async (fullPath: string) => {
  await router.push(fullPath)
}

const handleCloseTab = async (routeName: string) => {
  const nextTab = appShellStore.closeTab(routeName)

  if (currentRouteName.value !== routeName) {
    return
  }

  if (nextTab) {
    await router.push(nextTab.fullPath)
    return
  }

  await router.push({ name: authStore.defaultRoute })
}

const handleLogout = async () => {
  appShellStore.reset()
  await authStore.logout()
  await router.replace({ name: 'auth.login' })
}

watch(
  () => route.fullPath,
  () => {
    appShellStore.syncRoute(route)
    appShellStore.closeMobileSidebar()
  },
  { immediate: true },
)
</script>

<style scoped>
.erp-shell {
  min-height: 100vh;
  background:
    linear-gradient(180deg, rgba(15, 23, 42, 0.03), transparent 18%),
    linear-gradient(180deg, #eef2ff 0%, #f7f9fc 26%, #f3f5f9 100%);
}

.erp-shell__topbar {
  position: sticky;
  top: 0;
  z-index: 30;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1.5rem;
  min-height: 4.5rem;
  padding: 0.875rem 1.5rem;
  border-bottom: 1px solid rgba(148, 163, 184, 0.18);
  background: rgba(255, 255, 255, 0.88);
  backdrop-filter: blur(18px);
}

.erp-shell__topbar-start,
.erp-shell__topbar-end {
  display: flex;
  align-items: center;
  gap: 1rem;
  min-width: 0;
}

.erp-shell__mobile-toggle {
  display: none;
  align-items: center;
  justify-content: center;
  width: 2.75rem;
  height: 2.75rem;
  border: 1px solid rgba(99, 102, 241, 0.16);
  border-radius: 0.95rem;
  background: #ffffff;
  color: #312e81;
  cursor: pointer;
}

.erp-shell__brand {
  display: inline-flex;
  align-items: center;
  gap: 0.75rem;
  min-width: 0;
  padding: 0;
  border: 0;
  background: transparent;
  color: inherit;
  cursor: pointer;
}

.erp-shell__brand-mark {
  display: grid;
  place-items: center;
  width: 2.75rem;
  height: 2.75rem;
  border-radius: 1rem;
  background: linear-gradient(145deg, #312e81 0%, #4338ca 45%, #6366f1 100%);
  color: #ffffff;
  font-size: 0.9rem;
  font-weight: 700;
  letter-spacing: 0.08em;
  box-shadow: 0 18px 40px -28px rgba(67, 56, 202, 0.65);
}

.erp-shell__brand-copy {
  display: flex;
  flex-direction: column;
  gap: 0.12rem;
  min-width: 0;
  text-align: left;
}

.erp-shell__brand-copy strong {
  font-size: 0.95rem;
  color: #0f172a;
}

.erp-shell__brand-copy span {
  color: #64748b;
  font-size: 0.78rem;
}

.erp-shell__domain-nav {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  min-width: 0;
  overflow-x: auto;
}

.erp-shell__domain-tab {
  display: inline-flex;
  align-items: center;
  gap: 0.45rem;
  padding: 0.72rem 0.95rem;
  border: 1px solid transparent;
  border-radius: 999px;
  background: transparent;
  color: #475569;
  font: inherit;
  font-size: 0.875rem;
  font-weight: 600;
  cursor: pointer;
  transition:
    border-color 160ms ease,
    color 160ms ease,
    background-color 160ms ease,
    box-shadow 160ms ease;
}

.erp-shell__domain-tab:hover {
  border-color: rgba(99, 102, 241, 0.2);
  background: rgba(224, 231, 255, 0.48);
  color: #312e81;
}

.erp-shell__domain-tab--active {
  border-color: rgba(79, 70, 229, 0.18);
  background: linear-gradient(180deg, rgba(224, 231, 255, 0.8), rgba(238, 242, 255, 0.6));
  color: #312e81;
  box-shadow: inset 0 0 0 1px rgba(129, 140, 248, 0.16);
}

.erp-shell__utility-group {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.erp-shell__utility-button {
  display: inline-flex;
  align-items: center;
  gap: 0.4rem;
  padding: 0.66rem 0.82rem;
  border: 1px solid rgba(148, 163, 184, 0.18);
  border-radius: 0.95rem;
  background: #ffffff;
  color: #475569;
  font: inherit;
  font-size: 0.82rem;
  cursor: pointer;
}

.erp-shell__identity {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.erp-shell__identity-copy {
  display: flex;
  flex-direction: column;
  min-width: 0;
  text-align: right;
}

.erp-shell__identity-copy strong {
  color: #0f172a;
  font-size: 0.88rem;
}

.erp-shell__identity-copy span {
  color: #64748b;
  font-size: 0.76rem;
}

.erp-shell__body {
  display: grid;
  grid-template-columns: minmax(256px, 292px) minmax(0, 1fr);
  min-height: calc(100vh - 4.5rem);
}

.erp-shell__backdrop {
  display: none;
}

.erp-shell__sidebar {
  position: relative;
  display: flex;
  flex-direction: column;
  gap: 1rem;
  min-height: calc(100vh - 4.5rem);
  padding: 1rem;
  border-right: 1px solid rgba(148, 163, 184, 0.16);
  background: linear-gradient(180deg, rgba(15, 23, 42, 0.96) 0%, rgba(30, 41, 59, 0.97) 100%);
  color: #e2e8f0;
}

.erp-shell__sidebar--collapsed {
  padding-inline: 0.75rem;
}

.erp-shell__sidebar-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 0.75rem;
  padding: 0.25rem;
}

.erp-shell__sidebar-copy {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
}

.erp-shell__sidebar-copy h2,
.erp-shell__sidebar-copy p {
  margin: 0;
}

.erp-shell__sidebar-eyebrow {
  color: rgba(191, 219, 254, 0.78);
  font-size: 0.72rem;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.erp-shell__sidebar-copy h2 {
  color: #f8fafc;
  font-size: 1.05rem;
}

.erp-shell__sidebar-copy p:last-child {
  color: rgba(191, 219, 254, 0.76);
  font-size: 0.8rem;
  line-height: 1.45;
}

.erp-shell__side-nav {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.erp-shell__nav-block,
.erp-shell__nav-section {
  display: flex;
  flex-direction: column;
  gap: 0.45rem;
}

.erp-shell__nav-section-title {
  margin: 0;
  padding: 0.1rem 0.25rem;
  color: rgba(191, 219, 254, 0.76);
  font-size: 0.75rem;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.erp-shell__nav-link {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.75rem;
  padding: 0.82rem 0.9rem;
  border: 1px solid transparent;
  border-radius: 1rem;
  background: rgba(148, 163, 184, 0.08);
  color: #e2e8f0;
  font: inherit;
  font-size: 0.88rem;
  cursor: pointer;
  transition:
    border-color 160ms ease,
    background-color 160ms ease,
    transform 160ms ease;
}

.erp-shell__nav-link:hover {
  border-color: rgba(129, 140, 248, 0.18);
  background: rgba(79, 70, 229, 0.18);
  transform: translateX(2px);
}

.erp-shell__nav-link--active {
  border-color: rgba(129, 140, 248, 0.36);
  background: linear-gradient(145deg, rgba(79, 70, 229, 0.28), rgba(99, 102, 241, 0.16));
}

.erp-shell__nav-link-copy {
  display: inline-flex;
  align-items: center;
  gap: 0.6rem;
}

.erp-shell__workspace {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.erp-shell__workspace-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
  padding: 1rem 1.5rem 0;
}

.erp-shell__tabs {
  display: flex;
  align-items: center;
  gap: 0.65rem;
  min-width: 0;
  overflow-x: auto;
}

.erp-shell__tab {
  display: inline-flex;
  align-items: center;
  gap: 0.12rem;
  border: 1px solid rgba(148, 163, 184, 0.2);
  border-radius: 1rem 1rem 0 0;
  background: rgba(255, 255, 255, 0.68);
  transition:
    border-color 160ms ease,
    background-color 160ms ease;
}

.erp-shell__tab--active {
  border-color: rgba(99, 102, 241, 0.24);
  background: #ffffff;
}

.erp-shell__tab-trigger,
.erp-shell__tab-close {
  border: 0;
  background: transparent;
  color: inherit;
  cursor: pointer;
}

.erp-shell__tab-trigger {
  padding: 0.78rem 0.95rem 0.72rem;
  color: #334155;
  font: inherit;
  font-size: 0.84rem;
  font-weight: 600;
}

.erp-shell__tab--active .erp-shell__tab-trigger {
  color: #1e1b4b;
}

.erp-shell__tab-close {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 1.8rem;
  height: 1.8rem;
  margin-right: 0.35rem;
  border-radius: 999px;
  color: #64748b;
}

.erp-shell__tab-close:hover {
  background: rgba(148, 163, 184, 0.16);
}

.erp-shell__workspace-meta {
  display: flex;
  align-items: center;
  gap: 0.55rem;
}

.erp-shell__meta-chip {
  display: inline-flex;
  align-items: center;
  padding: 0.48rem 0.72rem;
  border: 1px solid rgba(148, 163, 184, 0.18);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.75);
  color: #475569;
  font-size: 0.76rem;
}

.erp-shell__content {
  min-width: 0;
  padding: 1rem 1.5rem 1.5rem;
}

@media (max-width: 1100px) {
  .erp-shell__topbar {
    flex-direction: column;
    align-items: stretch;
  }

  .erp-shell__topbar-start,
  .erp-shell__topbar-end {
    justify-content: space-between;
  }

  .erp-shell__workspace-bar {
    flex-direction: column;
    align-items: stretch;
  }

  .erp-shell__workspace-meta {
    justify-content: flex-end;
  }
}

@media (max-width: 960px) {
  .erp-shell__mobile-toggle {
    display: inline-flex;
  }

  .erp-shell__utility-group {
    display: none;
  }

  .erp-shell__body {
    display: block;
  }

  .erp-shell__backdrop {
    position: fixed;
    inset: 4.5rem 0 0;
    z-index: 20;
    display: block;
    border: 0;
    background: rgba(15, 23, 42, 0.42);
  }

  .erp-shell__sidebar {
    position: fixed;
    inset: 4.5rem auto 0 0;
    z-index: 24;
    width: min(320px, 84vw);
    transform: translateX(-100%);
    transition: transform 180ms ease;
  }

  .erp-shell__sidebar--mobile-open {
    transform: translateX(0);
  }
}

@media (max-width: 720px) {
  .erp-shell__topbar {
    padding-inline: 1rem;
  }

  .erp-shell__domain-nav {
    width: 100%;
  }

  .erp-shell__identity-copy {
    display: none;
  }

  .erp-shell__content {
    padding-inline: 1rem;
  }

  .erp-shell__workspace-bar {
    padding-inline: 1rem;
  }
}
</style>
