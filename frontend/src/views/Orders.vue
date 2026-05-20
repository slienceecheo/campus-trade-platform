<template>
  <div class="orders-page">
    <el-tabs v-model="activeRole" @tab-change="handleTabChange">
      <el-tab-pane label="我购买的" name="BUYER" />
      <el-tab-pane label="我卖出的" name="SELLER" />
    </el-tabs>

    <div v-loading="loading" class="loading-wrap">
      <template v-if="!loading">
        <div v-if="orderList.length === 0" class="empty-state">
          <el-empty description="暂无订单" />
        </div>
        <div v-else class="order-list">
          <el-card
            v-for="item in orderList"
            :key="item.order.id"
            class="order-card"
            shadow="hover"
          >
            <div class="order-header">
              <span class="order-time">{{ formatTime(item.order.createdAt) }}</span>
              <el-tag :type="statusTagType(item.order.status)" size="small">
                {{ statusLabel(item.order.status) }}
              </el-tag>
            </div>
            <div class="order-body">
              <el-image
                class="goods-thumb"
                :src="getThumbnail(item.goods)"
                fit="cover"
                @click="goToGoodsDetail(item.order.goodsId)"
              />
              <div class="order-info">
                <h4 class="goods-title" @click="goToGoodsDetail(item.order.goodsId)">
                  {{ item.goods?.title }}
                </h4>
                <p class="goods-price">¥{{ item.goods?.price }}</p>
                <p class="other-party">{{ otherPartyLabel }}: {{ item.otherUser?.username }}</p>
              </div>
            </div>
            <div class="order-actions">
              <el-button
                v-if="showConfirmBtn(item)"
                type="success"
                size="small"
                @click="handleConfirm(item)"
              >
                确认售出
              </el-button>
              <el-button
                v-if="showCancelBtn(item)"
                :type="activeRole === 'BUYER' ? 'danger' : 'danger'"
                :plain="activeRole === 'BUYER'"
                size="small"
                @click="handleCancel(item)"
              >
                {{ activeRole === 'BUYER' ? '取消交易' : '取消' }}
              </el-button>
              <el-button
                v-if="showEvaluateBtn(item)"
                type="primary"
                size="small"
                @click="openEvaluationDialog(item)"
              >
                去评价
              </el-button>
              <p v-if="item.evaluated && item.evaluation" class="evaluation-text">
                评价: {{ item.evaluation.content }}
              </p>
            </div>
          </el-card>
        </div>
        <div v-if="total > 0" class="pagination-wrap">
          <el-pagination
            v-model:current-page="currentPage"
            :page-size="pageSize"
            :total="total"
            layout="prev, pager, next"
            background
            @current-change="loadOrders"
          />
        </div>
      </template>
    </div>

    <el-dialog v-model="evalDialogVisible" title="交易评价" width="500px">
      <el-form :model="evalForm" label-position="top">
        <el-form-item label="评分" required>
          <el-rate v-model="evalForm.rating" :max="3" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input
            v-model="evalForm.content"
            type="textarea"
            :rows="4"
            placeholder="请输入评价内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="evalDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="evalSubmitting" @click="submitEvaluation">
          提交
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyOrdersAPI, confirmOrderAPI, cancelOrderAPI } from '@/api/order'
import { submitEvaluationAPI, getOrderEvaluationAPI } from '@/api/evaluation'

const router = useRouter()
const userStore = useUserStore()

const activeRole = ref('BUYER')
const orderList = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const evalDialogVisible = ref(false)
const evalSubmitting = ref(false)
const evalForm = ref({ rating: 0, content: '' })
const currentOrderId = ref(null)

const otherPartyLabel = computed(() =>
  activeRole.value === 'BUYER' ? '卖家' : '买家'
)

function formatTime(time) {
  if (!time) return ''
  return time.replace('T', ' ').substring(0, 16)
}

function statusTagType(status) {
  const map = { PENDING: 'warning', CONFIRMED: 'success', CANCELLED: 'info' }
  return map[status] || 'info'
}

function statusLabel(status) {
  const map = { PENDING: '待确认', CONFIRMED: '已完成', CANCELLED: '已取消' }
  return map[status] || status
}

