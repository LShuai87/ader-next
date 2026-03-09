<template>
  <main class="login-view" aria-labelledby="login-title">
    <section class="login-view__shell">
      <aside class="login-view__stage" aria-labelledby="login-title">
        <header class="login-view__brand-row">
          <div class="login-view__brand-mark" aria-hidden="true">AN</div>
          <div class="login-view__brand-copy">
            <p class="login-view__brand-name">ADER NEXT ERP</p>
            <p class="login-view__brand-note">统一组织身份与权限入口</p>
          </div>
        </header>

        <div class="login-view__headline">
          <p class="login-view__eyebrow">Secure Access</p>
          <h1 id="login-title" class="login-view__title">进入你的组织工作台</h1>
          <p class="login-view__summary">
            登录后系统会装载当前组织、角色、菜单和权限快照，并将你带到默认工作区或原始目标页面。
          </p>
        </div>

        <div class="login-view__stage-overview">
          <section class="login-view__domain-panel" aria-labelledby="login-domain-title">
            <div class="login-view__section-head">
              <p id="login-domain-title" class="login-view__section-title">业务覆盖</p>
              <p class="login-view__section-summary">登录入口不再只是 Week 1 的验证页，而是完整的产品入口层。</p>
            </div>

            <div class="login-view__domain-grid">
              <article v-for="item in loginDomains" :key="item.title" class="login-view__domain-card">
                <div class="login-view__domain-icon" aria-hidden="true">
                  <i :class="item.icon"></i>
                </div>
                <div class="login-view__domain-body">
                  <p class="login-view__domain-title">{{ item.title }}</p>
                  <p class="login-view__domain-description">{{ item.description }}</p>
                </div>
              </article>
            </div>
          </section>

          <section class="login-view__flow-panel" aria-labelledby="login-flow-title">
            <div class="login-view__section-head">
              <p id="login-flow-title" class="login-view__section-title">登录后系统动作</p>
              <p class="login-view__section-summary">保持 ERP 后台的专业感和高密度信息节奏。</p>
            </div>

            <ol class="login-view__flow-list">
              <li v-for="(item, index) in loginFlowSteps" :key="item.title" class="login-view__flow-item">
                <span class="login-view__flow-index" aria-hidden="true">{{ index + 1 }}</span>
                <div class="login-view__flow-content">
                  <p class="login-view__flow-title">{{ item.title }}</p>
                  <p class="login-view__flow-description">{{ item.description }}</p>
                </div>
              </li>
            </ol>
          </section>
        </div>

        <footer class="login-view__stage-footer">
          <span class="login-view__stage-chip">
            <i class="pi pi-building" aria-hidden="true"></i>
            会话锁定当前组织
          </span>
          <span class="login-view__stage-chip">
            <i class="pi pi-sitemap" aria-hidden="true"></i>
            菜单与权限同步装载
          </span>
          <span class="login-view__stage-chip">
            <i class="pi pi-send" aria-hidden="true"></i>
            角色默认路由自动定位
          </span>
        </footer>
      </aside>

      <section class="login-view__panel" aria-labelledby="login-panel-title">
        <div class="login-view__panel-topbar">
          <span class="login-view__status-chip">
            <i class="pi pi-shield" aria-hidden="true"></i>
            统一登录入口
          </span>
          <span v-if="redirectNotice" class="login-view__status-chip login-view__status-chip--notice">
            <i class="pi pi-reply" aria-hidden="true"></i>
            {{ redirectNotice }}
          </span>
        </div>

        <header class="login-view__panel-header">
          <p class="login-view__panel-eyebrow">账号登录</p>
          <h2 id="login-panel-title" class="login-view__panel-title">输入组织与账号信息</h2>
          <p class="login-view__panel-description">
            使用组织编码、账号和密码完成身份校验，然后进入当前角色可访问的工作区。
          </p>
        </header>

        <form class="login-view__form-card" novalidate @submit.prevent="handleSubmit">
          <div class="login-view__field">
            <div class="login-view__label-row">
              <label :for="fieldInputIds.orgCode">组织编码</label>
              <span class="login-view__required">必填</span>
            </div>
            <PInputText
              :id="fieldInputIds.orgCode"
              v-model="form.orgCode"
              fluid
              name="orgCode"
              autocomplete="organization"
              placeholder="例如：ADER"
              spellcheck="false"
              :invalid="Boolean(fieldErrors.orgCode)"
              :aria-describedby="fieldErrors.orgCode ? 'login-org-code-error' : undefined"
            />
            <PMessage
              v-if="fieldErrors.orgCode"
              id="login-org-code-error"
              severity="error"
              size="small"
              variant="simple"
            >
              {{ fieldErrors.orgCode }}
            </PMessage>
          </div>

          <div class="login-view__field">
            <div class="login-view__label-row">
              <label :for="fieldInputIds.username">账号</label>
              <span class="login-view__required">必填</span>
            </div>
            <PInputText
              :id="fieldInputIds.username"
              v-model="form.username"
              fluid
              autofocus
              name="username"
              autocomplete="username"
              placeholder="例如：admin"
              spellcheck="false"
              :invalid="Boolean(fieldErrors.username)"
              :aria-describedby="fieldErrors.username ? 'login-username-error' : undefined"
            />
            <PMessage
              v-if="fieldErrors.username"
              id="login-username-error"
              severity="error"
              size="small"
              variant="simple"
            >
              {{ fieldErrors.username }}
            </PMessage>
          </div>

          <div class="login-view__field">
            <div class="login-view__label-row">
              <label :for="fieldInputIds.password">密码</label>
              <span class="login-view__required">必填</span>
            </div>
            <PPassword
              v-model="form.password"
              fluid
              :feedback="false"
              :input-id="fieldInputIds.password"
              name="password"
              placeholder="请输入密码"
              toggle-mask
              :invalid="Boolean(fieldErrors.password)"
              :input-props="{
                autocomplete: 'current-password',
                'aria-describedby': fieldErrors.password ? 'login-password-error' : undefined,
              }"
            />
            <PMessage
              v-if="fieldErrors.password"
              id="login-password-error"
              severity="error"
              size="small"
              variant="simple"
            >
              {{ fieldErrors.password }}
            </PMessage>
          </div>

          <PMessage v-if="errorMessage" severity="error">
            {{ errorMessage }}
          </PMessage>

          <div class="login-view__submit-group">
            <PButton class="login-view__submit" :loading="submitting" label="登录进入系统" type="submit" />
            <p class="login-view__submit-hint">当前会话会绑定组织上下文，并自动恢复默认路由或目标页面。</p>
          </div>
        </form>

        <div class="login-view__panel-support">
          <section class="login-view__preset-section" aria-labelledby="login-preset-title">
            <div class="login-view__section-head">
              <p id="login-preset-title" class="login-view__section-title">快捷填充</p>
              <p class="login-view__section-summary">用于本地联调和演示环境快速回填账号。</p>
            </div>

            <div class="login-view__preset-list">
              <button
                v-for="account in demoAccounts"
                :key="account.username"
                class="login-view__preset"
                type="button"
                @click="applyDemoAccount(account)"
              >
                <span class="login-view__preset-icon" aria-hidden="true">
                  <i class="pi pi-user"></i>
                </span>
                <span class="login-view__preset-content">
                  <span class="login-view__preset-name">{{ account.label }}</span>
                  <span class="login-view__preset-meta">{{ account.orgCode }} / {{ account.username }}</span>
                </span>
                <i class="pi pi-angle-right login-view__preset-arrow" aria-hidden="true"></i>
              </button>
            </div>
          </section>

          <section class="login-view__help-section" aria-labelledby="login-help-title">
            <div class="login-view__section-head">
              <p id="login-help-title" class="login-view__section-title">访问提示</p>
              <p class="login-view__section-summary">登录页承担真正的产品入口职责，而不只是认证冒烟页。</p>
            </div>

            <ul class="login-view__help-list">
              <li v-for="item in loginHelpItems" :key="item" class="login-view__help-item">
                <i class="pi pi-check-circle" aria-hidden="true"></i>
                <span>{{ item }}</span>
              </li>
            </ul>
          </section>
        </div>
      </section>
    </section>
  </main>
