package com.assistant.cook.service.impl;

import com.assistant.cook.common.service.BaseServiceImpl;
import com.assistant.cook.dto.recipe.IngredientItemDTO;
import com.assistant.cook.dto.recipe.IngredientViewDTO;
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
public class RecipeIngredientServiceImpl extends BaseServiceImpl<RecipeIngredientMapper, RecipeIngredientDO>
        implements RecipeIngredientService {

    @Override
    public List<IngredientViewDTO> listByRecipe(Long recipeId) {
        return baseMapper.selectList(new LambdaQueryWrapper<RecipeIngredientDO>()
                        .eq(RecipeIngredientDO::getRecipeId, recipeId)
                        .orderByAsc(RecipeIngredientDO::getSortNo))
                .stream()
                .map(row -> new IngredientViewDTO(
                        row.getName(), row.getAmount(), row.getUnitId(), row.getTypeId()))
                .toList();
    }

    @Override
    public void replaceForRecipe(Long recipeId, List<IngredientItemDTO> items, long identityId) {
        deleteByRecipe(recipeId);
        List<IngredientItemDTO> rows = items == null ? List.of() : items;
        for (int i = 0; i < rows.size(); i++) {
            IngredientItemDTO item = rows.get(i);
            RecipeIngredientDO row = new RecipeIngredientDO();
            row.setRecipeId(recipeId);
            row.setName(item.name());
            row.setAmount(item.amount());
            row.setUnitId(item.unitId());
            row.setTypeId(item.typeId());
            row.setSortNo(i + 1);
            row.setCreateBy(identityId);
            row.setUpdateBy(identityId);
            baseMapper.insert(row);
        }
    }

    @Override
    public void deleteByRecipe(Long recipeId) {
        baseMapper.delete(new LambdaQueryWrapper<RecipeIngredientDO>()
                .eq(RecipeIngredientDO::getRecipeId, recipeId));
    }

    @Override
    public long countByRecipe(Long recipeId) {
        return baseMapper.selectCount(new LambdaQueryWrapper<RecipeIngredientDO>()
                .eq(RecipeIngredientDO::getRecipeId, recipeId));
    }
}
