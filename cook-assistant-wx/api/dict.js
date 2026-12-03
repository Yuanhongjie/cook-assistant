/**
 * 字典接口(对应后端字典模块):分类/难度/标签的 id → 名称映射数据源
 */
const { get } = require('./request')

/** 字典项列表,可按类型与父级过滤 */
function dictData(params) {
  return get('/dict/data', params)
}

/** 批量按 id 查字典项 */
function dictDataBatch(ids) {
  return get('/dict/data/batch', { ids })
}

module.exports = { dictData, dictDataBatch }