</template>

<script setup lang="ts">
import axios from 'axios'
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import { useAuthStore } from '@/stores/auth.store'

type LoginField = 'orgCode' | 'username' | 'password'

type DemoAccount = {
  label: string
  orgCode: string
  username: string
  password: string
}

type LoginDomain = {
  icon: string
  title: string
  description: string
}

type LoginFlowStep = {
  title: string
  description: string
}

const demoAccounts: DemoAccount[] = [
  {
    label: '管理员',
    orgCode: 'ADER',
    username: 'admin',
    password: 'admin123',
  },
  {
    label: '销售',
    orgCode: 'ADER',
    username: 'sales',
    password: 'sales123',
  },
  {
    label: '库存',
    orgCode: 'ADER',
    username: 'warehouse',
    password: 'warehouse123',
  },
]

const loginDomains: LoginDomain[] = [
  {
    icon: 'pi pi-th-large',
    title: '统一工作台',
    description: '登录后自动进入当前角色的默认工作区，而不是停留在过渡页。',
  },
  {
    icon: 'pi pi-briefcase',
    title: '业务模块协同',
    description: '系统、销售、库存与工作台从同一登录入口装载上下文。',
  },
  {
    icon: 'pi pi-shield',
    title: '权限快照',
    description: '菜单、页面权限和动作权限在登录后一次完成同步。',
  },
  {
    icon: 'pi pi-building',
    title: '组织上下文',
    description: '当前会话会锁定组织身份，避免跨组织脏状态污染。',
  },
]

