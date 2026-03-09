<template>
  <ListPageContainer
    eyebrow="Inventory / List Template"
    title="库存事务"
    description="占位页用于验证库存事务页面权限锚点。"
    footer-hint="当前为 Week 1 占位容器，后续将接入真实筛选、表格与出入库流程入口。"
    :summary-items="summaryItems"
  >
    <template #actions>
      <PButton
        v-if="authStore.hasActionPermission('inventory.txn.create')"
        label="新建事务"
        icon="pi pi-plus"
      />
      <PButton
        v-if="authStore.hasActionPermission('inventory.txn.export')"
        label="导出事务"
        icon="pi pi-download"
        outlined
      />
    </template>

    <template #filters>
      <span class="list-page-chip">当前组织：{{ authStore.currentOrg?.code ?? '--' }}</span>
      <span class="list-page-chip">权限版本：{{ authStore.permissionVersion ?? '--' }}</span>
      <span class="list-page-chip">动作能力：{{ actionSummary }}</span>
    </template>

    <template #toolbar>
      <span class="list-page-toolbar-note">页面锚点：inventory.txn.page</span>
      <span class="list-page-toolbar-note">用于验证库存事务页面准入和按钮显隐差异。</span>
    </template>

    <div class="placeholder-list">
      <div class="placeholder-row">
        <span>INV-TXN-001</span>
        <PTag severity="info" value="INBOUND" />
      </div>
      <div class="placeholder-row">
        <span>INV-TXN-002</span>
        <PTag severity="warning" value="OUTBOUND" />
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

  if (authStore.hasActionPermission('inventory.txn.create')) {
    actions.push('新建')
  }

  if (authStore.hasActionPermission('inventory.txn.export')) {
    actions.push('导出')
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
