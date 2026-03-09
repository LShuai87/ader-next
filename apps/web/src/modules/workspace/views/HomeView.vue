<template>
  <section class="workspace-home">
    <header class="workspace-home__hero">
      <div class="workspace-home__hero-copy">
        <p class="workspace-home__eyebrow">Workspace Home</p>
        <h1>欢迎回来，{{ authStore.currentUser?.displayName ?? '同事' }}</h1>
        <p>
          当前会话已经装载组织、角色、菜单和权限快照。Week 1 验收可以从这里进入工作台、列表页和权限差异页面。
        </p>
      </div>

      <div class="workspace-home__hero-actions">
        <PButton label="进入默认页面" icon="pi pi-compass" @click="goToDefaultRoute" />
        <PButton
          v-if="primaryShortcut"
          label="打开首个业务入口"
          icon="pi pi-arrow-right"
          outlined
          @click="goToRoute(primaryShortcut.routeName)"
        />
      </div>
    </header>

    <section class="workspace-home__grid">
      <PCard>
        <template #title>当前上下文</template>
        <template #content>
          <div class="workspace-home__metrics">
            <article class="workspace-home__metric">
              <span>当前组织</span>
              <strong>{{ authStore.currentOrg?.name ?? '--' }}</strong>
            </article>
            <article class="workspace-home__metric">
              <span>角色数量</span>
              <strong>{{ authStore.roleCodes.length }}</strong>
            </article>
            <article class="workspace-home__metric">
              <span>页面权限</span>
              <strong>{{ authStore.grants.pagePermCodes.length }}</strong>
            </article>
            <article class="workspace-home__metric">
              <span>动作权限</span>
              <strong>{{ authStore.grants.actionPermCodes.length }}</strong>
            </article>
          </div>
          <div class="workspace-home__tag-list">
            <PTag v-for="roleCode in authStore.roleCodes" :key="roleCode" :value="roleCode" />
          </div>
        </template>
      </PCard>

      <PCard>
        <template #title>快捷入口</template>
        <template #content>
          <div class="workspace-home__action-list">
            <button
              v-for="shortcut in shortcutLinks"
              :key="shortcut.menuKey"
              class="workspace-home__action-card"
              type="button"
              @click="goToRoute(shortcut.routeName)"
            >
              <span class="workspace-home__action-icon" aria-hidden="true">
                <i :class="shortcut.icon"></i>
              </span>
              <span class="workspace-home__action-copy">
                <strong>{{ shortcut.title }}</strong>
                <span>{{ shortcut.domainTitle }}</span>
              </span>
              <i class="pi pi-angle-right" aria-hidden="true"></i>
            </button>
          </div>
        </template>
      </PCard>

      <PCard>
        <template #title>业务域覆盖</template>
        <template #content>
          <div class="workspace-home__domain-list">
            <article v-for="domain in domainCards" :key="domain.menuKey" class="workspace-home__domain-card">
              <div class="workspace-home__domain-header">
                <span class="workspace-home__domain-icon" aria-hidden="true">
                  <i :class="domain.icon"></i>
                </span>
                <div>
                  <strong>{{ domain.title }}</strong>
                  <p>{{ domain.summary }}</p>
                </div>
              </div>
              <button class="workspace-home__domain-link" type="button" @click="goToRoute(domain.routeName)">
                {{ domain.itemCount }} 个入口已开放
              </button>
            </article>
          </div>
        </template>
      </PCard>

      <PCard>
        <template #title>Week 1 验收提示</template>
        <template #content>
          <ol class="workspace-home__checklist">
            <li>确认登录后进入统一壳层，而不是裸页面。</li>
            <li>通过顶部业务域导航和左侧域内导航切换不同入口。</li>
            <li>验证页签容器会随访问页面累积并支持关闭。</li>
            <li>对比不同角色的菜单显隐和按钮显隐差异。</li>
          </ol>
          <div class="workspace-home__meta">
            <span>默认路由：{{ authStore.defaultRoute }}</span>
            <span>已打开页签：{{ appShellStore.tabs.length }}</span>
            <span>权限版本：{{ authStore.permissionVersion ?? '--' }}</span>
          </div>
        </template>
      </PCard>
    </section>
  </section>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'

