<template>
  <section class="list-page-container">
    <header class="list-page-container__header">
      <div>
        <h1>{{ title }}</h1>
        <p>{{ description }}</p>
      </div>
      <div class="list-page-container__actions">
        <slot name="actions" />
      </div>
    </header>

    <div class="list-page-container__body">
      <slot />
    </div>
  </section>
</template>

<script setup lang="ts">
defineProps<{
  title: string
  description: string
}>()
</script>