const loginFlowSteps: LoginFlowStep[] = [
  {
    title: '身份校验',
    description: '使用组织编码、账号和密码完成认证。',
  },
  {
    title: '装载上下文',
    description: '同步当前用户、组织、角色和权限版本。',
  },
  {
    title: '进入工作区',
    description: '回跳目标页面或进入角色默认路由。',
  },
]

const loginHelpItems = [
  '仅支持组织账号密码登录，未授权访问会自动返回登录页。',
  '登录成功后会同步菜单、页面权限和动作权限快照。',
  '建议使用最新版 Chrome 或 Edge 访问以获得稳定体验。',
]

const fieldInputIds: Record<LoginField, string> = {
  orgCode: 'login-org-code',
  username: 'login-username',
  password: 'login-password',
}

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const form = reactive({
  orgCode: 'ADER',
  username: 'admin',
  password: 'admin123',
})

const fieldErrors = reactive<Record<LoginField, string>>({
  orgCode: '',
  username: '',
  password: '',
})

const submitting = ref(false)
const errorMessage = ref('')

const orderedFields: LoginField[] = ['orgCode', 'username', 'password']

const redirectNotice = computed(() =>
  typeof route.query.redirect === 'string' ? '登录后将返回上一目标页面。' : '',
)

const clearFieldError = (field: LoginField) => {
  if (fieldErrors[field]) {
    fieldErrors[field] = ''
  }

  if (errorMessage.value) {
    errorMessage.value = ''
  }
}

const clearFieldErrors = () => {
  orderedFields.forEach((field) => {
    fieldErrors[field] = ''
  })
}

const focusField = async (field: LoginField) => {
  await nextTick()
  document.getElementById(fieldInputIds[field])?.focus()
}

const validateForm = async () => {
  clearFieldErrors()

  if (!form.orgCode.trim()) {
    fieldErrors.orgCode = '请输入组织编码。'
  }

  if (!form.username.trim()) {
    fieldErrors.username = '请输入账号。'
  }

  if (!form.password) {
    fieldErrors.password = '请输入密码。'
  }

  const firstInvalidField = orderedFields.find((field) => Boolean(fieldErrors[field]))

  if (firstInvalidField) {
    await focusField(firstInvalidField)
    return false
  }

  return true
}

