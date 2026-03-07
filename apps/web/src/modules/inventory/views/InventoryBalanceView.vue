<template>
  <ListPageContainer title="库存余额" description="占位页用于验证库存余额页面权限锚点。">
    <template #actions>
      <PButton
        v-if="authStore.hasActionPermission('inventory.balance.export')"
        label="导出余额"
        icon="pi pi-download"
      />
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
import ListPageContainer from '@/page-blocks/table/ListPageContainer.vue'
import { useAuthStore } from '@/stores/auth.store'

const authStore = useAuthStore()
</script>
