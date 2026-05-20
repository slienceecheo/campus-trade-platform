// 商品状态 (与后端 GoodsStatus 一致)
export const GOODS_STATUS = {
  PENDING_AUDIT: { label: '待审核', type: 'warning' },
  ON_SALE: { label: '在售', type: 'success' },
  LOCKED: { label: '已锁定', type: 'warning' },
  SOLD: { label: '已售出', type: 'info' },
  DELISTED: { label: '已下架', type: 'danger' }
}

// 订单状态 (与后端 OrderStatus 一致)
export const ORDER_STATUS = {
  PENDING: { label: '待确认', type: 'warning' },
  CONFIRMED: { label: '已完成', type: 'success' },
  CANCELLED: { label: '已取消', type: 'info' }
}

// 举报状态 (与后端 Report 实体一致)
export const REPORT_STATUS = {
  PENDING: { label: '待处理', type: 'warning' },
  APPROVED: { label: '已通过', type: 'success' },
  REJECTED: { label: '已驳回', type: 'info' }
}

// 商品分类 (与后端 Goods 实体 category 字段一致)
export const GOODS_CATEGORIES = [
  { value: 'BOOK', label: '书籍' },
  { value: 'ELECTRONICS', label: '电子产品' },
  { value: 'LIFESTYLE', label: '生活用品' },
  { value: 'OTHER', label: '其他' }
]

// 分类中文→英文映射表
export const CATEGORY_MAP = {
  '书籍': 'BOOK',
  '电子产品': 'ELECTRONICS',
  '生活用品': 'LIFESTYLE',
  '其他': 'OTHER'
}

// 举报类型
export const REPORT_TYPES = [
  { value: 'PROHIBITED', label: '违禁品' },
  { value: 'FAKE', label: '虚假信息' },
  { value: 'OTHER', label: '其他' }
]
