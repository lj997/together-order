<template>
  <div class="home-page">
    <div class="card">
      <h2 class="card-title">活跃拼单</h2>
      <div v-if="loading" class="loading">加载中...</div>
      <div v-else-if="orders.length === 0" class="empty-state">
        <div class="empty-state-icon">🍜</div>
        <div class="empty-state-text">暂无活跃拼单，快来发起一个吧！</div>
      </div>
      <div v-else>
        <div 
          v-for="order in orders" 
          :key="order.id" 
          class="card"
          style="cursor: pointer; margin-bottom: 12px; background: #fafafa;"
          @click="goToDetail(order.id)"
        >
          <div style="display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 8px;">
            <div>
              <h3 style="font-size: 16px; font-weight: 600; margin-bottom: 4px;">{{ order.restaurantName }}</h3>
              <p style="font-size: 13px; color: #666;">拼主: {{ order.ownerNickname }}</p>
            </div>
            <span class="status-badge status-active">进行中</span>
          </div>
          <div style="display: flex; justify-content: space-between; font-size: 13px; color: #666;">
            <span>截止: {{ formatTime(order.deadline) }}</span>
            <span>菜单类型: {{ order.menuType === 'text' ? '文本列表' : '图片' }}</span>
          </div>
        </div>
      </div>
    </div>
    
    <button class="fab" @click="goToCreate">+</button>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { orderAPI } from '../api/order'

const router = useRouter()
const orders = ref([])
const loading = ref(false)
let pollInterval = null

async function loadOrders() {
  loading.value = true
  try {
    orders.value = await orderAPI.getActive()
  } catch (e) {
    console.error('加载订单失败:', e)
  } finally {
    loading.value = false
  }
}

function formatTime(time) {
  if (!time) return ''
  const date = new Date(time)
  return `${date.getMonth() + 1}/${date.getDate()} ${date.getHours()}:${String(date.getMinutes()).padStart(2, '0')}`
}

function goToDetail(id) {
  router.push(`/order/${id}`)
}

function goToCreate() {
  router.push('/create')
}

onMounted(() => {
  loadOrders()
  pollInterval = setInterval(loadOrders, 5000)
})

onUnmounted(() => {
  if (pollInterval) {
    clearInterval(pollInterval)
  }
})
</script>