import { useAppShellStore } from '@/stores/app-shell.store'
import { useAuthStore } from '@/stores/auth.store'
import type { MenuNode } from '@/types/auth'

const authStore = useAuthStore()
const appShellStore = useAppShellStore()
const router = useRouter()

type ShortcutLink = {
  menuKey: string
  title: string
  routeName: string
  icon: string
  domainTitle: string
}

const domainSummaries: Record<string, string> = {
  dashboard: '角色工作台与 Week 1 首页入口。',
  system: '承载系统管理与权限配置基线。',
  sales: '承载销售订单与导出动作验证。',
  inventory: '承载库存事务和库存余额入口。',
}

const getDomainKey = (menu: MenuNode) => {
  return menu.menuKey.replace(/^menu\./, '').split('.')[0] || 'dashboard'
}

const pruneNodes = (nodes: MenuNode[] = []): MenuNode[] => {
  return nodes.map((node) => ({
    ...node,
    children: pruneNodes(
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
    const routeName = resolveFirstRoute(child)
    if (routeName) {
      return routeName
    }
  }

  return undefined
}

const collectShortcutLinks = (menus: MenuNode[]) => {
  return menus.flatMap((menu) => {
    const domainTitle = menu.title
    const candidates = pruneNodes(menu.children ?? [])
      .map((child) => ({
        menuKey: child.menuKey,
        title: child.title,
        routeName: resolveFirstRoute(child),
        icon: child.icon ?? menu.icon ?? 'pi pi-circle',
        domainTitle,
      }))
      .filter((item): item is ShortcutLink => Boolean(item.routeName))

    return candidates
  })
}

const shortcutLinks = computed(() => collectShortcutLinks(authStore.menus).slice(0, 4))
const primaryShortcut = computed(() => shortcutLinks.value[0] ?? null)

const domainCards = computed(() =>
  authStore.menus.map((menu) => {
    const domainKey = getDomainKey(menu)
    const itemCount = collectShortcutLinks([menu]).length

    return {
      menuKey: menu.menuKey,
      title: menu.title,
      icon: menu.icon ?? 'pi pi-compass',
      routeName: resolveFirstRoute(menu) ?? authStore.defaultRoute,
      itemCount,
      summary: domainSummaries[domainKey] ?? '当前业务域的菜单和页面将基于权限快照装载。',
    }
  }),
)

const goToRoute = async (routeName?: string) => {
  if (!routeName) {
    return
  }

  await router.push({ name: routeName })
}

const goToDefaultRoute = async () => {
  await goToRoute(authStore.defaultRoute)
}
</script>

<style scoped>
.workspace-home {
  display: grid;
  gap: 1.25rem;
}

.workspace-home__hero {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 1rem;
  padding: 1.35rem 1.5rem;
  border: 1px solid rgba(99, 102, 241, 0.14);
  border-radius: 1.6rem;
  background:
    radial-gradient(circle at top right, rgba(129, 140, 248, 0.18), transparent 28%),
    linear-gradient(135deg, #1e1b4b 0%, #312e81 52%, #4338ca 100%);
  color: #ffffff;
  box-shadow: 0 30px 60px -42px rgba(30, 27, 75, 0.7);
}

.workspace-home__hero-copy {
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
  max-width: 40rem;
}

.workspace-home__hero-copy h1,
.workspace-home__hero-copy p {
  margin: 0;
}

.workspace-home__eyebrow {
  display: inline-flex;
  align-items: center;
  width: fit-content;
  padding: 0.42rem 0.78rem;
  border: 1px solid rgba(255, 255, 255, 0.16);
  border-radius: 999px;
  background: rgba(15, 23, 42, 0.18);
  font-size: 0.75rem;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.workspace-home__hero-copy h1 {
  font-size: clamp(1.8rem, 3.2vw, 2.5rem);
  line-height: 1;
}

.workspace-home__hero-copy p:last-child {
  color: rgba(224, 231, 255, 0.86);
  line-height: 1.6;
}

.workspace-home__hero-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 0.75rem;
}

.workspace-home__grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 1rem;
}

.workspace-home__metrics {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0.75rem;
}

.workspace-home__metric {
  display: flex;
  flex-direction: column;
  gap: 0.3rem;
  padding: 0.95rem;
  border-radius: 1rem;
  background: linear-gradient(180deg, rgba(224, 231, 255, 0.72), rgba(238, 242, 255, 0.44));
}

.workspace-home__metric span {
  color: #475569;
  font-size: 0.78rem;
}

.workspace-home__metric strong {
  color: #1e1b4b;
  font-size: 1.12rem;
}

.workspace-home__tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  margin-top: 1rem;
}

.workspace-home__action-list,
.workspace-home__domain-list,
.workspace-home__checklist {
  display: grid;
  gap: 0.75rem;
}

.workspace-home__action-card,
.workspace-home__domain-link {
  cursor: pointer;
}

.workspace-home__action-card {
  display: grid;
  grid-template-columns: auto 1fr auto;
  align-items: center;
  gap: 0.7rem;
  padding: 0.9rem 1rem;
  border: 1px solid rgba(99, 102, 241, 0.12);
  border-radius: 1rem;
  background: #ffffff;
  color: inherit;
  font: inherit;
  text-align: left;
  transition:
    border-color 160ms ease,
    box-shadow 160ms ease,
    transform 160ms ease;
}

.workspace-home__action-card:hover {
  border-color: rgba(99, 102, 241, 0.28);
  box-shadow: 0 24px 38px -30px rgba(99, 102, 241, 0.48);
  transform: translateY(-1px);
}

.workspace-home__action-icon,
.workspace-home__domain-icon {
  display: grid;
  place-items: center;
  width: 2.5rem;
  height: 2.5rem;
  border-radius: 1rem;
  background: rgba(224, 231, 255, 0.8);
  color: #3730a3;
}

.workspace-home__action-copy,
.workspace-home__domain-header {
  display: flex;
  gap: 0.75rem;
}

.workspace-home__action-copy {
  flex-direction: column;
  gap: 0.18rem;
}

.workspace-home__action-copy strong,
.workspace-home__domain-header strong {
  color: #0f172a;
}

.workspace-home__action-copy span,
.workspace-home__domain-header p {
  color: #64748b;
  font-size: 0.8rem;
}

.workspace-home__domain-header p {
  margin: 0.18rem 0 0;
  line-height: 1.5;
}

.workspace-home__domain-card {
  display: flex;
  flex-direction: column;
  gap: 0.85rem;
  padding: 1rem;
  border: 1px solid rgba(148, 163, 184, 0.16);
  border-radius: 1rem;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.94), rgba(248, 250, 252, 0.88));
}

.workspace-home__domain-link {
  align-self: flex-start;
  padding: 0.58rem 0.82rem;
  border: 1px solid rgba(99, 102, 241, 0.12);
  border-radius: 999px;
  background: rgba(224, 231, 255, 0.56);
  color: #312e81;
  font: inherit;
  font-size: 0.82rem;
  font-weight: 600;
}

.workspace-home__checklist {
  margin: 0;
  padding-left: 1.1rem;
  color: #334155;
  line-height: 1.7;
}

.workspace-home__meta {
  display: flex;
  flex-wrap: wrap;
  gap: 0.6rem;
  margin-top: 1rem;
}

.workspace-home__meta span {
  display: inline-flex;
  align-items: center;
  padding: 0.46rem 0.7rem;
  border: 1px solid rgba(148, 163, 184, 0.16);
  border-radius: 999px;
  background: rgba(248, 250, 252, 0.92);
  color: #475569;
  font-size: 0.76rem;
}

@media (max-width: 960px) {
  .workspace-home__hero {
    flex-direction: column;
    align-items: flex-start;
  }

  .workspace-home__grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .workspace-home__metrics {
    grid-template-columns: 1fr;
  }
}
</style>
