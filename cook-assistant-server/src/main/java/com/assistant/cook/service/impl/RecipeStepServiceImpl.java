package com.assistant.cook.service.impl;

import com.assistant.cook.common.service.BaseServiceImpl;
import com.assistant.cook.dto.recipe.StepItemDTO;
import com.assistant.cook.dto.recipe.StepViewDTO;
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
public class RecipeStepServiceImpl extends BaseServiceImpl<RecipeStepMapper, RecipeStepDO>
        implements RecipeStepService {

    @Override
    public List<StepViewDTO> listByRecipe(Long recipeId) {
        return baseMapper.selectList(new LambdaQueryWrapper<RecipeStepDO>()
                        .eq(RecipeStepDO::getRecipeId, recipeId)
                        .orderByAsc(RecipeStepDO::getStepNo))
                .stream()
                .map(row -> new StepViewDTO(row.getStepNo(), row.getDescription(),
                        row.getImageFileId(), row.getMinutes(), row.getToolName()))
                .toList();
    }

    @Override
    public void replaceForRecipe(Long recipeId, List<StepItemDTO> items, long identityId) {
        deleteByRecipe(recipeId);
        List<StepItemDTO> rows = items == null ? List.of() : items;
        for (int i = 0; i < rows.size(); i++) {
            StepItemDTO item = rows.get(i);
            RecipeStepDO row = new RecipeStepDO();
            row.setRecipeId(recipeId);
            row.setStepNo(i + 1);
            row.setDescription(item.description());
            row.setImageFileId(item.imageFileId());
            row.setMinutes(item.minutes());
            row.setToolName(item.toolName());
            row.setCreateBy(identityId);
            row.setUpdateBy(identityId);
            baseMapper.insert(row);
        }
    }

    @Override
    public void deleteByRecipe(Long recipeId) {
        baseMapper.delete(new LambdaQueryWrapper<RecipeStepDO>()
                .eq(RecipeStepDO::getRecipeId, recipeId));
    }

    @Override
    public long countByRecipe(Long recipeId) {
        return baseMapper.selectCount(new LambdaQueryWrapper<RecipeStepDO>()
                .eq(RecipeStepDO::getRecipeId, recipeId));
    }
}
