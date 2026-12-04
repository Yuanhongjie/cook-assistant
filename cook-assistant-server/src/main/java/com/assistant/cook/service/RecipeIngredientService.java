package com.assistant.cook.service;

import com.assistant.cook.dto.recipe.IngredientItemDTO;
import com.assistant.cook.dto.recipe.IngredientViewDTO;

import java.util.List;

/**
 * 菜谱原料服务:recipe 明细域,持有 RecipeIngredientMapper 的唯一读写口径。
 */
public interface RecipeIngredientService {

    /**
     * @description 读单谱原料详情视图,按 sortNo 升序;DO→视图映射在本域内完成,编排层直接可用
     */
    List<IngredientViewDTO> listByRecipe(Long recipeId);

    /**
     * @description 整体覆盖:先逻辑删旧原料再全量插入,序号按列表顺序从 1 生成(须与主表更新同事务)
     */
    void replaceForRecipe(Long recipeId, List<IngredientItemDTO> items, long identityId);

    /**
     * @description 逻辑删该谱全部原料(@TableLogic 使 delete 实际执行 UPDATE is_deleted = 1)
     */
    void deleteByRecipe(Long recipeId);

    /**
     * @description 生效原料条数(逻辑删过滤后),发布条件校验用
     */
    long countByRecipe(Long recipeId);
}
