<template>
  <div class="home">
    <div class="search-result" v-if="route.query.keyword">
      <span>搜索"{{ route.query.keyword }}"的结果</span>
      <el-button text @click="clearSearch">清除筛选</el-button>
    </div>

    <div class="category-tabs">
      <el-radio-group v-model="activeCategory" @change="handleCategoryChange">
        <el-radio-button label="">全部</el-radio-button>
        <el-radio-button label="BOOK">书籍</el-radio-button>
        <el-radio-button label="ELECTRONICS">电子产品</el-radio-button>
        <el-radio-button label="LIFESTYLE">生活用品</el-radio-button>
        <el-radio-button label="OTHER">其他</el-radio-button>
      </el-radio-group>
    </div>

    <el-skeleton :loading="goodsStore.loading" animated class="goods-skeleton">
      <template #template>
        <div class="goods-grid">
          <div v-for="n in 8" :key="n" class="skeleton-card">
            <el-skeleton-item variant="image" style="width:100%;height:200px" />
            <div style="padding:14px">
              <el-skeleton-item variant="text" style="width:80%;margin-bottom:8px" />
              <el-skeleton-item variant="text" style="width:40%;margin-bottom:10px" />
              <el-skeleton-item variant="text" style="width:60%" />
            </div>
          </div>
        </div>
      </template>
      <template #default>
        <div class="goods-grid" v-if="goodsStore.goodsList.length > 0">
          <GoodsCard
            v-for="item in goodsStore.goodsList"
            :key="item.id"
            :goods="item"
            @click="goToDetail(item)"
          />
        </div>
        <div v-else class="empty-state">
          <el-icon :size="48" color="#c0c4cc"><Box /></el-icon>
          <p>暂无商品</p>
        </div>
      </template>
    </el-skeleton>

    <div class="pagination-wrap" v-if="goodsStore.total > 0">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="goodsStore.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
        background
      />
    </div>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useGoodsStore } from '@/store/goods'
import GoodsCard from '@/components/GoodsCard.vue'

const route = useRoute()
const router = useRouter()
const goodsStore = useGoodsStore()

const activeCategory = ref('')
const currentPage = ref(1)
const pageSize = ref(10)

async function loadGoods() {
  const keyword = route.query.keyword || ''
  if (keyword) {
    await goodsStore.searchGoods(keyword, activeCategory.value, currentPage.value, pageSize.value)
  } else {
    await goodsStore.fetchGoodsList(currentPage.value, pageSize.value, activeCategory.value)
  }
}

onMounted(loadGoods)

watch(() => route.query, () => {
  currentPage.value = 1
  loadGoods()
})

function handleCategoryChange(val) {
  activeCategory.value = val
  currentPage.value = 1
  loadGoods()
}

function handleSizeChange(val) {
  pageSize.value = val
  currentPage.value = 1
  loadGoods()
}

function handlePageChange(val) {
  currentPage.value = val
  loadGoods()
}

function goToDetail(item) {
  router.push(`/goods/detail/${item.id}`)
}

function clearSearch() {
  router.push({ path: '/', query: {} })
}
</script>

<style scoped>
.home {
  padding-bottom: 40px;
}
.search-result {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
  font-size: 15px;
  color: #606266;
}
.category-tabs {
  margin-bottom: 24px;
}
.goods-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}
.goods-skeleton {
  min-height: 400px;
}
.skeleton-card {
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid #ebeef5;
}
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
  color: #909399;
}
.empty-state p {
  margin-top: 12px;
  font-size: 15px;
}
.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}
@media (max-width: 992px) {
  .goods-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
@media (max-width: 576px) {
  .goods-grid {
    grid-template-columns: 1fr;
  }
}
</style>
