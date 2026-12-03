package com.assistant.cook.service.impl;

import com.assistant.cook.common.service.BaseService;
import com.assistant.cook.dto.recipe.RecipeSaveReqDTO;
import com.assistant.cook.entity.RecipeToolDO;
import com.assistant.cook.mapper.RecipeToolMapper;
import com.assistant.cook.service.RecipeToolService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 菜谱工具服务实现:RecipeToolMapper 的读写口径(排序 / 序号生成 / 逻辑删)唯一归口。
 */
@Service
public class RecipeToolServiceImpl extends BaseService<RecipeToolMapper, RecipeToolDO>
        implements RecipeToolService {

    @Override
    public List<RecipeToolDO> listByRecipe(Long recipeId) {
        return mapper.selectList(new LambdaQueryWrapper<RecipeToolDO>()
                .eq(RecipeToolDO::getRecipeId, recipeId)
                .orderByAsc(RecipeToolDO::getSortNo));
    }

    @Override
    public void replaceForRecipe(Long recipeId, List<RecipeSaveReqDTO.ToolItem> items, long userId) {
        deleteByRecipe(recipeId);
        List<RecipeSaveReqDTO.ToolItem> rows = items == null ? List.of() : items;
        for (int i = 0; i < rows.size(); i++) {
            RecipeToolDO row = new RecipeToolDO();
            row.setRecipeId(recipeId);
            row.setToolName(rows.get(i).toolName());
            row.setSortNo(i + 1);
            row.setCreateBy(userId);
            row.setUpdateBy(userId);
            mapper.insert(row);
        }
    }

    @Override
    public void deleteByRecipe(Long recipeId) {
        mapper.delete(new LambdaQueryWrapper<RecipeToolDO>()
                .eq(RecipeToolDO::getRecipeId, recipeId));
    }
}
