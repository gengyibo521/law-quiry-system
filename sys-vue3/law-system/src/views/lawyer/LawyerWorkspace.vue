<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router' // 引入路由

const router = useRouter()
const route = useRoute()

// 👇 根据当前路由激活菜单
const activeMenu = computed(() => {
  const path = route.path
  if (path === '/lawyer') return 'home'
  if (path === '/lawyer/edit') return 'edit'
  if (path === '/lawyer/experience') return 'experience'
  if (path === '/lawyer/chat') return 'chat'
  if (path === '/lawyer/DelLawyer') return 'logout'
  return 'home'
})

const menuItems = [
  { key: 'home', label: '主页信息', icon: '🏠', path: '/lawyer' },
  { key: 'edit', label: '修改信息', icon: '✏️', path: '/lawyer/edit' },
  { key: 'experience', label: '发布经验', icon: '📝', path: '/lawyer/experience' },
  { key: 'chat', label: '构建专属智能助手', icon: '💬', path: '/lawyer/chat' },
  { key: 'logout', label: '注销', icon: '🚪', path: '/lawyer/DelLawyer' },
]

// 点击菜单 => 跳转路由
const handleMenuClick = (item) => {
  router.push(item.path)
}

// 当前标题不变
const currentPageTitle = computed(() => {
  const item = menuItems.find((i) => i.key === activeMenu.value)
  return item ? item.label : ''
})
</script>

<template>
  <div class="lawyer-container">
    <aside class="sidebar">
      <div class="sidebar-header">
        <h3>律师工作台</h3>
      </div>

      <nav class="sidebar-nav">
        <ul>
          <li
            v-for="item in menuItems"
            :key="item.key"
            :class="{ active: activeMenu === item.key }"
            @click="handleMenuClick(item)"
          >
            <span class="icon">{{ item.icon }}</span>
            <span class="label">{{ item.label }}</span>
          </li>
        </ul>
      </nav>
    </aside>

    <main class="main-content">
      <header class="content-header">
        <h2>{{ currentPageTitle }}</h2>
      </header>

      <div class="content-body">
        <!-- 路由展示区域（替换原来的 component） -->
        <RouterView />
      </div>
    </main>
  </div>
</template>

<style scoped>
.lawyer-container {
  display: flex;
  min-height: 100vh;
  background: #f0f2f5;
}

.sidebar {
  width: 240px;
  background: #001529;
  color: #fff;
  flex-shrink: 0;
}

.sidebar-header {
  padding: 24px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.sidebar-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
}

.sidebar-nav {
  padding: 20px 0;
}

.sidebar-nav ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.sidebar-nav li {
  display: flex;
  align-items: center;
  padding: 16px 24px;
  cursor: pointer;
  transition: all 0.3s;
  color: rgba(255, 255, 255, 0.65);
}

.sidebar-nav li:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.sidebar-nav li.active {
  background: #1890ff;
  color: #fff;
}

.icon {
  font-size: 20px;
  margin-right: 12px;
}

.label {
  font-size: 14px;
}

.main-content {
  flex: 1;
  overflow: auto;
}

.content-header {
  background: #fff;
  padding: 20px 24px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.content-header h2 {
  margin: 0;
  font-size: 20px;
  color: #333;
}

.content-body {
  padding: 24px;
}

.placeholder {
  background: #fff;
  border-radius: 8px;
  padding: 60px;
  text-align: center;
  color: #999;
  font-size: 16px;
}

.placeholder p {
  margin: 0;
}
</style>
