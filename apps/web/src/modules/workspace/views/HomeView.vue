<template>
  <section class="dashboard-grid">
    <PCard>
      <template #title>欢迎回来</template>
      <template #content>
        <p>当前用户：{{ authStore.currentUser?.displayName }}</p>
        <p>当前组织：{{ authStore.currentOrg?.name }}</p>
        <p>默认落点：{{ authStore.defaultRoute }}</p>
      </template>
    </PCard>

    <PCard>
      <template #title>权限快照</template>
      <template #content>
        <div class="stat-list">
          <div>
            <strong>{{ authStore.grants.pagePermCodes.length }}</strong>
            <span>页面权限</span>
          </div>
          <div>
            <strong>{{ authStore.grants.actionPermCodes.length }}</strong>
            <span>动作权限</span>
          </div>
          <div>
            <strong>{{ authStore.permissionVersion }}</strong>
            <span>权限版本</span>
          </div>
        </div>
      </template>
    </PCard>
  </section>
</template>

<script setup lang="ts">
import { useAuthStore } from '@/stores/auth.store'

const authStore = useAuthStore()
</script>
