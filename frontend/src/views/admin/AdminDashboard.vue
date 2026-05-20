<template>
  <div class="admin-layout">
    <el-container>
      <el-aside width="220px" class="admin-sidebar">
        <div class="sidebar-title">管理后台</div>
        <el-menu
          :default-active="activeMenu"
          router
          :collapse="false"
          class="sidebar-menu"
        >
          <el-menu-item index="/admin">
            <el-icon><DataBoard /></el-icon>
            <span>概览</span>
          </el-menu-item>
          <el-menu-item index="/admin/reports">
            <el-icon><WarningFilled /></el-icon>
            <span>举报管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/goods">
            <el-icon><Goods /></el-icon>
            <span>商品管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/users">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-main class="admin-main">
        <div class="welcome-section">
          <h3>欢迎回来，{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</h3>
          <p class="welcome-desc">在这里管理平台的内容和用户</p>
        </div>
        <div class="stats-grid">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-value">{{ stats.reports }}</div>
            <div class="stat-label">待处理举报</div>
          </el-card>
          <el-card shadow="hover" class="stat-card">
            <div class="stat-value">{{ stats.goods }}</div>
            <div class="stat-label">在售商品</div>
          </el-card>
          <el-card shadow="hover" class="stat-card">
            <div class="stat-value">{{ stats.users }}</div>
            <div class="stat-label">注册用户</div>
          </el-card>
          <el-card shadow="hover" class="stat-card">
            <div class="stat-value">{{ stats.orders }}</div>
            <div class="stat-label">总订单</div>
          </el-card>
        </div>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { DataBoard, WarningFilled, Goods, User } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '@/api/request'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)

const stats = ref({
  reports: 0,
  goods: 0,
  users: 0,
  orders: 0
})

async function fetchStats() {
  try {
    const res = await request.get('/admin/stats')
    if (res.code === 200) {
      stats.value.reports = res.data.pendingReports ?? 0
      stats.value.goods = res.data.onSaleGoods ?? 0
      stats.value.users = res.data.totalUsers ?? 0
      stats.value.orders = res.data.totalOrders ?? 0
    }
  } catch {
    // silent
  }
}

onMounted(() => {
  if (!userStore.isAdmin) {
    router.push('/')
    ElMessage.warning('无权限访问')
    return
  }
  fetchStats()
})
</script>

<style scoped>
.admin-layout {
  padding: 0;
  margin: -20px;
  min-height: calc(100vh - 100px);
}

.admin-sidebar {
  background: #fff;
  border-right: 1px solid #e4e7ed;
  min-height: calc(100vh - 100px);
}

.sidebar-title {
  height: 50px;
  display: flex;
  align-items: center;
  padding-left: 20px;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  border-bottom: 1px solid #ebeef5;
}

.sidebar-menu {
  border-right: none;
}

.sidebar-menu .el-menu-item.is-disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.admin-main {
  background: #f5f7fa;
  padding: 24px;
}

.welcome-section {
  margin-bottom: 24px;
}

.welcome-section h3 {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}

.welcome-desc {
  font-size: 14px;
  color: #909399;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.stat-card {
  text-align: center;
}

.stat-card :deep(.el-card__body) {
  padding: 24px 16px;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #409eff;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}
</style>
