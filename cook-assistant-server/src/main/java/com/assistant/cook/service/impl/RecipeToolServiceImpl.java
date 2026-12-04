package com.assistant.cook.service.impl;

import com.assistant.cook.common.service.BaseServiceImpl;
import com.assistant.cook.dto.recipe.ToolItemDTO;
import com.assistant.cook.dto.recipe.ToolViewDTO;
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
public class RecipeToolServiceImpl extends BaseServiceImpl<RecipeToolMapper, RecipeToolDO>
        implements RecipeToolService {

    @Override
    public List<ToolViewDTO> listByRecipe(Long recipeId) {
        return baseMapper.selectList(new LambdaQueryWrapper<RecipeToolDO>()
                        .eq(RecipeToolDO::getRecipeId, recipeId)
                        .orderByAsc(RecipeToolDO::getSortNo))
                .stream()
                .map(row -> new ToolViewDTO(row.getToolName()))
                .toList();
    }

    @Override
    public void replaceForRecipe(Long recipeId, List<ToolItemDTO> items, long identityId) {
        deleteByRecipe(recipeId);
        List<ToolItemDTO> rows = items == null ? List.of() : items;
        for (int i = 0; i < rows.size(); i++) {
            RecipeToolDO row = new RecipeToolDO();
            row.setRecipeId(recipeId);
            row.setToolName(rows.get(i).toolName());
            row.setSortNo(i + 1);
            row.setCreateBy(identityId);
            row.setUpdateBy(identityId);
            baseMapper.insert(row);
        }
    }

    @Override
    public void deleteByRecipe(Long recipeId) {
        baseMapper.delete(new LambdaQueryWrapper<RecipeToolDO>()
                .eq(RecipeToolDO::getRecipeId, recipeId));
    }
}
