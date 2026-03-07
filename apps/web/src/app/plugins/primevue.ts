import type { App } from 'vue'

import Aura from '@primeuix/themes/aura'
import PrimeVue from 'primevue/config'
import Button from 'primevue/button'
import Card from 'primevue/card'
import Divider from 'primevue/divider'
import InputText from 'primevue/inputtext'
import Message from 'primevue/message'
import Password from 'primevue/password'
import Tag from 'primevue/tag'
import 'primeicons/primeicons.css'

export function installPrimeVue(app: App) {
  app.use(PrimeVue, {
    theme: {
      preset: Aura,
    },
  })

  app.component('PButton', Button)
  app.component('PCard', Card)
  app.component('PDivider', Divider)
  app.component('PInputText', InputText)
  app.component('PMessage', Message)
  app.component('PPassword', Password)
  app.component('PTag', Tag)
}
