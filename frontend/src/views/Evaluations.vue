<template>
  <div class="evaluations-page">
    <h2>我的评价</h2>

    <div class="rating-summary" v-if="receivedEvals.length > 0">
      <span class="avg-score">平均评分: {{ avgRating.toFixed(1) }}</span>
      <span class="total-count">共 {{ receivedEvals.length }} 条评价</span>
    </div>

    <el-tabs v-model="activeEvalTab">
      <el-tab-pane label="收到的评价" name="received">
        <div v-if="receivedEvals.length === 0" class="empty-state">
          <el-empty description="暂无收到的评价" />
        </div>
        <div v-else class="eval-list">
          <el-card
            v-for="item in receivedEvals"
            :key="item.id"
            class="eval-card"
            shadow="hover"
          >
            <div class="eval-header">
              <span class="eval-user">{{ item.reviewerUsername }}</span>
              <el-rate
                v-model="item.starRating"
                :max="3"
                disabled
                class="eval-rate"
              />
              <span class="eval-time">{{ formatTime(item.createdAt) }}</span>
            </div>
            <p class="eval-content" v-if="item.content">{{ item.content }}</p>
            <p class="eval-content empty-content" v-else>（无文字评价）</p>
          </el-card>
        </div>
      </el-tab-pane>
      <el-tab-pane label="发出的评价" name="sent">
        <div v-if="sentEvals.length === 0" class="empty-state">
          <el-empty description="暂无发出的评价" />
        </div>
        <div v-else class="eval-list">
          <el-card
            v-for="item in sentEvals"
            :key="item.id"
            class="eval-card"
            shadow="hover"
          >
            <div class="eval-header">
              <span class="eval-user">{{ item.revieweeName || '用户' }}</span>
              <el-rate
                v-model="item.starRating"
                :max="3"
                disabled
                class="eval-rate"
              />
              <span class="eval-time">{{ formatTime(item.createdAt) }}</span>
            </div>
            <p class="eval-content" v-if="item.content">{{ item.content }}</p>
            <p class="eval-content empty-content" v-else>（无文字评价）</p>
          </el-card>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import { getMyEvaluationsAPI, getOrderEvaluationAPI } from '@/api/evaluation'
import { getMyOrdersAPI } from '@/api/order'

const userStore = useUserStore()

const activeEvalTab = ref('received')
const receivedEvals = ref([])
const sentEvals = ref([])

const avgRating = computed(() => {
  const evals = receivedEvals.value
  if (evals.length === 0) return 0
  const total = evals.reduce((sum, e) => sum + e.starRating, 0)
  return total / evals.length
})

function formatTime(time) {
  if (!time) return ''
  return time.replace('T', ' ').substring(0, 16)
}

function ratingToStars(rating) {
  const map = { GOOD: 3, NEUTRAL: 2, BAD: 1 }
  return map[rating] || 0
}

async function loadReceivedEvaluations() {
  try {
    const res = await getMyEvaluationsAPI()
    receivedEvals.value = (res.data || []).map(e => ({
      ...e,
      starRating: ratingToStars(e.rating)
    }))
  } catch {
    receivedEvals.value = []
  }
}

async function loadSentEvaluations() {
  sentEvals.value = []
  try {
    const [buyerRes, sellerRes] = await Promise.all([
      getMyOrdersAPI('BUYER', 1, 100),
      getMyOrdersAPI('SELLER', 1, 100)
    ])
    const allOrders = [
      ...(buyerRes.data?.records || []),
      ...(sellerRes.data?.records || [])
    ]
    const confirmedOrders = allOrders.filter(r => r.order.status === 'CONFIRMED')
    if (confirmedOrders.length === 0) return

    const results = await Promise.allSettled(
      confirmedOrders.map(r => getOrderEvaluationAPI(r.order.id))
    )
    results.forEach((result, idx) => {
      if (result.status === 'fulfilled') {
        const evals = result.value.data || []
        const myEval = evals.find(e => e.reviewerId === userStore.userInfo?.id)
        if (myEval) {
          const order = confirmedOrders[idx]
          sentEvals.value.push({
            ...myEval,
            starRating: ratingToStars(myEval.rating),
            revieweeName: order.otherUser?.username
          })
        }
      }
    })
  } catch {
    // silently handle
  }
}

async function loadEvaluations() {
  await Promise.all([loadReceivedEvaluations(), loadSentEvaluations()])
}

onMounted(loadEvaluations)
</script>

<style scoped>
.evaluations-page {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px 0;
}
.rating-summary {
  display: flex;
  gap: 20px;
  align-items: center;
  margin-bottom: 20px;
  padding: 16px 20px;
  background: #f5f7fa;
  border-radius: 8px;
}
.avg-score {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}
.total-count {
  font-size: 14px;
  color: #909399;
}
.eval-card {
  margin-bottom: 12px;
}
.eval-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}
.eval-user {
  font-weight: bold;
  color: #303133;
}
.eval-time {
  color: #909399;
  font-size: 12px;
  margin-left: auto;
}
.eval-content {
  margin: 0;
  color: #606266;
  font-size: 14px;
  line-height: 1.6;
}
.empty-content {
  color: #c0c4cc;
  font-style: italic;
}
.empty-state {
  padding: 60px 0;
}
</style>
