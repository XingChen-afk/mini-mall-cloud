import { describe, it, expect } from 'vitest'
import { formatPrice, orderStatusText, orderStatusTagType } from '@/utils/format'

describe('formatPrice', () => {
  it('格式化普通金额带两位小数和千分位', () => {
    expect(formatPrice(1299)).toBe('¥1,299.00')
    expect(formatPrice('88.5')).toBe('¥88.50')
  })

  it('非法输入回退到 ¥0.00', () => {
    expect(formatPrice('abc')).toBe('¥0.00')
  })
})

describe('orderStatusText', () => {
  it('已知状态码返回中文', () => {
    expect(orderStatusText(0)).toBe('待付款')
    expect(orderStatusText(3)).toBe('已完成')
  })

  it('未知状态码返回兜底文案', () => {
    expect(orderStatusText(99)).toBe('未知状态')
  })
})

describe('orderStatusTagType', () => {
  it('不同状态映射到不同标签色', () => {
    expect(orderStatusTagType(1)).toBe('success')
    expect(orderStatusTagType(4)).toBe('info')
    expect(orderStatusTagType(0)).toBe('primary')
  })
})
