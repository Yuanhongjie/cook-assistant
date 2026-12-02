package com.assistant.cook.service;

import com.assistant.cook.dto.recipe.RecipeSaveReqDTO;
import com.assistant.cook.entity.RecipeStepDO;

import java.util.List;

/**
 * 菜谱步骤服务:recipe 明细域,持有 RecipeStepMapper 的唯一读写口径。
 */
public interface RecipeStepService {

    /**
     * @description 读单谱步骤,按 stepNo 升序
     */
    List<RecipeStepDO> listByRecipe(Long recipeId);

    /**
     * @description 整体覆盖:先逻辑删旧步骤再全量插入,stepNo 按列表顺序从 1 生成(须与主表更新同事务)
     */
    void replaceForRecipe(Long recipeId, List<RecipeSaveReqDTO.StepItem> items, long userId);

    /**
     * @description 逻辑删该谱全部步骤(@TableLogic 使 delete 实际执行 UPDATE is_deleted = 1)
     */
    void deleteByRecipe(Long recipeId);

    /**
     * @description 生效步骤条数(逻辑删过滤后),发布条件校验用
     */
    long countByRecipe(Long recipeId);
}
