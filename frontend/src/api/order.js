const API_BASE = '/api'

async function fetchAPI(url, options = {}) {
  const headers = { ...options.headers }
  
  if (options.body) {
    headers['Content-Type'] = 'application/json'
  }
  
  const response = await fetch(`${API_BASE}${url}`, {
    headers,
    ...options
  })
  
  if (!response.ok) {
    const error = await response.json().catch(() => ({}))
    throw new Error(error.error || '请求失败')
  }
  
  return response.json()
}

export const restaurantAPI = {
  getAll: () => fetchAPI('/restaurants'),
  add: (data) => fetchAPI('/restaurants', {
    method: 'POST',
    body: JSON.stringify(data)
  })
}

export const orderAPI = {
  getActive: () => fetchAPI('/orders/active'),
  getHistory: () => fetchAPI('/orders/history'),
  getById: (id) => fetchAPI(`/orders/${id}`),
  getSummary: (id) => fetchAPI(`/orders/${id}/summary`),
  create: (data) => fetchAPI('/orders', {
    method: 'POST',
    body: JSON.stringify(data)
  }),
  join: (id, nickname) => fetchAPI(`/orders/${id}/join`, {
    method: 'POST',
    body: JSON.stringify({ nickname })
  }),
  close: (id, ownerNickname) => fetchAPI(`/orders/${id}/close?ownerNickname=${encodeURIComponent(ownerNickname)}`, {
    method: 'POST'
  })
}

export const itemAPI = {
  getByOrder: (orderId) => fetchAPI(`/orders/${orderId}/items`),
  add: (orderId, data) => fetchAPI(`/orders/${orderId}/items`, {
    method: 'POST',
    body: JSON.stringify(data)
  }),
  remove: (orderId, itemId, nickname) => fetchAPI(`/orders/${orderId}/items/${itemId}?nickname=${encodeURIComponent(nickname)}`, {
    method: 'DELETE'
  }),
  updateQuantity: (orderId, itemId, quantity, nickname) => fetchAPI(
    `/orders/${orderId}/items/${itemId}/quantity?quantity=${quantity}&nickname=${encodeURIComponent(nickname)}`, {
    method: 'PUT'
  })
}

export const menuAPI = {
  parse: (text) => fetchAPI('/menu/parse', {
    method: 'POST',
    body: JSON.stringify({ text })
  })
}
