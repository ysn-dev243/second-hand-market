// 各类枚举值的中文与颜色映射，集中一处便于维护
export const itemStatusMap = {
  ON_SALE: { label: '在售', type: 'success' },
  RESERVED: { label: '已预订', type: 'warning' },
  SOLD: { label: '已售出', type: 'info' },
  OFF_SHELF: { label: '已下架', type: 'info' }
}

export const orderStatusMap = {
  PENDING: { label: '待确认', type: 'warning' },
  COMPLETED: { label: '已完成', type: 'success' },
  CANCELLED: { label: '已取消', type: 'info' }
}

export const conditionMap = {
  NEW: '全新',
  LIKE_NEW: '九成新',
  GOOD: '八成新',
  FAIR: '七成新及以下'
}

export const conditionOptions = [
  { value: 'NEW', label: '全新' },
  { value: 'LIKE_NEW', label: '九成新' },
  { value: 'GOOD', label: '八成新' },
  { value: 'FAIR', label: '七成新及以下' }
]

export const itemStatusOptions = Object.entries(itemStatusMap).map(([value, item]) => ({
  value,
  label: item.label
}))

export const formatTime = (value) => {
  if (!value) return '-'
  return String(value).replace('T', ' ').slice(0, 16)
}
