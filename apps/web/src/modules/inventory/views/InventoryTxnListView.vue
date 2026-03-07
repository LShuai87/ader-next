<template>
  <ListPageContainer title="库存事务" description="占位页用于验证库存事务页面权限锚点。">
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
import ListPageContainer from '@/page-blocks/table/ListPageContainer.vue'
import { useAuthStore } from '@/stores/auth.store'

const authStore = useAuthStore()
</script>
