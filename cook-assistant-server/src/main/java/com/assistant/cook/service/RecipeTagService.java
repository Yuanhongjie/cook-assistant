package com.assistant.cook.service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 菜谱标签服务:recipe 明细域,持有 RecipeTagMapper 的唯一读写口径。
 */
public interface RecipeTagService {

    /**
     * @description 读单谱标签字典 id 列表
     */
    List<Long> listDictDataIds(Long recipeId);

    /**
     * @description 按菜谱 id 分组标签字典 id(分页列表批量解析用)
     */
    Map<Long, List<Long>> listDictDataIdsByRecipeIds(Collection<Long> recipeIds);

    /**
     * @description 整体覆盖:先逻辑删旧标签再全量插入(须与主表更新同事务)
     */
    void replaceForRecipe(Long recipeId, List<Long> dictDataIds, long userId);

    /**
     * @description 逻辑删该谱全部标签(@TableLogic 使 delete 实际执行 UPDATE is_deleted = 1)
     */
    void deleteByRecipe(Long recipeId);
}
