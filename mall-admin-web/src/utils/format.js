/**
 * 把数字金额格式化为「¥1,299.00」。
 * @param {number|string} amount 金额（元）
 * @returns {string}
 */
export function formatPrice(amount) {
  const num = Number(amount)
  if (Number.isNaN(num)) {
    return '¥0.00'
  }
  return `¥${num.toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  })}`
}

const ORDER_STATUS_TEXT = {
  0: '待付款',
  1: '已付款',
  2: '已发货',
  3: '已完成',
  4: '已取消',
}

/**
 * 订单状态码 -> 中文描述。
 * @param {number} status
 * @returns {string}
 */
export function orderStatusText(status) {
  return ORDER_STATUS_TEXT[status] ?? '未知状态'
}

/**
 * Element Plus 标签颜色，给不同订单状态上色。
 * @param {number} status
 * @returns {string}
 */
export function orderStatusTagType(status) {
  switch (status) {
    case 1:
      return 'success'
    case 2:
      return 'warning'
    case 4:
      return 'info'
    default:
      return 'primary'
  }
}
