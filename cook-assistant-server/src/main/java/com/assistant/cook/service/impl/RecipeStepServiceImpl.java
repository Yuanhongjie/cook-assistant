package com.assistant.cook.service.impl;

import com.assistant.cook.common.service.BaseService;
import com.assistant.cook.dto.recipe.RecipeSaveReqDTO;
import com.assistant.cook.entity.RecipeStepDO;
import com.assistant.cook.mapper.RecipeStepMapper;
import com.assistant.cook.service.RecipeStepService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 菜谱步骤服务实现:RecipeStepMapper 的读写口径(排序 / stepNo 生成 / 逻辑删)唯一归口。
 */
@Service
public class RecipeStepServiceImpl extends BaseService<RecipeStepMapper, RecipeStepDO>
        implements RecipeStepService {

    @Override
    public List<RecipeStepDO> listByRecipe(Long recipeId) {
        return mapper.selectList(new LambdaQueryWrapper<RecipeStepDO>()
                .eq(RecipeStepDO::getRecipeId, recipeId)
                .orderByAsc(RecipeStepDO::getStepNo));
    }

    @Override
    public void replaceForRecipe(Long recipeId, List<RecipeSaveReqDTO.StepItem> items, long userId) {
        deleteByRecipe(recipeId);
        List<RecipeSaveReqDTO.StepItem> rows = items == null ? List.of() : items;
        for (int i = 0; i < rows.size(); i++) {
            RecipeSaveReqDTO.StepItem item = rows.get(i);
            RecipeStepDO row = new RecipeStepDO();
            row.setRecipeId(recipeId);
            row.setStepNo(i + 1);
            row.setDescription(item.description());
            row.setImageFileId(item.imageFileId());
            row.setMinutes(item.minutes());
            row.setToolName(item.toolName());
            row.setCreateBy(userId);
            row.setUpdateBy(userId);
            mapper.insert(row);
        }
    }

    @Override
    public void deleteByRecipe(Long recipeId) {
        mapper.delete(new LambdaQueryWrapper<RecipeStepDO>()
                .eq(RecipeStepDO::getRecipeId, recipeId));
    }

    @Override
    public long countByRecipe(Long recipeId) {
        return mapper.selectCount(new LambdaQueryWrapper<RecipeStepDO>()
                .eq(RecipeStepDO::getRecipeId, recipeId));
    }
}
