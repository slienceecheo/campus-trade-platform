<template>
  <div class="notifications">
    <div class="page-header">
      <h2>消息中心</h2>
      <el-button type="primary" plain size="small" @click="handleMarkAllRead" :loading="markingAll">
        全部标为已读
      </el-button>
    </div>

    <div v-if="loading" class="loading-wrapper">
      <el-skeleton :rows="5" animated />
    </div>

    <template v-else-if="list.length === 0">
      <el-empty description="暂无消息" />
    </template>

    <template v-else>
      <div class="notification-list">
        <div
          v-for="item in list"
          :key="item.id"
          class="notification-item"
          :class="{ unread: !item.isRead }"
          @click="handleRead(item)"
        >
          <div class="notification-icon">
            <el-icon v-if="item.eventType === 'trade'" :size="22" color="#e6a23c"><ShoppingCart /></el-icon>
            <el-icon v-else-if="item.eventType === 'system'" :size="22" color="#f56c6c"><Warning /></el-icon>
            <el-icon v-else :size="22" color="#409eff"><Bell /></el-icon>
          </div>
          <div class="notification-content">
            <p class="notification-text">{{ item.content }}</p>
            <span class="notification-time">{{ formatTime(item.createTime) }}</span>
          </div>
          <div v-if="!item.isRead" class="unread-dot" />
        </div>
      </div>

      <div class="pagination-wrapper" v-if="total > size">
        <el-pagination
          v-model:current-page="current"
          :page-size="size"
          :total="total"
          layout="prev, pager, next"
          @current-change="fetchList"
        />
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getNotificationsAPI, markAsReadAPI, markAllAsReadAPI } from '@/api/notification'
import { ElMessage } from 'element-plus'
import { ShoppingCart, Warning, Bell } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'

dayjs.extend(relativeTime)
dayjs.locale('zh-cn')

const list = ref([])
const current = ref(1)
const size = ref(10)
const total = ref(0)
const loading = ref(false)
const markingAll = ref(false)

function formatTime(time) {
  const d = dayjs(time)
  const now = dayjs()
  const diff = now.diff(d, 'hour')
  if (diff < 24) {
    return d.fromNow()
  }
  if (diff < 24 * 7) {
    return d.format('dd HH:mm')
  }
  return d.format('YYYY-MM-DD HH:mm')
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getNotificationsAPI(current.value, size.value)
    list.value = res.data?.records ?? res.data ?? []
    total.value = res.data?.total ?? 0
  } catch {
    list.value = []
  } finally {
    loading.value = false
  }
}

async function handleRead(item) {
  if (item.isRead) return
  try {
    await markAsReadAPI(item.id)
    item.isRead = true
  } catch {
    // silent
  }
}

async function handleMarkAllRead() {
  markingAll.value = true
  try {
    await markAllAsReadAPI()
    ElMessage.success('已全部标为已读')
    await fetchList()
  } catch {
    // silent
  } finally {
    markingAll.value = false
  }
}

onMounted(fetchList)
</script>

<style scoped>
.notifications {
  padding: 20px 0;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.page-header h2 {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.loading-wrapper {
  padding: 40px 0;
}

.notification-list {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid #ebeef5;
}

.notification-item {
  display: flex;
  align-items: flex-start;
  padding: 16px 20px;
  cursor: pointer;
  transition: background 0.2s;
  border-bottom: 1px solid #f2f2f2;
  position: relative;
}

.notification-item:last-child {
  border-bottom: none;
}

.notification-item:hover {
  background: #f5f7fa;
}

.notification-item.unread {
  background: #ecf5ff;
}

.notification-item.unread:hover {
  background: #d9ecff;
}

.notification-icon {
  flex-shrink: 0;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: #f5f7fa;
  margin-right: 12px;
}

.notification-content {
  flex: 1;
  min-width: 0;
}

.notification-text {
  font-size: 14px;
  color: #303133;
  line-height: 1.6;
  margin-bottom: 4px;
  word-break: break-word;
}

.notification-item.unread .notification-text {
  font-weight: 600;
}

.notification-time {
  font-size: 12px;
  color: #909399;
}

.unread-dot {
  position: absolute;
  top: 20px;
  right: 20px;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #409eff;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
