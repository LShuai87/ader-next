import { createPinia } from 'pinia'
import { createApp } from 'vue'

import App from '@/app/App.vue'
import { installPrimeVue } from '@/app/plugins/primevue'
import { appRuntimeEnv } from '@/config/env'
import { createAppRouter } from '@/router'
import './style.css'

const app = createApp(App)
const pinia = createPinia()
const router = createAppRouter(pinia)

document.title = appRuntimeEnv.appTitle

installPrimeVue(app)
app.use(pinia)
app.use(router)
app.mount('#app')
