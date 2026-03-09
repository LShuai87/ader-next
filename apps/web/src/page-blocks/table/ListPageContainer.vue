<template>
  <section class="page-list">
    <header class="page-list__header">
      <div class="page-list__heading">
        <p v-if="eyebrow" class="page-list__eyebrow">{{ eyebrow }}</p>
        <h1>{{ title }}</h1>
        <p>{{ description }}</p>
      </div>
      <div v-if="$slots.actions" class="page-list__actions">
        <slot name="actions" />
      </div>
    </header>

    <section v-if="hasSummary || $slots.filters" class="page-list__filters-panel">
      <div v-if="hasSummary" class="page-list__summary">
        <article
          v-for="item in summaryItems"
          :key="item.label"
          :class="['page-list__summary-card', `page-list__summary-card--${item.tone ?? 'neutral'}`]"
        >
          <span>{{ item.label }}</span>
          <strong>{{ item.value }}</strong>
        </article>
      </div>
      <div v-if="$slots.filters" class="page-list__filters">
        <slot name="filters" />
      </div>
    </section>

    <section v-if="$slots.toolbar" class="page-list__toolbar">
      <slot name="toolbar" />
    </section>

    <div class="page-list__body">
      <slot />
    </div>

    <footer v-if="$slots.footer || footerHint" class="page-list__footer">
      <p v-if="footerHint" class="page-list__footer-hint">{{ footerHint }}</p>
      <div v-if="$slots.footer" class="page-list__footer-extra">
        <slot name="footer" />
      </div>
    </footer>
  </section>
</template>

<script setup lang="ts">
import { computed } from 'vue'

type SummaryTone = 'neutral' | 'info' | 'success' | 'warning'

type SummaryItem = {
  label: string
  value: string
  tone?: SummaryTone
}

const props = withDefaults(
  defineProps<{
    eyebrow?: string
    footerHint?: string
    summaryItems?: SummaryItem[]
    title: string
    description: string
  }>(),
  {
    eyebrow: undefined,
    footerHint: undefined,
    summaryItems: () => [],
  },
)

const hasSummary = computed(() => props.summaryItems.length > 0)
</script>

<style scoped>
.page-list {
  display: grid;
  gap: 1rem;
}

.page-list__header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 1rem;
}

.page-list__heading {
  display: grid;
  gap: 0.35rem;
  max-width: 42rem;
}

.page-list__heading h1,
.page-list__heading p,
.page-list__eyebrow {
  margin: 0;
}

.page-list__eyebrow {
  color: #4338ca;
  font-size: 0.76rem;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.page-list__heading h1 {
  color: #0f172a;
  font-size: clamp(1.45rem, 2.8vw, 1.9rem);
}

.page-list__heading p:last-child {
  color: #64748b;
  line-height: 1.55;
}

.page-list__actions {
  display: flex;
  flex-wrap: wrap;
  gap: 0.75rem;
  justify-content: flex-end;
}

.page-list__filters-panel,
.page-list__toolbar,
.page-list__body,
.page-list__footer {
  border: 1px solid rgba(148, 163, 184, 0.16);
  border-radius: 1.4rem;
  background: rgba(255, 255, 255, 0.94);
  box-shadow: 0 24px 50px -42px rgba(15, 23, 42, 0.35);
}

.page-list__filters-panel {
  display: grid;
  gap: 0.85rem;
  padding: 1rem;
}

.page-list__summary {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 0.75rem;
}

.page-list__summary-card {
  display: flex;
  flex-direction: column;
  gap: 0.28rem;
  padding: 0.9rem 1rem;
  border-radius: 1rem;
  background: #f8fafc;
}

.page-list__summary-card span {
  font-size: 0.76rem;
  color: #64748b;
}

.page-list__summary-card strong {
  font-size: 1rem;
  color: #0f172a;
}

.page-list__summary-card--info {
  background: rgba(224, 231, 255, 0.72);
}

.page-list__summary-card--success {
  background: rgba(220, 252, 231, 0.68);
}

.page-list__summary-card--warning {
  background: rgba(254, 249, 195, 0.72);
}

.page-list__filters,
.page-list__toolbar,
.page-list__footer {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 0.75rem;
}

.page-list__filters {
  min-height: 2.75rem;
}

.page-list__toolbar {
  justify-content: space-between;
  padding: 0.9rem 1rem;
}

.page-list__body {
  padding: 1rem;
}

.page-list__footer {
  justify-content: space-between;
  padding: 0.9rem 1rem;
}

.page-list__footer-hint {
  margin: 0;
  color: #64748b;
  font-size: 0.8rem;
}

.page-list__footer-extra {
  display: flex;
  flex-wrap: wrap;
  gap: 0.65rem;
}

.page-list :deep(.list-page-chip),
.page-list :deep(.list-page-toolbar-note) {
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
  min-height: 2.1rem;
  padding: 0.42rem 0.68rem;
  border: 1px solid rgba(148, 163, 184, 0.16);
  border-radius: 999px;
  background: rgba(248, 250, 252, 0.94);
  color: #475569;
  font-size: 0.78rem;
}

@media (max-width: 900px) {
  .page-list__header {
    flex-direction: column;
  }

  .page-list__actions {
    justify-content: flex-start;
  }

  .page-list__summary {
    grid-template-columns: 1fr;
  }
}
</style>
