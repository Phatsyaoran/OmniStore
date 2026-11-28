export function formatPrice(amount, currency = 'VND') {
  if (amount == null || Number.isNaN(Number(amount))) return ''
  if (currency === 'VND') {
    return new Intl.NumberFormat('vi-VN').format(Number(amount)) + '₫'
  }
  return new Intl.NumberFormat('en-US', { style: 'currency', currency }).format(Number(amount))
}

export function calcDiscountPercent(price, originalPrice) {
  if (!originalPrice || Number(originalPrice) <= Number(price)) return 0
  return Math.round(((Number(originalPrice) - Number(price)) / Number(originalPrice)) * 100)
}

export function formatAttrPreview(value) {
  if (Array.isArray(value)) {
    return value.slice(0, 3).join(', ') + (value.length > 3 ? ` +${value.length - 3}` : '')
  }
  return String(value ?? '')
}
