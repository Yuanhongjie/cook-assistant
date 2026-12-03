/**
 * 字符串工具:判空与展示截断
 */
/** 空白判断:null / undefined / 去首尾空白后为空串 */
function isBlank(str) {
  return str === null || str === undefined || String(str).trim() === ''
}

/** 超长截断加省略号:长度(按字符数)不超上限原样返回,超出截断并追加 "…" */
function ellipsis(str, maxLength) {
  const text = str === null || str === undefined ? '' : String(str)
  return text.length > maxLength ? `${text.slice(0, maxLength)}…` : text
}

module.exports = { isBlank, ellipsis }
