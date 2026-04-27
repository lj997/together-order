<template>
  <div class="order-detail-page">
    <div v-if="loading" class="loading">加载中...</div>
    <div v-else-if="!order" class="error">订单不存在</div>
    <div v-else>
      <div class="card">
        <div style="display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 12px;">
          <div>
            <h2 class="card-title" style="margin-bottom: 4px;">{{ order.restaurantName }}</h2>
            <p style="font-size: 13px; color: #666;">拼主: {{ order.ownerNickname }}</p>
            <p v-if="order.restaurantAddress" style="font-size: 13px; color: #666;">地址: {{ order.restaurantAddress }}</p>
          </div>
          <span class="status-badge" :class="statusClass">{{ statusText }}</span>
        </div>
        
        <div class="divider"></div>
        
        <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 8px;">
          <div style="font-size: 13px; color: #666;">
            截止时间: {{ formatTime(order.deadline) }}
          </div>
          <button v-if="isActive && isOwner" class="btn btn-danger" style="padding: 6px 12px; font-size: 13px;" @click="closeOrder">
            结束拼单
          </button>
          <button class="btn btn-secondary" style="padding: 6px 12px; font-size: 13px;" @click="refresh">
            🔄 刷新
          </button>
        </div>
      </div>
      
      <div v-if="!nickname && isActive" class="nickname-input">
        <div class="form-group">
          <input 
            type="text" 
            class="form-input" 
            v-model="nicknameInput"
            placeholder="请输入你的昵称加入拼单"
            @keyup.enter="joinOrder"
          />
          <button class="btn btn-primary" @click="joinOrder">加入</button>
        </div>
      </div>
      
      <div v-if="nickname && isActive" class="nickname-input">
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <span>你好, <strong>{{ nickname }}</strong></span>
          <button class="btn btn-secondary" style="padding: 6px 12px; font-size: 13px;" @click="switchUser">切换账号</button>
        </div>
      </div>
      
      <div v-if="error" class="error">{{ error }}</div>
      
      <div v-if="order.menuType === 'text' && order.menuContent" class="card">
        <h3 class="card-title">菜单</h3>
        <div v-for="(item, index) in menuItems" :key="index" class="menu-item">
          <div style="display: flex; align-items: center; gap: 12px; flex: 1;">
            <span class="menu-item-name">{{ item.name }}</span>
            <span class="menu-item-price">￥{{ item.price }}</span>
          </div>
          <div v-if="nickname && isActive" class="quantity-control">
            <button class="quantity-btn" :disabled="!getMyQuantity(item.name)" @click="decreaseItem(item)">-</button>
            <span class="quantity-value">{{ getMyQuantity(item.name) }}</span>
            <button class="quantity-btn" @click="increaseItem(item)">+</button>
          </div>
          <span v-else class="quantity-value" style="min-width: auto;">×{{ getTotalQuantity(item.name) }}</span>
        </div>
      </div>
      
      <div v-if="order.menuType === 'image'" class="card">
        <h3 class="card-title">菜单</h3>
        <div v-if="order.menuImageUrl" style="margin-bottom: 12px;">
          <img :src="order.menuImageUrl" alt="菜单" style="max-width: 100%; border-radius: 8px;" />
        </div>
        <div v-if="order.menuContent" style="white-space: pre-wrap; color: #666;">
          {{ order.menuContent }}
        </div>
        
        <div v-if="nickname && isActive" style="margin-top: 16px;">
          <div class="divider"></div>
          <h4 style="margin-bottom: 8px;">手动添加菜品</h4>
          <div style="display: flex; gap: 8px; margin-bottom: 8px;">
            <input 
              type="text" 
              class="form-input" 
              v-model="customItemName"
              placeholder="菜品名称"
              style="flex: 1;"
            />
            <input 
              type="number" 
              class="form-input" 
              v-model.number="customItemPrice"
              placeholder="价格"
              style="width: 100px;"
              min="0"
              step="0.01"
            />
          </div>
          <div style="display: flex; gap: 8px; align-items: center;">
            <div class="quantity-control">
              <button class="quantity-btn" :disabled="customItemQuantity <= 1" @click="customItemQuantity--">-</button>
              <span class="quantity-value">{{ customItemQuantity }}</span>
              <button class="quantity-btn" @click="customItemQuantity++">+</button>
            </div>
            <button class="btn btn-primary" :disabled="!customItemName || !customItemPrice" @click="addCustomItem">添加</button>
          </div>
        </div>
      </div>
      
      <div class="card">
        <h3 class="card-title">参与者 ({{ participants.length }})</h3>
        
        <div v-if="participants.length === 0" class="empty-state" style="padding: 20px;">
          <div class="empty-state-text">暂无参与者</div>
        </div>
        
        <div v-for="p in participants" :key="p.id" class="participant-section">
          <div class="participant-header">
            <span class="participant-name">{{ p.nickname }} <span v-if="p.nickname === order.ownerNickname" style="color: #667eea;">(拼主)</span></span>
            <span class="participant-total">￥{{ getParticipantTotal(p.nickname) }}</span>
          </div>
          
          <div v-if="getParticipantItems(p.nickname).length === 0" style="color: #999; font-size: 13px; padding-left: 8px;">
            暂未点单
          </div>
          
          <div v-for="(item, idx) in getParticipantItems(p.nickname)" :key="idx" class="participant-item">
            <div>
              <span>{{ item.itemName }}</span>
              <span style="color: #666; margin-left: 8px;">￥{{ item.price }} × {{ item.quantity }}</span>
            </div>
            <div style="display: flex; align-items: center; gap: 8px;">
              <span class="price">￥{{ item.amount }}</span>
              <div v-if="nickname === p.nickname && isActive" class="quantity-control">
                <button class="quantity-btn" @click="updateItemQuantity(item, item.quantity - 1)">-</button>
                <button class="quantity-btn" @click="updateItemQuantity(item, item.quantity + 1)">+</button>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div class="summary-section">
        <h3 class="summary-title">汇总统计</h3>
        
        <div v-if="summaryItems.length === 0" style="color: #999; text-align: center; padding: 20px;">
          暂无订单数据
        </div>
        
        <div v-else>
          <div v-for="item in summaryItems" :key="item.itemName" class="summary-item">
            <span>{{ item.itemName }}</span>
            <span>×{{ item.totalQuantity }} = <span class="price">￥{{ item.totalAmount }}</span></span>
          </div>
          
          <div class="summary-total">
            <span>总计</span>
            <span class="price">￥{{ totalAmount }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { orderAPI, itemAPI, menuAPI } from '../api/order'

const route = useRoute()
const router = useRouter()

const orderId = computed(() => parseInt(route.params.id))
const order = ref(null)
const participants = ref([])
const menuItems = ref([])
const loading = ref(true)
const error = ref('')
const nickname = ref('')
const nicknameInput = ref('')
const customItemName = ref('')
const customItemPrice = ref(null)
const customItemQuantity = ref(1)

let pollInterval = null
let summary = null

const isActive = computed(() => order.value && order.value.status === 'ACTIVE')
const isOwner = computed(() => order.value && nickname.value === order.value.ownerNickname)
const statusClass = computed(() => {
  if (!order.value) return ''
  switch (order.value.status) {
    case 'ACTIVE': return 'status-active'
    case 'CLOSED': return 'status-closed'
    case 'EXPIRED': return 'status-expired'
    default: return ''
  }
})
const statusText = computed(() => {
  if (!order.value) return ''
  switch (order.value.status) {
    case 'ACTIVE': return '进行中'
    case 'CLOSED': return '已结束'
    case 'EXPIRED': return '已截止'
    default: return order.value.status
  }
})
const summaryItems = computed(() => summary?.summaryItems || [])
const totalAmount = computed(() => summary?.totalAmount || 0)

function formatTime(time) {
  if (!time) return ''
  const date = new Date(time)
  return `${date.getMonth() + 1}/${date.getDate()} ${date.getHours()}:${String(date.getMinutes()).padStart(2, '0')}`
}

function getTotalQuantity(itemName) {
  if (!summary) return 0
  const item = summaryItems.value.find(i => i.itemName === itemName)
  return item ? item.totalQuantity : 0
}

function getMyQuantity(itemName) {
  if (!summary || !nickname.value) return 0
  const items = getParticipantItems(nickname.value)
  const item = items.find(i => i.itemName === itemName)
  return item ? item.quantity : 0
}

function getParticipantItems(nick) {
  if (!summary || !summary.participantItems) return []
  return summary.participantItems[nick] || []
}

function getParticipantTotal(nick) {
  const items = getParticipantItems(nick)
  return items.reduce((sum, item) => sum + parseFloat(item.amount), 0).toFixed(2)
}

async function refresh() {
  error.value = ''
  try {
    order.value = await orderAPI.getById(orderId.value)
    participants.value = (await orderAPI.getSummary(orderId.value)).participants || []
    summary = await orderAPI.getSummary(orderId.value)
    
    if (order.value.menuType === 'text' && order.value.menuContent) {
      menuItems.value = await menuAPI.parse(order.value.menuContent)
    }
  } catch (e) {
    error.value = e.message
  }
}

async function joinOrder() {
  if (!nicknameInput.value.trim()) return
  
  try {
    await orderAPI.join(orderId.value, nicknameInput.value.trim())
    nickname.value = nicknameInput.value.trim()
    localStorage.setItem('lastNickname', nickname.value)
    await refresh()
  } catch (e) {
    error.value = e.message
  }
}

function switchUser() {
  nickname.value = ''
  nicknameInput.value = ''
}

async function increaseItem(item) {
  const currentQty = getMyQuantity(item.name)
  await addOrUpdateItem(item.name, item.price, currentQty + 1)
}

async function decreaseItem(item) {
  const currentQty = getMyQuantity(item.name)
  if (currentQty > 0) {
    await addOrUpdateItem(item.name, item.price, currentQty - 1)
  }
}

async function addOrUpdateItem(name, price, quantity) {
  try {
    const myItems = getParticipantItems(nickname.value)
    const existing = myItems.find(i => i.itemName === name)
    
    if (existing) {
      await itemAPI.updateQuantity(orderId.value, existing.itemId, quantity, nickname.value)
    } else if (quantity > 0) {
      await itemAPI.add(orderId.value, {
        nickname: nickname.value,
        itemName: name,
        itemPrice: parseFloat(price),
        quantity: quantity
      })
    }
    
    await refresh()
  } catch (e) {
    error.value = e.message
  }
}

async function updateItemQuantity(item, newQuantity) {
  try {
    await itemAPI.updateQuantity(orderId.value, item.itemId, newQuantity, nickname.value)
    await refresh()
  } catch (e) {
    error.value = e.message
  }
}

async function addCustomItem() {
  if (!customItemName.value || !customItemPrice.value) return
  
  try {
    await itemAPI.add(orderId.value, {
      nickname: nickname.value,
      itemName: customItemName.value,
      itemPrice: customItemPrice.value,
      quantity: customItemQuantity.value
    })
    
    customItemName.value = ''
    customItemPrice.value = null
    customItemQuantity.value = 1
    
    await refresh()
  } catch (e) {
    error.value = e.message
  }
}

async function closeOrder() {
  if (!confirm('确定要结束拼单吗？结束后将无法修改。')) return
  
  try {
    await orderAPI.close(orderId.value, nickname.value)
    await refresh()
  } catch (e) {
    error.value = e.message
  }
}

watch(() => route.params.id, async () => {
  loading.value = true
  await refresh()
  loading.value = false
}, { immediate: true })

onMounted(async () => {
  const lastNickname = localStorage.getItem('lastNickname')
  if (lastNickname) {
    nicknameInput.value = lastNickname
  }
  
  loading.value = true
  await refresh()
  loading.value = false
  
  pollInterval = setInterval(refresh, 3000)
})

onUnmounted(() => {
  if (pollInterval) {
    clearInterval(pollInterval)
  }
})
</script>