const applyDemoAccount = (account: DemoAccount) => {
  form.orgCode = account.orgCode
  form.username = account.username
  form.password = account.password
  clearFieldErrors()
  errorMessage.value = ''
}

watch(() => form.orgCode, () => clearFieldError('orgCode'))
watch(() => form.username, () => clearFieldError('username'))
watch(() => form.password, () => clearFieldError('password'))

onMounted(() => {
  document.documentElement.classList.add('login-page-html')
  document.body.classList.add('login-page-body')
})

onBeforeUnmount(() => {
  document.documentElement.classList.remove('login-page-html')
  document.body.classList.remove('login-page-body')
})

const handleSubmit = async () => {
  errorMessage.value = ''

  if (!(await validateForm())) {
    return
  }

  submitting.value = true

  try {
    await authStore.login({
      orgCode: form.orgCode.trim(),
      username: form.username.trim(),
      password: form.password,
    })

    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : undefined

    if (redirect) {
      await router.replace(redirect)
      return
    }

    await router.replace({ name: authStore.defaultRoute })
  } catch (error) {
    if (axios.isAxiosError(error)) {
      const rawData = error.response?.data
      const parsedData =
        typeof rawData === 'string'
          ? (() => {
              try {
                return JSON.parse(rawData) as { message?: unknown; traceId?: unknown }
              } catch {
                return null
              }
            })()
          : rawData && typeof rawData === 'object'
            ? (rawData as { message?: unknown; traceId?: unknown })
            : null
      const headerTraceId = error.response?.headers?.['x-trace-id']
      const traceId =
        typeof parsedData?.traceId === 'string'
          ? parsedData.traceId
          : typeof headerTraceId === 'string'
            ? headerTraceId
            : ''
      const baseMessage =
        typeof parsedData?.message === 'string' ? parsedData.message : '登录失败，请检查服务端是否已经启动。'
      errorMessage.value = traceId ? `${baseMessage}（TraceId: ${traceId}）` : baseMessage
    } else {
      errorMessage.value = '登录失败，请稍后重试。'
    }
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
:global(html.login-page-html),
:global(body.login-page-body) {
  height: 100%;
  overflow: hidden;
}

:global(body.login-page-body) {
  min-height: 100dvh;
  background:
    radial-gradient(circle at top left, rgba(79, 70, 229, 0.18), transparent 30%),
    linear-gradient(180deg, #eef2ff 0%, #f6f8fc 50%, #edf2f7 100%);
}

:global(body.login-page-body #app) {
  height: 100dvh;
  min-height: 100dvh;
  overflow: hidden;
}

.login-view {
  --login-primary: var(--p-primary-color, #4f46e5);
  --login-primary-strong: var(--p-primary-hover-color, #4338ca);
  --login-surface: var(--p-surface-0, #ffffff);
  --login-surface-muted: var(--p-surface-50, #f8fafc);
  --login-surface-soft: var(--p-surface-100, #f1f5f9);
  --login-border: var(--p-content-border-color, #dbe1ea);
  --login-text: var(--p-text-color, #0f172a);
  --login-text-muted: var(--p-text-muted-color, #64748b);
  --login-shadow: 0 28px 80px -56px rgba(15, 23, 42, 0.48);
  position: relative;
  display: grid;
  place-items: center;
  width: 100%;
  height: 100dvh;
  min-height: 100dvh;
  padding: clamp(0.75rem, 1.2vw, 1rem);
  overflow: hidden;
  background:
    radial-gradient(circle at 10% 10%, rgba(99, 102, 241, 0.16), transparent 24%),
    radial-gradient(circle at 88% 16%, rgba(129, 140, 248, 0.14), transparent 24%),
    linear-gradient(180deg, #eef2ff 0%, #f6f8fc 50%, #edf2f7 100%);
}

.login-view::before {
  content: '';
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(148, 163, 184, 0.08) 1px, transparent 1px),
    linear-gradient(90deg, rgba(148, 163, 184, 0.08) 1px, transparent 1px);
  background-size: 48px 48px;
  mask-image: linear-gradient(180deg, rgba(15, 23, 42, 0.45), transparent 88%);
  pointer-events: none;
}

.login-view__shell {
  display: grid;
  grid-template-columns: minmax(0, 1.12fr) minmax(380px, 468px);
  width: min(1200px, 100%);
  height: min(920px, calc(100dvh - 1.5rem));
  border: 1px solid color-mix(in srgb, var(--login-border) 84%, var(--login-primary) 16%);
  border-radius: 2rem;
  overflow: hidden;
  background: color-mix(in srgb, var(--login-surface) 96%, #ffffff 4%);
  box-shadow: var(--login-shadow);
  backdrop-filter: blur(18px);
}

.login-view__stage,
.login-view__panel {
  min-height: 0;
}

.login-view__stage {
  position: relative;
  display: flex;
  flex-direction: column;
  gap: clamp(0.9rem, 1.7vw, 1.2rem);
  padding: clamp(1.4rem, 2.2vw, 2rem);
  background:
    radial-gradient(circle at 84% 12%, rgba(165, 180, 252, 0.24), transparent 28%),
    linear-gradient(145deg, rgba(15, 23, 42, 0.96) 0%, rgba(30, 41, 59, 0.96) 42%, rgba(49, 46, 129, 0.92) 100%);
}

.login-view__stage::before {
  content: '';
  position: absolute;
  inset: auto -14% -24% 46%;
  aspect-ratio: 1;
  border-radius: 999px;
  background: radial-gradient(circle, rgba(129, 140, 248, 0.34) 0%, transparent 70%);
  pointer-events: none;
}

.login-view__stage > * {
  position: relative;
  z-index: 1;
}

.login-view__brand-row {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.login-view__brand-mark {
  display: grid;
  place-items: center;
  width: 3rem;
  height: 3rem;
  border: 1px solid rgba(255, 255, 255, 0.18);
  border-radius: 1rem;
  background: linear-gradient(160deg, rgba(255, 255, 255, 0.22), rgba(255, 255, 255, 0.08));
  box-shadow: inset 0 1px 1px rgba(255, 255, 255, 0.14);
  color: #ffffff;
  font-size: 0.95rem;
  font-weight: 700;
  letter-spacing: 0.08em;
}

.login-view__brand-copy {
  display: flex;
  flex-direction: column;
  gap: 0.2rem;
}

.login-view__brand-name,
.login-view__brand-note {
  margin: 0;
}

.login-view__brand-name {
  color: #ffffff;
  font-size: 0.8125rem;
  font-weight: 700;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}

.login-view__brand-note {
  color: rgba(226, 232, 240, 0.76);
  font-size: 0.875rem;
}

.login-view__headline {
  display: flex;
  flex-direction: column;
  gap: 0.7rem;
  max-width: 32rem;
}

.login-view__eyebrow {
  width: fit-content;
  margin: 0;
  padding: 0.42rem 0.78rem;
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 999px;
  background: rgba(15, 23, 42, 0.2);
  color: rgba(224, 231, 255, 0.94);
  font-size: 0.75rem;
  font-weight: 700;
  letter-spacing: 0.1em;
  text-transform: uppercase;
}

.login-view__title {
  max-width: 10ch;
  margin: 0;
  color: #ffffff;
  font-size: clamp(2.3rem, 4vw, 4rem);
  line-height: 0.92;
  letter-spacing: -0.065em;
}

.login-view__summary {
  max-width: 34rem;
  margin: 0;
  color: rgba(226, 232, 240, 0.84);
  font-size: 0.9rem;
  line-height: 1.6;
}

.login-view__stage-overview {
  display: grid;
  grid-template-columns: minmax(0, 1.08fr) minmax(0, 0.92fr);
  gap: 1rem;
  min-height: 0;
  align-items: start;
}

.login-view__domain-panel,
.login-view__flow-panel {
  display: grid;
  gap: 0.75rem;
  min-height: 0;
  padding: 0.9rem;
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 1.35rem;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.13), rgba(255, 255, 255, 0.08));
  backdrop-filter: blur(12px);
}

.login-view__section-head {
  display: flex;
  flex-direction: column;
  gap: 0.24rem;
}

.login-view__section-title,
.login-view__section-summary {
  margin: 0;
}

.login-view__section-title {
  color: inherit;
  font-size: 0.875rem;
  font-weight: 700;
}

.login-view__section-summary {
  color: inherit;
  font-size: 0.8125rem;
  line-height: 1.5;
  opacity: 0.78;
}

.login-view__domain-panel .login-view__section-title,
.login-view__flow-panel .login-view__section-title,
.login-view__domain-panel .login-view__section-summary,
.login-view__flow-panel .login-view__section-summary {
  color: rgba(241, 245, 249, 0.96);
}

.login-view__domain-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0.625rem;
}

.login-view__domain-card {
  display: grid;
  grid-template-columns: auto 1fr;
  gap: 0.65rem;
  align-items: flex-start;
  padding: 0.72rem;
  border-radius: 1rem;
  background: rgba(15, 23, 42, 0.18);
}

.login-view__domain-icon {
  display: grid;
  place-items: center;
  width: 2.25rem;
  height: 2.25rem;
  border-radius: 0.9rem;
  background: rgba(255, 255, 255, 0.12);
  color: #ffffff;
}

.login-view__domain-body {
  min-width: 0;
}

.login-view__domain-title,
.login-view__domain-description {
  margin: 0;
}

.login-view__domain-title {
  color: #ffffff;
  font-size: 0.85rem;
  font-weight: 700;
}

.login-view__domain-description {
  margin-top: 0.22rem;
  color: rgba(226, 232, 240, 0.8);
  font-size: 0.775rem;
  line-height: 1.45;
}

.login-view__flow-list {
  display: grid;
  gap: 0.65rem;
  margin: 0;
  padding: 0;
  list-style: none;
}

.login-view__flow-item {
  display: grid;
  grid-template-columns: auto 1fr;
  gap: 0.7rem;
  align-items: flex-start;
}

.login-view__flow-index {
  display: grid;
  place-items: center;
  width: 1.75rem;
  height: 1.75rem;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.16);
  color: #ffffff;
  font-size: 0.8125rem;
  font-weight: 700;
}

.login-view__flow-title,
.login-view__flow-description {
  margin: 0;
}

.login-view__flow-title {
  color: #ffffff;
  font-size: 0.84rem;
  font-weight: 700;
}

.login-view__flow-description {
  margin-top: 0.18rem;
  color: rgba(226, 232, 240, 0.8);
  font-size: 0.78rem;
  line-height: 1.45;
}

.login-view__stage-footer {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  margin-top: auto;
}

.login-view__stage-chip {
  display: inline-flex;
  align-items: center;
  gap: 0.45rem;
  padding: 0.52rem 0.75rem;
  border: 1px solid rgba(255, 255, 255, 0.14);
  border-radius: 999px;
  background: rgba(15, 23, 42, 0.2);
  color: rgba(248, 250, 252, 0.94);
  font-size: 0.72rem;
}

.login-view__panel {
  display: flex;
  flex-direction: column;
  gap: 0.85rem;
  padding: clamp(1.4rem, 2.2vw, 2rem);
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.98), rgba(248, 250, 252, 0.96));
}

.login-view__panel-topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.75rem;
  flex-wrap: wrap;
}

.login-view__status-chip {
  display: inline-flex;
  align-items: center;
  gap: 0.45rem;
  padding: 0.48rem 0.72rem;
  border: 1px solid color-mix(in srgb, var(--login-border) 78%, var(--login-primary) 22%);
  border-radius: 999px;
  background: color-mix(in srgb, var(--login-surface-soft) 82%, var(--login-primary) 18%);
  color: var(--login-primary-strong);
  font-size: 0.72rem;
  font-weight: 700;
}

.login-view__status-chip--notice {
  background: color-mix(in srgb, var(--login-surface-soft) 94%, var(--login-primary) 6%);
  color: var(--login-text-muted);
}

.login-view__panel-header {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.login-view__panel-eyebrow,
.login-view__panel-title,
.login-view__panel-description {
  margin: 0;
}

.login-view__panel-eyebrow {
  color: var(--login-primary-strong);
  font-size: 0.8125rem;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.login-view__panel-title {
  color: var(--login-text);
  font-size: clamp(1.65rem, 2.7vw, 2.05rem);
  line-height: 1.02;
  letter-spacing: -0.04em;
}

.login-view__panel-description {
  color: var(--login-text-muted);
  font-size: 0.84rem;
  line-height: 1.42;
}

.login-view__form-card {
  display: flex;
  flex-direction: column;
  gap: 0.7rem;
  padding: 0.85rem;
  border: 1px solid var(--login-border);
  border-radius: 1.4rem;
  background: color-mix(in srgb, var(--login-surface) 92%, var(--login-surface-soft) 8%);
}

.login-view__field {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
}

.login-view__label-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.75rem;
}

.login-view__label-row label {
  color: var(--login-text);
  font-size: 0.88rem;
  font-weight: 600;
}

.login-view__required {
  color: var(--login-text-muted);
  font-size: 0.76rem;
}

.login-view__field :deep(.p-inputtext),
.login-view__field :deep(.p-password),
.login-view__field :deep(.p-password .p-inputtext) {
  width: 100%;
  min-height: 2.7rem;
  border-radius: 0.9rem;
}

.login-view__field :deep(.p-inputtext),
.login-view__field :deep(.p-password .p-inputtext) {
  border-color: color-mix(in srgb, var(--login-border) 84%, var(--login-primary) 16%);
  background: color-mix(in srgb, var(--login-surface) 92%, var(--login-surface-soft) 8%);
  transition:
    border-color 160ms ease,
    box-shadow 160ms ease,
    background-color 160ms ease;
}

.login-view__field :deep(.p-inputtext:enabled:hover),
.login-view__field :deep(.p-password .p-inputtext:enabled:hover) {
  border-color: color-mix(in srgb, var(--login-border) 42%, var(--login-primary) 58%);
}

.login-view__field :deep(.p-inputtext:enabled:focus),
.login-view__field :deep(.p-password .p-inputtext:enabled:focus) {
  border-color: var(--login-primary);
  box-shadow: 0 0 0 0.25rem color-mix(in srgb, var(--login-primary) 16%, transparent);
}

.login-view__field :deep(.p-password-toggle-mask) {
  color: var(--login-text-muted);
}

.login-view__form-card :deep(.p-message) {
  margin: 0;
}

.login-view__submit-group {
  display: grid;
  gap: 0.6rem;
}

.login-view__submit {
  width: 100%;
  min-height: 2.85rem;
  justify-content: center;
  border-radius: 1rem;
  font-weight: 600;
}

.login-view__submit-hint {
  margin: 0;
  color: var(--login-text-muted);
  font-size: 0.78rem;
  line-height: 1.45;
}

.login-view__panel-support {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 0.92fr);
  gap: 0.75rem;
  min-height: 0;
  align-items: start;
  margin-top: auto;
}

.login-view__preset-section,
.login-view__help-section {
  display: grid;
  align-content: start;
  gap: 0.45rem;
  min-height: 0;
  padding: 0.72rem;
  border: 1px solid var(--login-border);
  border-radius: 1.35rem;
  background: var(--login-surface);
}

.login-view__preset-section .login-view__section-title,
.login-view__help-section .login-view__section-title {
  color: var(--login-text);
}

.login-view__preset-section .login-view__section-summary,
.login-view__help-section .login-view__section-summary {
  color: var(--login-text-muted);
  font-size: 0.75rem;
  line-height: 1.35;
}

.login-view__preset-list {
  display: grid;
  gap: 0.32rem;
}

.login-view__preset {
  display: grid;
  grid-template-columns: auto 1fr auto;
  align-items: center;
  gap: 0.6rem;
  min-height: 2.8rem;
  padding: 0.48rem 0.62rem;
  border: 1px solid var(--login-border);
  border-radius: 1rem;
  background: var(--login-surface-muted);
  color: inherit;
  font: inherit;
  text-align: left;
  cursor: pointer;
  transition:
    transform 160ms ease,
    border-color 160ms ease,
    background-color 160ms ease,
    box-shadow 160ms ease;
}

.login-view__preset:hover {
  border-color: color-mix(in srgb, var(--login-border) 52%, var(--login-primary) 48%);
  background: color-mix(in srgb, var(--login-surface-muted) 84%, var(--login-primary) 16%);
  box-shadow: 0 18px 36px -30px rgba(79, 70, 229, 0.42);
  transform: translateY(-1px);
}

.login-view__preset:focus-visible {
  outline: 2px solid var(--login-primary);
  outline-offset: 2px;
}

.login-view__preset-icon {
  display: grid;
  place-items: center;
  width: 2rem;
  height: 2rem;
  border-radius: 0.9rem;
  background: color-mix(in srgb, var(--login-surface) 74%, var(--login-primary) 26%);
  color: var(--login-primary-strong);
}

.login-view__preset-content {
  display: flex;
  flex-direction: column;
  gap: 0.18rem;
  min-width: 0;
}

.login-view__preset-name {
  color: var(--login-text);
  font-size: 0.8rem;
  font-weight: 700;
}

.login-view__preset-meta {
  color: var(--login-text-muted);
  font-size: 0.72rem;
}

.login-view__preset-arrow {
  color: var(--login-text-muted);
  font-size: 0.875rem;
}

.login-view__help-list {
  display: grid;
  gap: 0.45rem;
  margin: 0;
  padding: 0;
  list-style: none;
}

.login-view__help-item {
  display: flex;
  align-items: flex-start;
  gap: 0.6rem;
  color: var(--login-text);
  font-size: 0.74rem;
  line-height: 1.35;
}

.login-view__help-item .pi {
  margin-top: 0.12rem;
  color: var(--login-primary-strong);
}

@media (max-width: 1080px) {
  .login-view__shell {
    grid-template-columns: minmax(0, 1fr) minmax(360px, 430px);
  }

  .login-view__stage-overview {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 920px), (max-height: 820px) {
  .login-view {
    padding: 0.875rem;
  }

  .login-view__shell {
    grid-template-columns: 1fr;
    max-height: none;
  }

  .login-view__stage {
    gap: 0.9rem;
    padding: 1.25rem 1.25rem 0;
  }

  .login-view__stage-overview,
  .login-view__stage-footer {
    display: none;
  }

  .login-view__panel {
    padding: 1.25rem;
  }
}

@media (max-height: 760px) {
  .login-view__title {
    font-size: clamp(2.1rem, 4vw, 3.2rem);
  }

  .login-view__summary {
    font-size: 0.875rem;
    line-height: 1.58;
  }

  .login-view__panel-support {
    grid-template-columns: 1fr;
  }

  .login-view__help-section {
    display: none;
  }
}

@media (max-width: 640px) {
  .login-view__shell {
    border-radius: 1.5rem;
  }

  .login-view__brand-row {
    gap: 0.8rem;
  }

  .login-view__brand-mark {
    width: 2.75rem;
    height: 2.75rem;
  }

  .login-view__title {
    font-size: clamp(2rem, 10vw, 2.8rem);
  }

  .login-view__panel-support {
    grid-template-columns: 1fr;
  }

  .login-view__preset {
    grid-template-columns: auto 1fr;
  }

  .login-view__preset-arrow {
    display: none;
  }
}
</style>
