/**
 * 字典工具:字典树 → id→名称扁平映射
 */
/** 字典树(含 children 嵌套)拉平为 {dictDataId: name} 映射,忽略空树与非节点项 */
function flattenDictTree(tree) {
  const map = {}
  const walk = (nodes) => (nodes || []).forEach((n) => {
    map[n.dictDataId] = n.name
    walk(n.children)
  })
  walk(tree)
  return map
}

module.exports = { flattenDictTree }
