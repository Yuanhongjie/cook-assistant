/**
 * 菜谱接口(对应后端 RecipeController)
 */
const { post, get } = require('./request')

/**
 * 已发布菜谱分页(首页瀑布流数据源)
 * @param {Object} query { keyword?, categoryId?, difficultyId?, pageNum, pageSize }
 * @returns {Promise<PageRespDTO<RecipeItemRespDTO>>}
 */
function pageRecipe(query) {
  return post('/recipe/page', query)
}

/** 菜谱详情(主表 + 原料/工具/步骤/标签) */
function recipeDetail(recipeId) {
  return get(`/recipe/${recipeId}`)
}

/**
 * 我的菜谱分页
 * @param {Object} query { status?, pageNum, pageSize }
 */
function myRecipes(query) {
  return get('/recipe/my', query)
}

module.exports = { pageRecipe, recipeDetail, myRecipes }
