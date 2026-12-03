package com.assistant.cook.service.impl;

import com.assistant.cook.common.service.BaseService;
import com.assistant.cook.dto.recipe.RecipeSaveReqDTO;
import com.assistant.cook.entity.RecipeIngredientDO;
import com.assistant.cook.mapper.RecipeIngredientMapper;
import com.assistant.cook.service.RecipeIngredientService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 菜谱原料服务实现:RecipeIngredientMapper 的读写口径(排序 / 序号生成 / 逻辑删)唯一归口。
 */
@Service
public class RecipeIngredientServiceImpl extends BaseService<RecipeIngredientMapper, RecipeIngredientDO>
        implements RecipeIngredientService {

    @Override
    public List<RecipeIngredientDO> listByRecipe(Long recipeId) {
        return mapper.selectList(new LambdaQueryWrapper<RecipeIngredientDO>()
                .eq(RecipeIngredientDO::getRecipeId, recipeId)
                .orderByAsc(RecipeIngredientDO::getSortNo));
    }

    @Override
    public void replaceForRecipe(Long recipeId, List<RecipeSaveReqDTO.IngredientItem> items, long userId) {
        deleteByRecipe(recipeId);
        List<RecipeSaveReqDTO.IngredientItem> rows = items == null ? List.of() : items;
        for (int i = 0; i < rows.size(); i++) {
            RecipeSaveReqDTO.IngredientItem item = rows.get(i);
            RecipeIngredientDO row = new RecipeIngredientDO();
            row.setRecipeId(recipeId);
            row.setName(item.name());
            row.setAmount(item.amount());
            row.setUnitId(item.unitId());
            row.setTypeId(item.typeId());
            row.setSortNo(i + 1);
            row.setCreateBy(userId);
            row.setUpdateBy(userId);
            mapper.insert(row);
        }
    }

    @Override
    public void deleteByRecipe(Long recipeId) {
        mapper.delete(new LambdaQueryWrapper<RecipeIngredientDO>()
                .eq(RecipeIngredientDO::getRecipeId, recipeId));
    }

    @Override
    public long countByRecipe(Long recipeId) {
        return mapper.selectCount(new LambdaQueryWrapper<RecipeIngredientDO>()
                .eq(RecipeIngredientDO::getRecipeId, recipeId));
    }
}
