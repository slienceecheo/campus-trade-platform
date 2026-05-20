<template>
  <div class="goods-detail">
    <div class="back-link">
      <el-button text @click="$router.push('/')">
        <el-icon><ArrowLeft /></el-icon>返回首页
      </el-button>
    </div>

    <div v-if="loading" class="loading-wrap">
      <el-skeleton :rows="6" animated />
    </div>

    <template v-else-if="goods">
      <div class="detail-card">
        <div class="detail-left">
          <el-carousel height="400px" indicator-position="outside" arrow="always">
            <el-carousel-item v-for="(img, idx) in imageList" :key="idx">
              <el-image :src="img" fit="contain" class="detail-image" />
            </el-carousel-item>
            <el-empty v-if="imageList.length === 0" description="暂无图片" />
          </el-carousel>
        </div>

        <div class="detail-right">
          <h2 class="goods-title">{{ goods.title }}</h2>
          <div class="goods-price">¥{{ goods.price }}</div>
          <div class="goods-status">
            <el-tag v-if="goods.status === 'ON_SALE'" type="success">在售</el-tag>
            <el-tag v-else-if="goods.status === 'LOCKED'" type="warning">已锁定</el-tag>
            <el-tag v-else-if="goods.status === 'SOLD'" type="info">已售出</el-tag>
            <el-tag v-else-if="goods.status === 'DELISTED'" type="danger">已下架</el-tag>
          </div>
          <div class="goods-meta">
            <el-tag size="small">{{ goods.category }}</el-tag>
            <el-tag size="small" type="warning">{{ goods.condition }}</el-tag>
            <span class="view-count"><el-icon><View /></el-icon> {{ goods.viewCount || 0 }}</span>
          </div>

          <el-divider />

          <div class="seller-info">
            <div class="seller-card">
              <el-avatar :size="40" :src="seller.avatar" />
              <div class="seller-detail">
                <span class="seller-name">{{ seller.username }}</span>
                <span class="seller-credit">信用分: {{ seller.creditScore ?? '暂无' }}</span>
              </div>
            </div>
            <div class="publish-time">发布于 {{ publishedTime }}</div>
          </div>
        </div>
      </div>

      <div class="detail-section">
        <h3>商品描述</h3>
        <p class="goods-description">{{ goods.description }}</p>
      </div>

      <div class="detail-actions">
        <el-button
          v-if="goods.status === 'ON_SALE' && !isOwner && userStore.isLoggedIn"
          type="primary"
          size="large"
          @click="handleBuy"
        >我想要</el-button>
        <el-button
          v-else-if="goods.status === 'LOCKED'"
          size="large"
          disabled
        >已被锁定</el-button>
        <el-button
          v-else-if="goods.status === 'SOLD'"
          size="large"
          disabled
        >已售出</el-button>

        <el-button v-if="isOwner && goods.status === 'ON_SALE'" @click="handleDelist">下架</el-button>
        <el-button v-if="isOwner && goods.status === 'DELISTED'" @click="handlePutOnSale">上架</el-button>

        <el-button text @click="reportDialogVisible = true">举报</el-button>
      </div>
    </template>

    <div v-else class="empty-state">
      <el-empty description="商品不存在或已删除" />
    </div>

    <el-dialog v-model="reportDialogVisible" title="举报商品" width="500px">
      <el-form :model="reportForm" label-width="80px">
        <el-form-item label="举报类型">
          <el-select v-model="reportForm.type" placeholder="请选择举报类型">
            <el-option label="违禁品" value="PROHIBITED" />
            <el-option label="虚假信息" value="FAKE" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="举报描述">
          <el-input
            v-model="reportForm.description"
            type="textarea"
            :rows="4"
            placeholder="请描述举报原因..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reportDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleReport" :loading="reporting">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { getGoodsDetail, updateGoodsStatusAPI } from '@/api/goods'
import { createOrderAPI } from '@/api/order'
import { submitReportAPI } from '@/api/report'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const goods = ref(null)
const loading = ref(true)
const seller = ref({})
const reportDialogVisible = ref(false)
const reporting = ref(false)
const reportForm = ref({ type: '', description: '' })

const goodsId = route.params.id

const imageList = computed(() => {
  if (!goods.value?.images) return []
  try {
    const parsed = typeof goods.value.images === 'string' ? JSON.parse(goods.value.images) : goods.value.images
    return Array.isArray(parsed) ? parsed : []
  } catch {
    return []
  }
})

