<template>
  <div class="create-page">
    <div class="card">
      <h2 class="card-title">发起新拼单</h2>
      
      <div v-if="error" class="error">{{ error }}</div>
      
      <div class="form-group">
        <label class="form-label">我的昵称 *</label>
        <input 
          type="text" 
          class="form-input" 
          v-model="form.ownerNickname"
          placeholder="请输入你的昵称"
        />
      </div>
      
      <div class="form-group">
        <label class="form-label">选择餐厅 *</label>
        <select class="form-select" v-model="selectedRestaurant" @change="onRestaurantChange">
          <option value="">-- 请选择 --</option>
          <option v-for="r in restaurants" :key="r.id" :value="r.name">{{ r.name }}</option>
          <option value="custom">自定义餐厅</option>
        </select>
      </div>
      
      <div v-if="showCustomRestaurant" class="form-group">
        <label class="form-label">餐厅名称 *</label>
        <input 
          type="text" 
          class="form-input" 
          v-model="form.restaurantName"
          placeholder="请输入餐厅名称"
        />
        <label class="form-label" style="margin-top: 8px;">餐厅地址</label>
        <input 
          type="text" 
          class="form-input" 
          v-model="form.restaurantAddress"
          placeholder="请输入餐厅地址（选填）"
        />
      </div>
      
      <div class="form-group">
        <label class="form-label">菜单类型 *</label>
        <div class="tabs">
          <div 
            class="tab" 
            :class="{ active: form.menuType === 'text' }"
            @click="form.menuType = 'text'"
          >文本列表</div>
          <div 
            class="tab" 
            :class="{ active: form.menuType === 'image' }"
            @click="form.menuType = 'image'"
          >图片</div>
        </div>
      </div>
      
      <div v-if="form.menuType === 'text'" class="form-group">
        <label class="form-label">菜单内容 *</label>
        <textarea 
          class="form-textarea" 
          v-model="form.menuContent"
          placeholder="请粘贴菜单，每行一个菜品，格式如：&#10;红烧肉 ￥28&#10;清蒸鱼 ￥35&#10;清炒时蔬 ￥18"
          rows="8"
        ></textarea>
        <div v-if="parsedMenu.length > 0" style="margin-top: 12px;">
          <div style="font-size: 13px; color: #666; margin-bottom: 8px;">解析预览：</div>
          <div v-for="(item, index) in parsedMenu" :key="index" class="menu-item">
            <span class="menu-item-name">{{ item.name }}</span>
            <span class="menu-item-price">￥{{ item.price }}</span>
          </div>
        </div>
      </div>
      
      <div v-if="form.menuType === 'image'" class="form-group">
        <label class="form-label">图片链接</label>
        <input 
          type="text" 
          class="form-input" 
          v-model="form.menuImageUrl"
          placeholder="请输入菜单图片URL（选填）"
        />
        <div style="margin-top: 8px;">
          <textarea 
            class="form-textarea" 
            v-model="form.menuContent"
            placeholder="也可以输入一些备注说明..."
            rows="3"
          ></textarea>
        </div>
      </div>
      
      <div class="form-group">
        <label class="form-label">截止时间 *</label>
        <input 
          type="datetime-local" 
          class="form-input" 
          v-model="form.deadline"
        />
      </div>
      
      <button 
        class="btn btn-primary btn-block" 
        :disabled="submitting || !canSubmit"
        @click="submit"
      >
        {{ submitting ? '创建中...' : '发起拼单' }}
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { restaurantAPI, orderAPI, menuAPI } from '../api/order'

const router = useRouter()
const restaurants = ref([])
const selectedRestaurant = ref('')
const showCustomRestaurant = ref(false)
const parsedMenu = ref([])
const error = ref('')
const submitting = ref(false)

const form = ref({
  ownerNickname: '',
  restaurantName: '',
  restaurantAddress: '',
  menuType: 'text',
  menuContent: '',
  menuImageUrl: '',
  deadline: ''
})

const canSubmit = computed(() => {
  return form.value.ownerNickname && 
         (form.value.restaurantName || selectedRestaurant.value && selectedRestaurant.value !== 'custom') &&
         form.value.deadline
})

watch(() => form.value.menuContent, async (newVal) => {
  if (newVal && form.value.menuType === 'text') {
    try {
      parsedMenu.value = await menuAPI.parse(newVal)
    } catch (e) {
      console.error('解析菜单失败:', e)
    }
  } else {
    parsedMenu.value = []
  }
})

function onRestaurantChange() {
  if (selectedRestaurant.value === 'custom') {
    showCustomRestaurant.value = true
  } else {
    showCustomRestaurant.value = false
    form.value.restaurantName = selectedRestaurant.value
    const restaurant = restaurants.value.find(r => r.name === selectedRestaurant.value)
    if (restaurant) {
      form.value.restaurantAddress = restaurant.address || ''
    }
  }
}

function formatDateForInput(date) {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day}T${hours}:${minutes}`
}

function formatDateForISO(dateStr) {
  const date = new Date(dateStr)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day}T${hours}:${minutes}:${seconds}`
}

async function submit() {
  if (!canSubmit.value) return
  
  error.value = ''
  submitting.value = true
  
  try {
    const orderData = {
      ...form.value,
      deadline: formatDateForISO(form.value.deadline)
    }
    
    if (!showCustomRestaurant.value && selectedRestaurant.value) {
      const restaurant = restaurants.value.find(r => r.name === selectedRestaurant.value)
      if (restaurant) {
        orderData.restaurantName = restaurant.name
        orderData.restaurantAddress = restaurant.address || ''
      }
    }
    
    const order = await orderAPI.create(orderData)
    localStorage.setItem('lastNickname', form.value.ownerNickname)
    router.push(`/order/${order.id}`)
  } catch (e) {
    error.value = e.message
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  try {
    restaurants.value = await restaurantAPI.getAll()
  } catch (e) {
    console.error('加载餐厅失败:', e)
  }
  
  const lastNickname = localStorage.getItem('lastNickname')
  if (lastNickname) {
    form.value.ownerNickname = lastNickname
  }
  
  const now = new Date()
  now.setMinutes(now.getMinutes() + 30)
  form.value.deadline = formatDateForInput(now)
})
</script>
