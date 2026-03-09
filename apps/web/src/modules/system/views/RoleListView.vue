<template>
  <ListPageContainer
    eyebrow="System / List Template"
    title="角色管理"
    description="用于验证系统管理页面权限与按钮权限的最小闭环。"
    footer-hint="当前为 Week 1 占位容器，后续将接入真实检索、表格和分页能力。"
    :summary-items="summaryItems"
  >
    <template #actions>
      <PButton
        v-if="authStore.hasActionPermission('system.role.create')"
        label="新建角色"
        icon="pi pi-plus"
      />
      <PButton
        v-if="authStore.hasActionPermission('system.role.edit')"
        label="编辑角色"
        icon="pi pi-pencil"
        outlined
      />
    </template>

    <template #filters>
      <span class="list-page-chip">当前组织：{{ authStore.currentOrg?.code ?? '--' }}</span>
      <span class="list-page-chip">权限版本：{{ authStore.permissionVersion ?? '--' }}</span>
      <span class="list-page-chip">动作能力：{{ actionSummary }}</span>
    </template>

    <template #toolbar>
      <span class="list-page-toolbar-note">页面锚点：system.role.page</span>
      <span class="list-page-toolbar-note">用于验证角色差异下的按钮显隐与列表容器承载能力。</span>
    </template>

    <div class="placeholder-list">
      <div class="placeholder-row">
        <span>SYS_ADMIN</span>
        <PTag severity="danger" value="全量权限" />
      </div>
      <div class="placeholder-row">
        <span>SALES_CLERK</span>
        <PTag severity="success" value="销售域" />
      </div>
      <div class="placeholder-row">
        <span>WAREHOUSE_CLERK</span>
        <PTag severity="info" value="库存域" />
      </div>
    </div>
  </ListPageContainer>
</template>

<script setup lang="ts">
import { computed } from 'vue'

import ListPageContainer from '@/page-blocks/table/ListPageContainer.vue'
import { useAuthStore } from '@/stores/auth.store'

const authStore = useAuthStore()

const actionSummary = computed(() => {
  const actions = []

  if (authStore.hasActionPermission('system.role.create')) {
    actions.push('新建')
  }

  if (authStore.hasActionPermission('system.role.edit')) {
    actions.push('编辑')
  }

  return actions.length ? actions.join(' / ') : '只读'
})

const summaryItems = computed(() => [
  {
    label: '页面准入',
    value: '已开放',
    tone: 'success' as const,
  },
  {
    label: '动作能力',
    value: actionSummary.value,
    tone: 'info' as const,
  },
  {
    label: '模板类型',
    value: 'List',
    tone: 'neutral' as const,
  },
])
</script>
