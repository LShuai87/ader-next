<template>
  <ListPageContainer title="角色管理" description="用于验证系统管理页面权限与按钮权限的最小闭环。">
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
import ListPageContainer from '@/page-blocks/table/ListPageContainer.vue'
import { useAuthStore } from '@/stores/auth.store'

const authStore = useAuthStore()
</script>