const isOwner = computed(() => {
  if (!userStore.userInfo || !seller.value) return false
  return userStore.userInfo.id === seller.value.id
})

const publishedTime = computed(() => {
  if (!goods.value?.createdAt) return ''
  return dayjs(goods.value.createdAt).format('YYYY-MM-DD HH:mm')
})

async function fetchDetail() {
  loading.value = true
  try {
    const res = await getGoodsDetail(goodsId)
    if (res.code === 200) {
      goods.value = res.data
      seller.value = {
        id: res.data.sellerId,
        username: res.data.sellerUsername,
        avatar: res.data.sellerAvatar,
        creditScore: res.data.sellerCreditScore
      }
    }
  } catch {
    goods.value = null
  } finally {
    loading.value = false
  }
}

async function handleBuy() {
  try {
    const res = await createOrderAPI(goodsId)
    if (res.code === 200) {
      await ElMessageBox.alert(
        `请联系卖家: ${seller.value.username}（ID: ${seller.value.id}）`,
        '购买成功',
        { confirmButtonText: '知道了' }
      )
    }
  } catch {
    ElMessage.error('操作失败')
  }
}

async function handleDelist() {
  try {
    const res = await updateGoodsStatusAPI(goodsId, 'DELISTED')
    if (res.code === 200) {
      ElMessage.success('已下架')
      goods.value.status = 'DELISTED'
    }
  } catch {
    ElMessage.error('操作失败')
  }
}

async function handlePutOnSale() {
  try {
    const res = await updateGoodsStatusAPI(goodsId, 'ON_SALE')
    if (res.code === 200) {
      ElMessage.success('已上架')
      goods.value.status = 'ON_SALE'
    }
  } catch {
    ElMessage.error('操作失败')
  }
}

async function handleReport() {
  if (!reportForm.value.type || !reportForm.value.description) {
    ElMessage.warning('请填写完整举报信息')
    return
  }
  reporting.value = true
  try {
    const res = await submitReportAPI({
      goodsId: goods.value.id,
      type: reportForm.value.type,
      description: reportForm.value.description
    })
    if (res.code === 200) {
      ElMessage.success('举报已提交')
      reportDialogVisible.value = false
      reportForm.value = { type: '', description: '' }
    }
  } catch {
    ElMessage.error('提交失败')
  } finally {
    reporting.value = false
  }
}

onMounted(fetchDetail)
</script>

<style scoped>
.goods-detail {
  max-width: 900px;
  margin: 0 auto;
  padding: 20px 0;
}
.back-link {
  margin-bottom: 16px;
}
.loading-wrap {
  padding: 40px;
}
.detail-card {
  background: #fff;
  border-radius: 12px;
  display: flex;
  gap: 32px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  border: 1px solid #ebeef5;
}
.detail-left {
  flex: 1;
  min-width: 0;
}
.detail-image {
  width: 100%;
  height: 100%;
}
.detail-right {
  flex: 1;
  min-width: 0;
}
.goods-title {
  font-size: 22px;
  font-weight: 600;
  margin: 0 0 12px;
  line-height: 1.4;
}
.goods-price {
  font-size: 28px;
  font-weight: 700;
  color: #e6a23c;
  margin-bottom: 12px;
}
.goods-status {
  margin-bottom: 12px;
}
.goods-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}
.view-count {
  font-size: 13px;
  color: #909399;
  display: flex;
  align-items: center;
  gap: 4px;
}
.seller-info {
  margin-top: 8px;
}
.seller-card {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}
.seller-detail {
  display: flex;
  flex-direction: column;
}
.seller-name {
  font-weight: 500;
  font-size: 15px;
}
.seller-credit {
  font-size: 12px;
  color: #909399;
}
.publish-time {
  font-size: 13px;
  color: #909399;
}
.detail-section {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  margin-top: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  border: 1px solid #ebeef5;
}
.detail-section h3 {
  margin: 0 0 12px;
  font-size: 16px;
  font-weight: 600;
}
.goods-description {
  font-size: 14px;
  line-height: 1.8;
  color: #303133;
  white-space: pre-wrap;
}
.detail-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 20px;
}
.empty-state {
  text-align: center;
  padding: 60px 0;
}
</style>
