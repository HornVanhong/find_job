import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import { vRipple } from './directives/ripple'
import './style.css'

const app = createApp(App)
app.use(createPinia())
app.use(router)
app.directive('ripple', vRipple)
app.mount('#app')
