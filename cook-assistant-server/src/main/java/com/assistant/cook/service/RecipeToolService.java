package com.assistant.cook.service;

import com.assistant.cook.dto.recipe.ToolItemDTO;
import com.assistant.cook.dto.recipe.ToolViewDTO;

import java.util.List;

/**
 * 菜谱工具服务:recipe 明细域,持有 RecipeToolMapper 的唯一读写口径。
 */
public interface RecipeToolService {

    /**
     * @description 读单谱工具详情视图,按 sortNo 升序;DO→视图映射在本域内完成,编排层直接可用
     */
    List<ToolViewDTO> listByRecipe(Long recipeId);

    /**
     * @description 整体覆盖:先逻辑删旧工具再全量插入,序号按列表顺序从 1 生成(须与主表更新同事务)
     */
    void replaceForRecipe(Long recipeId, List<ToolItemDTO> items, long identityId);

    /**
     * @description 逻辑删该谱全部工具(@TableLogic 使 delete 实际执行 UPDATE is_deleted = 1)
     */
    void deleteByRecipe(Long recipeId);
}
