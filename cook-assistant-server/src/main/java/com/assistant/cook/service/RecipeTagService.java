package com.assistant.cook.service;

import com.assistant.cook.dto.recipe.RecipeItemRespDTO;

import java.util.List;

/**
 * 菜谱标签服务:recipe 明细域,持有 RecipeTagMapper 的唯一读写口径。
 */
public interface RecipeTagService {

    /**
     * @description 读单谱标签字典 id 列表
     */
    List<Long> listDictDataIds(Long recipeId);

    /**
     * @description 批量组装菜谱标签:按条目 recipeId 一次查询分组,回填仅替换 tags 的副本,禁止逐条补查(N+1)
     * @param items 列表摘要条目(SQL 直出,tags 为 null);null 或空列表原样返回,不触发查询
     * @return 仅替换 tags 的副本列表;无标签条目的 tags 为空列表(缺键即无数据)
     */
    List<RecipeItemRespDTO> attachTags(List<RecipeItemRespDTO> items);

    /**
     * @description 整体覆盖:先逻辑删旧标签再全量插入(须与主表更新同事务)
     */
    void replaceForRecipe(Long recipeId, List<Long> dictDataIds, long identityId);

    /**
     * @description 逻辑删该谱全部标签(@TableLogic 使 delete 实际执行 UPDATE is_deleted = 1)
     */
    void deleteByRecipe(Long recipeId);
}
