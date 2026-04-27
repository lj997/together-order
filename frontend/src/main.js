import { createApp } from 'vue'
import { createRouter, createWebHistory } from 'vue-router'
import App from './App.vue'
import Home from './views/Home.vue'
import CreateOrder from './views/CreateOrder.vue'
import OrderDetail from './views/OrderDetail.vue'
import OrderHistory from './views/OrderHistory.vue'
import './styles.css'

const routes = [
  { path: '/', name: 'Home', component: Home },
  { path: '/create', name: 'CreateOrder', component: CreateOrder },
  { path: '/order/:id', name: 'OrderDetail', component: OrderDetail, props: true },
  { path: '/history', name: 'OrderHistory', component: OrderHistory }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

const app = createApp(App)
app.use(router)
app.mount('#app')
