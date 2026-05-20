<template>
  <div class="my-goods">
    <h2 class="page-title">我发布的商品</h2>

    <div v-if="loading" class="loading-wrap">
      <el-skeleton :rows="4" animated />
    </div>

    <template v-else-if="goodsList.length > 0">
      <div class="goods-list">
        <div v-for="item in goodsList" :key="item.id" class="goods-item">
          <GoodsCard :goods="item" @click="goToDetail(item)" />
          <div class="item-actions">
            <el-tag
              v-if="item.status === 'ON_SALE'"
              size="small"
              type="success"
            >在售</el-tag>
            <el-tag
              v-else-if="item.status === 'LOCKED'"
              size="small"
              type="warning"
            >已锁定</el-tag>
            <el-tag
              v-else-if="item.status === 'SOLD'"
              size="small"
              type="info"
            >已售出</el-tag>
            <el-tag
              v-else-if="item.status === 'DELISTED'"
              size="small"
              type="danger"
            >已下架</el-tag>

            <el-button
              v-if="item.status === 'ON_SALE'"
              size="small"
              @click="handleDelist(item)"
            >下架</el-button>
            <el-button
              v-if="item.status === 'ON_SALE'"
              size="small"
              type="danger"
              plain
              @click="handleDelete(item)"
            >删除</el-button>
          </div>
        </div>
      </div>

      <div class="pagination-wrap" v-if="total > 0">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
          background
        />
      </div>
    </template>

    <div v-else class="empty-state">
      <el-empty description="还没有发布任何商品">
        <el-button type="primary" @click="$router.push('/goods/publish')">去发布</el-button>
      </el-empty>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyGoods, deleteGoods, updateGoodsStatusAPI } from '@/api/goods'
import GoodsCard from '@/components/GoodsCard.vue'

const router = useRouter()

const goodsList = ref([])
const loading = ref(true)
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)

async function fetchGoods() {
  loading.value = true
  try {
    const res = await getMyGoods({ page: currentPage.value, size: pageSize.value })
    if (res.code === 200) {
      goodsList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch {
    goodsList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function handleSizeChange(val) {
  pageSize.value = val
  currentPage.value = 1
  fetchGoods()
}

function handlePageChange(val) {
  currentPage.value = val
  fetchGoods()
}

async function handleDelist(item) {
  try {
    const res = await updateGoodsStatusAPI(item.id, 'DELISTED')
    if (res.code === 200) {
      ElMessage.success('已下架')
      item.status = 'DELISTED'
    }
  } catch {
    ElMessage.error('下架失败')
  }
}

async function handleDelete(item) {
  try {
    await ElMessageBox.confirm('确定要删除该商品吗？', '提示', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
    const res = await deleteGoods(item.id)
    if (res.code === 200) {
      ElMessage.success('已删除')
      fetchGoods()
    }
  } catch {
    // cancelled or error
  }
}

function goToDetail(item) {
  router.push(`/goods/detail/${item.id}`)
}

onMounted(fetchGoods)
</script>

<style scoped>
.my-goods {
  max-width: 900px;
  margin: 0 auto;
  padding: 20px 0;
}
.page-title {
  font-size: 22px;
  font-weight: 600;
  margin: 0 0 24px;
}
.loading-wrap {
  padding: 40px;
}
.goods-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 20px;
}
.goods-item {
  position: relative;
}
.item-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 10px;
}
.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}
.empty-state {
  text-align: center;
  padding: 60px 0;
}
</style>
