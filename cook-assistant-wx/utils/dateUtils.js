/**
 * 日期工具:格式化与相对时间(入参统一收毫秒时间戳或 Date)
 */
const pad = (n) => String(n).padStart(2, '0')

/** 格式化,模板占位:YYYY 年、MM 月、DD 日、HH 时、mm 分、ss 秒;null/undefined/空串/无法解析返回空串 */
function formatDate(input, fmt) {
  if (input === null || input === undefined || input === '') return ''
  const date = input instanceof Date ? input : new Date(input)
  if (isNaN(date.getTime())) return ''
  return fmt
    .replace(/YYYY/g, String(date.getFullYear()))
    .replace(/MM/g, pad(date.getMonth() + 1))
    .replace(/DD/g, pad(date.getDate()))
    .replace(/HH/g, pad(date.getHours()))
    .replace(/mm/g, pad(date.getMinutes()))
    .replace(/ss/g, pad(date.getSeconds()))
}

/**
 * 相对时间,按时长递进(跨日不回退):刚刚 / N分钟前 / N小时前(24 小时内) / N天前(2~7 天) / 超出按 YYYY-MM-DD;
 * null/undefined/空串/无法解析返回空串
 */
function fromNow(input, now) {
  if (input === null || input === undefined || input === '') return ''
  const date = input instanceof Date ? input : new Date(input)
  if (isNaN(date.getTime())) return ''
  const base = now === undefined ? new Date() : new Date(now)
  const minutes = Math.floor((base.getTime() - date.getTime()) / 60000)
  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  const hours = Math.floor(minutes / 60)
  if (hours < 24) return `${hours}小时前`
  const dayStart = (d) => new Date(d.getFullYear(), d.getMonth(), d.getDate()).getTime()
  const dayDiff = Math.round((dayStart(base) - dayStart(date)) / 86400000)
  if (dayDiff <= 7) return `${dayDiff}天前`
  return formatDate(date, 'YYYY-MM-DD')
}

module.exports = { formatDate, fromNow }
