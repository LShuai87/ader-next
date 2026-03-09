<template>
  <ListPageContainer
    eyebrow="Sales / List Template"
    title="销售订单"
    description="占位页用于验证销售菜单、页面与动作权限是否生效。"
    footer-hint="当前为 Week 1 占位容器，后续将接入真实检索、导出和分页能力。"
    :summary-items="summaryItems"
  >
    <template #actions>
      <PButton
        v-if="authStore.hasActionPermission('sales.order.create')"
        label="新建订单"
        icon="pi pi-plus"
      />
      <PButton
        v-if="authStore.hasActionPermission('sales.order.export')"
        label="导出列表"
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
      <span class="list-page-toolbar-note">页面锚点：sales.order.page</span>
      <span class="list-page-toolbar-note">列表容器用于验证销售域菜单、动作与占位数据承载能力。</span>
    </template>

    <div class="placeholder-list">
      <div class="placeholder-row">
        <span>SO-20260307-001</span>
        <PTag value="DRAFT" />
      </div>
      <div class="placeholder-row">
        <span>SO-20260307-002</span>
        <PTag severity="success" value="APPROVED" />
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

  if (authStore.hasActionPermission('sales.order.create')) {
    actions.push('新建')
  }

  if (authStore.hasActionPermission('sales.order.export')) {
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
