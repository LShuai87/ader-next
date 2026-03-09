<template>
  <ListPageContainer
    eyebrow="Inventory / List Template"
    title="库存余额"
    description="占位页用于验证库存余额页面权限锚点。"
    footer-hint="当前为 Week 1 占位容器，后续将接入真实库存余额查询、导出和分页能力。"
    :summary-items="summaryItems"
  >
    <template #actions>
      <PButton
        v-if="authStore.hasActionPermission('inventory.balance.export')"
        label="导出余额"
        icon="pi pi-download"
      />
    </template>

    <template #filters>
      <span class="list-page-chip">当前组织：{{ authStore.currentOrg?.code ?? '--' }}</span>
      <span class="list-page-chip">权限版本：{{ authStore.permissionVersion ?? '--' }}</span>
      <span class="list-page-chip">动作能力：{{ actionSummary }}</span>
    </template>

    <template #toolbar>
      <span class="list-page-toolbar-note">页面锚点：inventory.balance.page</span>
      <span class="list-page-toolbar-note">用于验证库存余额入口与导出按钮的可见性差异。</span>
    </template>

    <div class="placeholder-list">
      <div class="placeholder-row">
        <span>SKU-001 / 华东总仓</span>
        <PTag severity="success" value="可用 128" />
      </div>
      <div class="placeholder-row">
        <span>SKU-002 / 华南分仓</span>
        <PTag severity="warning" value="可用 12" />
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
  return authStore.hasActionPermission('inventory.balance.export') ? '导出' : '只读'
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
