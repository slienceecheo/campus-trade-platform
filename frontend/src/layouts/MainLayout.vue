<template>
  <el-container class="layout-container">
    <el-header class="layout-header">
      <div class="header-inner">
        <div class="header-left">
          <router-link to="/" class="logo">校园二手</router-link>
          <el-input
            v-model="searchKeyword"
            class="search-input"
            placeholder="搜索商品..."
            :prefix-icon="Search"
            clearable
            @keyup.enter="handleSearch"
          />
        </div>
        <div class="header-right">
          <el-menu mode="horizontal" :ellipsis="false" router class="nav-menu">
            <el-menu-item index="/">首页</el-menu-item>
            <el-menu-item index="/goods/publish" v-if="userStore.isLoggedIn">发布</el-menu-item>
            <el-menu-item index="/goods/my" v-if="userStore.isLoggedIn">我的商品</el-menu-item>
            <el-menu-item index="/orders" v-if="userStore.isLoggedIn">订单</el-menu-item>
          </el-menu>
          <div class="header-actions">
            <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="notification-badge">
              <el-icon :size="20" @click="$router.push('/notifications')" style="cursor:pointer">
                <Bell />
              </el-icon>
            </el-badge>
            <template v-if="userStore.isLoggedIn">
              <el-dropdown trigger="click" @command="handleUserCommand">
                <span class="user-dropdown">
                  <el-avatar :size="32" :src="userStore.userInfo?.avatar" />
                  <span class="username">{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</span>
                  <el-icon><ArrowDown /></el-icon>
                </span>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                    <el-dropdown-item command="evaluations">我的评价</el-dropdown-item>
                    <el-dropdown-item v-if="userStore.isAdmin" divided command="admin">管理后台</el-dropdown-item>
                    <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </template>
            <template v-else>
              <el-button type="primary" size="small" @click="$router.push('/login')">登录</el-button>
              <el-button size="small" @click="$router.push('/register')">注册</el-button>
            </template>
          </div>
        </div>
      </div>
    </el-header>
    <el-main class="layout-main">
      <router-view />
    </el-main>
    <el-footer class="layout-footer">
      <p>&copy; {{ new Date().getFullYear() }} 校园二手交易平台 - All Rights Reserved</p>
    </el-footer>
  </el-container>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getUnreadCountAPI } from '@/api/notification'
import { Search, Bell, ArrowDown } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const searchKeyword = ref('')
const unreadCount = ref(0)
let pollingTimer = null

async function fetchUnreadCount() {
  if (!userStore.isLoggedIn) {
    unreadCount.value = 0
    return
  }
  try {
    const res = await getUnreadCountAPI()
    unreadCount.value = res.data?.count ?? 0
  } catch {
    unreadCount.value = 0
  }
}

onMounted(() => {
  fetchUnreadCount()
  pollingTimer = setInterval(fetchUnreadCount, 30000)
})

onUnmounted(() => {
  if (pollingTimer) {
    clearInterval(pollingTimer)
    pollingTimer = null
  }
})

function handleSearch() {
  if (searchKeyword.value.trim()) {
    router.push({ path: '/', query: { keyword: searchKeyword.value.trim() } })
  }
}

function handleUserCommand(command) {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'evaluations':
      router.push('/profile/evaluations')
      break
    case 'admin':
      router.push('/admin')
      break
    case 'logout':
      userStore.logout()
      break
  }
}
</script>

<style scoped>
.layout-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.layout-header {
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  box-shadow: 0 1px 4px rgba(0,0,0,0.08);
  padding: 0;
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 60px;
  padding: 0 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.logo {
  font-size: 22px;
  font-weight: 700;
  color: #409eff;
  text-decoration: none;
  white-space: nowrap;
}

.search-input {
  width: 300px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.nav-menu {
  border-bottom: none !important;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.notification-badge {
  display: flex;
  align-items: center;
}

.user-dropdown {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.username {
  font-size: 14px;
  color: #303133;
}

.layout-main {
  flex: 1;
  max-width: 1200px;
  width: 100%;
  margin: 20px auto;
  padding: 0 20px;
  box-sizing: border-box;
}

.layout-footer {
  text-align: center;
  color: #909399;
  font-size: 13px;
  border-top: 1px solid #e4e7ed;
  background: #fff;
  padding: 16px 0;
}

@media (max-width: 768px) {
  .search-input {
    width: 160px;
  }
  .nav-menu {
    display: none;
  }
  .header-inner {
    padding: 0 12px;
  }
}
</style>
