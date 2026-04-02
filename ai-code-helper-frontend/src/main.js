import { createApp } from 'vue'
import Root from './Root.vue'
import router from './router'
import './utils/axiosInterceptor'  // 引入 axios 拦截器

const app = createApp(Root)
app.use(router)
app.mount('#app') 