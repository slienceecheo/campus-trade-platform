<template>
  <div class="admin-goods">
    <div class="page-header">
      <h3>商品管理</h3>
      <el-select v-model="filterStatus" placeholder="筛选状态" @change="fetchGoods" style="width:150px">
        <el-option label="全部" value="" />
        <el-option label="在售" value="ON_SALE" />
        <el-option label="待审核" value="PENDING_AUDIT" />
        <el-option label="已锁定" value="LOCKED" />
        <el-option label="已售出" value="SOLD" />
        <el-option label="已下架" value="DELISTED" />
      </el-select>
      <el-input v-model="searchKeyword" placeholder="搜索商品" style="width:200px;margin-left:12px" clearable @keyup.enter="fetchGoods" />
    </div>

    <el-table :data="goodsList" v-loading="loading" stripe style="width:100%">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
      <el-table-column prop="category" label="分类" width="100" />
      <el-table-column prop="price" label="价格" width="80">
        <template #default="{ row }">¥{{ row.price }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="sellerId" label="卖家ID" width="70" />
      <el-table-column prop="viewCount" label="浏览" width="60" />
      <el-table-column prop="createdAt" label="发布时间" width="160" />
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button v-if="row.status === 'PENDING_AUDIT'" size="small" type="success" @click="handleApprove(row)">审核通过</el-button>
          <el-button size="small" :disabled="row.status === 'DELISTED'" @click="handleDelist(row)">下架</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-wrap" v-if="total > 0">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        background
        @current-change="fetchGoods"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/api/request'

const goodsList = ref([])
const loading = ref(false)
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const filterStatus = ref('')
const searchKeyword = ref('')

function statusType(status) {
  const map = { ON_SALE: 'success', PENDING_AUDIT: 'warning', LOCKED: 'warning', SOLD: 'info', DELISTED: 'danger' }
  return map[status] || 'info'
}
function statusLabel(status) {
  const map = { ON_SALE: '在售', PENDING_AUDIT: '待审核', LOCKED: '已锁定', SOLD: '已售出', DELISTED: '已下架' }
  return map[status] || status
}

async function fetchGoods() {
  loading.value = true
  try {
    const params = { page: currentPage.value, size: pageSize.value }
    if (filterStatus.value) params.status = filterStatus.value
    if (searchKeyword.value) params.keyword = searchKeyword.value
    const res = await request.get('/admin/goods', { params })
    if (res.code === 200) {
      goodsList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

async function handleDelist(row) {
  try {
    const res = await request.put(`/admin/goods/${row.id}/status`, { status: 'DELISTED' })
    if (res.code === 200) {
      ElMessage.success('已下架')
      row.status = 'DELISTED'
    }
  } catch {
    ElMessage.error('操作失败')
  }
}

async function handleApprove(row) {
  try {
    const res = await request.put(`/admin/goods/${row.id}/status`, { status: 'ON_SALE' })
    if (res.code === 200) {
      ElMessage.success('审核通过，已上架')
      row.status = 'ON_SALE'
    }
  } catch {
    ElMessage.error('操作失败')
  }
}

onMounted(fetchGoods)
</script>

<style scoped>
.admin-goods { padding: 0; }
.page-header { display:flex; align-items:center; margin-bottom:20px; }
.page-header h3 { margin:0 20px 0 0; font-size:18px; }
.pagination-wrap { margin-top:20px; display:flex; justify-content:center; }
</style>