function showConfirmBtn(item) {
  return item.order.status === 'PENDING' && activeRole.value === 'SELLER'
}

function showCancelBtn(item) {
  return item.order.status === 'PENDING'
}

function showEvaluateBtn(item) {
  return item.order.status === 'CONFIRMED' && !item.evaluated
}

function goToGoodsDetail(id) {
  router.push(`/goods/detail/${id}`)
}

function getThumbnail(goods) {
  if (!goods?.images) return ''
  try {
    const parsed = typeof goods.images === 'string' ? JSON.parse(goods.images) : goods.images
    return Array.isArray(parsed) && parsed.length > 0 ? parsed[0] : ''
  } catch {
    return ''
  }
}

async function checkEvaluations(records) {
  const confirmed = records.filter(r => r.order.status === 'CONFIRMED')
  if (confirmed.length === 0) return
  const results = await Promise.allSettled(
    confirmed.map(r => getOrderEvaluationAPI(r.order.id))
  )
  results.forEach((result, idx) => {
    if (result.status === 'fulfilled') {
      const evals = result.value.data || []
      const userEval = evals.find(e => e.reviewerId === userStore.userInfo?.id)
      if (userEval) {
        confirmed[idx].evaluation = userEval
        confirmed[idx].evaluated = true
      }
    }
  })
}

async function loadOrders() {
  loading.value = true
  try {
    const res = await getMyOrdersAPI(activeRole.value, currentPage.value, pageSize.value)
    const records = res.data?.records || []
    orderList.value = records
    total.value = res.data?.total || 0
    await checkEvaluations(records)
  } catch {
    orderList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function handleTabChange() {
  currentPage.value = 1
  loadOrders()
}

async function handleConfirm(item) {
  try {
    await ElMessageBox.confirm('确认已线下完成交易？', '确认交易', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await confirmOrderAPI(item.order.id)
    ElMessage.success('交易已确认完成')
    loadOrders()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('操作失败')
  }
}

async function handleCancel(item) {
  try {
    await ElMessageBox.confirm('确定取消交易？', '取消交易', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cancelOrderAPI(item.order.id)
    ElMessage.success('交易已取消')
    loadOrders()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('操作失败')
  }
}

function openEvaluationDialog(item) {
  currentOrderId.value = item.order.id
  evalForm.value = { rating: 0, content: '' }
  evalDialogVisible.value = true
}

async function submitEvaluation() {
  const ratingMap = { 1: 'BAD', 2: 'NEUTRAL', 3: 'GOOD' }
  if (!evalForm.value.rating) {
    ElMessage.warning('请选择评分')
    return
  }
  evalSubmitting.value = true
  try {
    await submitEvaluationAPI({
      orderId: currentOrderId.value,
      rating: ratingMap[evalForm.value.rating],
      content: evalForm.value.content
    })
    ElMessage.success('评价提交成功')
    evalDialogVisible.value = false
    loadOrders()
  } catch {
    // handled by interceptor
  } finally {
    evalSubmitting.value = false
  }
}

onMounted(loadOrders)
</script>

<style scoped>
.orders-page {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px 0;
}
.loading-wrap {
  min-height: 200px;
}
.order-card {
  margin-bottom: 16px;
}
.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}
.order-time {
  color: #909399;
  font-size: 13px;
}
.order-body {
  display: flex;
  gap: 16px;
}
.goods-thumb {
  width: 100px;
  height: 100px;
  border-radius: 4px;
  cursor: pointer;
  flex-shrink: 0;
}
.order-info {
  flex: 1;
  min-width: 0;
}
.goods-title {
  margin: 0 0 8px;
  cursor: pointer;
  font-size: 16px;
}
.goods-title:hover {
  color: #409eff;
}
.goods-price {
  color: #f56c6c;
  font-size: 18px;
  font-weight: bold;
  margin: 0 0 4px;
}
.other-party {
  color: #606266;
  font-size: 13px;
  margin: 0;
}
.order-actions {
  margin-top: 12px;
  display: flex;
  gap: 8px;
  align-items: center;
  flex-wrap: wrap;
}
.evaluation-text {
  color: #909399;
  font-size: 13px;
  margin: 0;
}
.empty-state {
  padding: 60px 0;
}
.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
