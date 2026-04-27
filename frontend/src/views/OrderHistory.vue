<template>
  <div class="history-page">
    <div class="card">
      <h2 class="card-title">历史拼单</h2>
      
      <div v-if="loading" class="loading">加载中...</div>
      <div v-else-if="orders.length === 0" class="empty-state">
        <div class="empty-state-icon">📋</div>
        <div class="empty-state-text">暂无历史拼单</div>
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
            <span class="status-badge" :class="order.status === 'CLOSED' ? 'status-closed' : 'status-expired'">
              {{ order.status === 'CLOSED' ? '已结束' : '已截止' }}
            </span>
          </div>
          <div style="display: flex; justify-content: space-between; font-size: 13px; color: #666;">
            <span>创建时间: {{ formatTime(order.createdAt) }}</span>
            <span>截止: {{ formatTime(order.deadline) }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { orderAPI } from '../api/order'

const router = useRouter()
const orders = ref([])
const loading = ref(false)

async function loadOrders() {
  loading.value = true
  try {
    orders.value = await orderAPI.getHistory()
  } catch (e) {
    console.error('加载历史订单失败:', e)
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

onMounted(() => {
  loadOrders()
})
</script>
