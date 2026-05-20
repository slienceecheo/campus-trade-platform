<template>
  <div class="report-manage">
    <div class="page-header">
      <h2>举报管理</h2>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-radio-group v-model="filterStatus" @change="handleFilterChange">
        <el-radio-button value="">全部</el-radio-button>
        <el-radio-button value="pending">待处理</el-radio-button>
        <el-radio-button value="approved">已通过</el-radio-button>
        <el-radio-button value="rejected">已驳回</el-radio-button>
      </el-radio-group>
    </el-card>

    <el-card shadow="never" class="table-card" v-loading="loading">
      <template v-if="list.length === 0">
        <el-empty description="暂无举报记录" />
      </template>
      <template v-else>
        <el-table :data="list" stripe @row-click="showDetail">
          <el-table-column prop="reporterName" label="举报人" width="120" show-overflow-tooltip />
          <el-table-column prop="goodsTitle" label="商品标题" min-width="140" show-overflow-tooltip />
          <el-table-column prop="type" label="举报类型" width="120">
            <template #default="{ row }">
              <el-tag :type="typeTagType(row.type)" size="small">
                {{ typeLabel(row.type) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="description" label="举报描述" min-width="160" show-overflow-tooltip />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.status === 'PENDING'" type="warning" size="small">待处理</el-tag>
              <el-tag v-else-if="row.status === 'APPROVED'" type="success" size="small">已通过</el-tag>
              <el-tag v-else type="info" size="small">已驳回</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="举报时间" width="170">
            <template #default="{ row }">
              {{ formatTime(row.createTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button size="small" type="primary" link @click.stop="showDetail(row)">处理</el-button>
            </template>
          </el-table-column>
        </el-table>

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
    </el-card>

    <el-dialog v-model="dialogVisible" title="举报详情" width="600px" :close-on-click-modal="false">
      <template v-if="detail">
        <div class="detail-grid">
          <div class="detail-row">
            <span class="detail-label">举报人：</span>
            <span>{{ detail.reporterName }}</span>
          </div>
          <div class="detail-row">
            <span class="detail-label">商品标题：</span>
            <span>{{ detail.goodsTitle }}</span>
          </div>
          <div class="detail-row">
            <span class="detail-label">举报类型：</span>
            <el-tag :type="typeTagType(detail.type)" size="small">{{ typeLabel(detail.type) }}</el-tag>
          </div>
          <div class="detail-row">
            <span class="detail-label">举报描述：</span>
            <p class="detail-desc">{{ detail.description }}</p>
          </div>
          <div class="detail-row" v-if="detail.evidence">
            <span class="detail-label">证据：</span>
            <span>{{ detail.evidence }}</span>
          </div>
          <div class="detail-row" v-if="detail.goodsId">
            <span class="detail-label">商品链接：</span>
            <el-button type="primary" link @click="goGoods(detail.goodsId)">查看商品</el-button>
          </div>
          <div class="detail-row" v-if="detail.status !== 'PENDING'">
            <span class="detail-label">处理结果：</span>
            <span>{{ detail.result || '-' }}</span>
          </div>
        </div>
      </template>
      <template #footer v-if="detail && detail.status === 'PENDING'">
        <el-input
          v-model="rejectReason"
          type="textarea"
          :rows="3"
          placeholder="请输入驳回原因（选填）"
          style="margin-bottom: 12px"
        />
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="danger" @click="handleReject" :loading="processing">驳回举报</el-button>
          <el-button type="success" @click="handleApprove" :loading="processing">通过举报（下架商品）</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getReportsAPI, getReportDetailAPI, handleReportAPI } from '@/api/report'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const router = useRouter()

const list = ref([])
const current = ref(1)
const size = ref(10)
const total = ref(0)
const loading = ref(false)
const filterStatus = ref('')
const dialogVisible = ref(false)
const detail = ref(null)
const processing = ref(false)
const rejectReason = ref('')

const statusMap = { pending: '待处理', approved: '已通过', rejected: '已驳回' }

function typeTagType(type) {
  const map = { 假冒商品: 'danger', 虚假信息: 'warning', 违规内容: '', 其他: 'info' }
  return map[type] ?? 'info'
}

function typeLabel(type) {
  return type
}

function formatTime(time) {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'
}

async function fetchList() {
  loading.value = true
  try {
    const params = { page: current.value, size: size.value }
    if (filterStatus.value) {
      params.status = filterStatus.value.toUpperCase()
    }
    const res = await getReportsAPI(params)
    const data = Array.isArray(res.data) ? { records: res.data, total: res.data.length } : res.data
    list.value = data?.records ?? data ?? []
    total.value = data?.total ?? 0
  } catch {
    list.value = []
  } finally {
    loading.value = false
  }
}

function handleFilterChange() {
  current.value = 1
  fetchList()
}

async function showDetail(row) {
  try {
    const res = await getReportDetailAPI(row.id)
    detail.value = res.data ?? row
    dialogVisible.value = true
  } catch {
    detail.value = row
    dialogVisible.value = true
  }
}

async function handleApprove() {
  processing.value = true
  try {
    await handleReportAPI(detail.value.id, { approved: true, result: '违规商品已下架' })
    ElMessage.success('已通过举报，商品已下架')
    dialogVisible.value = false
    rejectReason.value = ''
    await fetchList()
  } catch {
    // silent
  } finally {
    processing.value = false
  }
}

async function handleReject() {
  processing.value = true
  try {
    await handleReportAPI(detail.value.id, { approved: false, result: rejectReason.value || '举报不成立，已驳回' })
    ElMessage.success('已驳回举报')
    dialogVisible.value = false
    rejectReason.value = ''
    await fetchList()
  } catch {
    // silent
  } finally {
    processing.value = false
  }
}

function goGoods(id) {
  const url = router.resolve({ name: 'GoodsDetail', params: { id } })
  window.open(url.href, '_blank')
}

onMounted(fetchList)
</script>

<style scoped>
.report-manage {
  padding: 0;
}

.page-header {
  margin-bottom: 16px;
}

.page-header h2 {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.filter-card {
  margin-bottom: 16px;
}

.filter-card :deep(.el-card__body) {
  padding: 16px 20px;
}

.table-card :deep(.el-card__body) {
  padding: 0;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  padding: 20px;
}

.detail-grid {
  padding: 0 4px;
}

.detail-row {
  margin-bottom: 14px;
  display: flex;
  align-items: flex-start;
}

.detail-label {
  flex-shrink: 0;
  color: #909399;
  font-size: 14px;
  width: 80px;
}

.detail-desc {
  margin: 0;
  color: #303133;
  line-height: 1.5;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}
</style>
