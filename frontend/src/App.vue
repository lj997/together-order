<template>
  <div class="app">
    <header class="header">
      <router-link to="/" class="logo">午餐拼单</router-link>
      <nav class="nav">
        <router-link to="/" class="nav-item" :class="{ active: $route.name === 'Home' }">拼单列表</router-link>
        <router-link to="/create" class="nav-item" :class="{ active: $route.name === 'CreateOrder' }">发起拼单</router-link>
        <router-link to="/history" class="nav-item" :class="{ active: $route.name === 'OrderHistory' }">历史记录</router-link>
      </nav>
    </header>
    <main class="main">
      <router-view />
    </main>
  </div>
</template>

<script setup>
</script>
