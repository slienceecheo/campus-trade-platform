<template>
  <div class="goods-card" @click="$emit('click', goods)">
    <div class="card-image">
      <el-image
        :src="firstImage"
        fit="cover"
        class="goods-img"
      >
        <template #error>
          <div class="image-placeholder">
            <el-icon :size="32"><Picture /></el-icon>
          </div>
        </template>
      </el-image>
      <span class="card-condition">{{ goods.condition }}</span>
    </div>
    <div class="card-body">
      <h3 class="card-title" :title="goods.title">{{ goods.title }}</h3>
      <div class="card-price">¥{{ goods.price }}</div>
      <div class="card-meta">
        <el-tag size="small" type="info">{{ goods.category }}</el-tag>
        <span class="card-time">{{ formattedTime }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'

dayjs.extend(relativeTime)
dayjs.locale('zh-cn')

const props = defineProps({
  goods: { type: Object, required: true }
})

defineEmits(['click'])

const firstImage = computed(() => {
  if (!props.goods.images) return ''
  try {
    const images = typeof props.goods.images === 'string'
      ? JSON.parse(props.goods.images)
      : props.goods.images
    return Array.isArray(images) && images.length > 0 ? images[0] : ''
  } catch {
    return ''
  }
})

const formattedTime = computed(() => {
  if (!props.goods.createdAt) return ''
  const d = dayjs(props.goods.createdAt)
  const now = dayjs()
  const diffDays = now.diff(d, 'day')
  if (diffDays < 30) {
    return d.fromNow()
  }
  return d.format('YYYY-MM-DD')
})
</script>

<style scoped>
.goods-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  border: 1px solid #ebeef5;
}
.goods-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 24px rgba(0,0,0,0.1);
}
.card-image {
  position: relative;
  width: 100%;
  height: 200px;
  overflow: hidden;
}
.goods-img {
  width: 100%;
  height: 100%;
  display: block;
}
.image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  color: #c0c4cc;
}
.card-condition {
  position: absolute;
  bottom: 8px;
  left: 8px;
  background: rgba(0,0,0,0.6);
  color: #fff;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}
.card-body {
  padding: 14px;
}
.card-title {
  font-size: 15px;
  font-weight: 500;
  color: #303133;
  line-height: 1.4;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.card-price {
  font-size: 18px;
  font-weight: 700;
  color: #e6a23c;
  margin-bottom: 10px;
}
.card-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.card-time {
  font-size: 12px;
  color: #909399;
}
</style>
