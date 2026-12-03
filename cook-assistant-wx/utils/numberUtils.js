/**
 * 数字工具:钳制、比例换算与展示格式化
 */
/** 数值钳制到 [min, max] 区间,区间内取原值、越界取端点;调用方保证 min ≤ max */
function clamp(num, min, max) {
  return Math.min(max, Math.max(min, num))
}

/** 高/宽比钳制:等价于 clamp(height / width, minRatio, maxRatio) */
function clampRatio(height, width, minRatio, maxRatio) {
  return clamp(height / width, minRatio, maxRatio)
}

/** 比例值 → padding-top 用的百分比字符串(两位小数) */
function toPercent(ratio) {
  return (ratio * 100).toFixed(2)
}

/** 千分位格式化:非有限数值原样返回字符串,整数/小数按每三位逗号分隔 */
function formatNumber(num) {
  if (typeof num !== 'number' || !isFinite(num)) return String(num)
  const [intPart, dotPart] = String(num).split('.')
  const grouped = intPart.replace(/\B(?=(\d{3})+(?!\d))/g, ',')
  return dotPart !== undefined ? `${grouped}.${dotPart}` : grouped
}

module.exports = { clamp, clampRatio, toPercent, formatNumber }
