<template>
  <ListPageContainer title="销售订单" description="占位页用于验证销售菜单、页面与动作权限是否生效。">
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
import ListPageContainer from '@/page-blocks/table/ListPageContainer.vue'
import { useAuthStore } from '@/stores/auth.store'

const authStore = useAuthStore()
</script>
