<template>
  <div class="login-view">
    <PCard class="login-view__card">
      <template #title>ERP 登录</template>
      <template #subtitle>Week 1 最小认证闭环</template>
      <template #content>
        <form class="login-view__form" @submit.prevent="handleSubmit">
          <div class="field-block">
            <label for="orgCode">组织编码</label>
            <PInputText id="orgCode" v-model="form.orgCode" placeholder="例如：ADER" />
          </div>

          <div class="field-block">
            <label for="username">账号</label>
            <PInputText id="username" v-model="form.username" placeholder="例如：admin" />
          </div>

          <div class="field-block">
            <label for="password">密码</label>
            <PPassword id="password" v-model="form.password" :feedback="false" toggle-mask />
          </div>

          <PMessage v-if="errorMessage" severity="error">{{ errorMessage }}</PMessage>

          <PButton :loading="submitting" label="登录并加载权限" type="submit" />
        </form>

        <PDivider />

        <div class="login-view__tips">
          <p>演示账号：</p>
          <ul>
            <li><code>ADER / admin / admin123</code></li>
            <li><code>ADER / sales / sales123</code></li>
            <li><code>ADER / warehouse / warehouse123</code></li>
          </ul>
        </div>
      </template>
    </PCard>
  </div>
</template>

<script setup lang="ts">
import axios from 'axios'
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import { useAuthStore } from '@/stores/auth.store'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const form = reactive({
  orgCode: 'ADER',
  username: 'admin',
  password: 'admin123',
})
const submitting = ref(false)
const errorMessage = ref('')

const handleSubmit = async () => {
  errorMessage.value = ''
  submitting.value = true

  try {
    await authStore.login({ ...form })

    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : undefined

    if (redirect) {
      await router.replace(redirect)
      return
    }

    await router.replace({ name: authStore.defaultRoute })
  } catch (error) {
    if (axios.isAxiosError(error)) {
      errorMessage.value = error.response?.data?.message ?? '登录失败，请检查服务端是否启动'
    } else {
      errorMessage.value = '登录失败，请稍后重试'
    }
  } finally {
    submitting.value = false
  }
}
</script>
