package com.assistant.cook.service.impl;

import com.assistant.cook.common.service.BaseService;
import com.assistant.cook.entity.RecipeTagDO;
import com.assistant.cook.mapper.RecipeTagMapper;
import com.assistant.cook.service.RecipeTagService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 菜谱标签服务实现:RecipeTagMapper 的读写口径(逻辑删 / 分组解析)唯一归口。
 */
@Service
public class RecipeTagServiceImpl extends BaseService<RecipeTagMapper, RecipeTagDO>
        implements RecipeTagService {

    @Override
    public List<Long> listDictDataIds(Long recipeId) {
        return mapper.selectList(new LambdaQueryWrapper<RecipeTagDO>()
                        .eq(RecipeTagDO::getRecipeId, recipeId))
                .stream().map(RecipeTagDO::getDictDataId).toList();
    }

    @Override
    public Map<Long, List<Long>> listDictDataIdsByRecipeIds(Collection<Long> recipeIds) {
        if (recipeIds == null || recipeIds.isEmpty()) {
            return Map.of();
        }
        return mapper.selectList(new LambdaQueryWrapper<RecipeTagDO>()
                        .in(RecipeTagDO::getRecipeId, recipeIds))
                .stream().collect(Collectors.groupingBy(RecipeTagDO::getRecipeId,
                        Collectors.mapping(RecipeTagDO::getDictDataId, Collectors.toList())));
    }

    @Override
    public void replaceForRecipe(Long recipeId, List<Long> dictDataIds, long userId) {
        deleteByRecipe(recipeId);
        for (Long dictDataId : dictDataIds == null ? List.<Long>of() : dictDataIds) {
            RecipeTagDO row = new RecipeTagDO();
            row.setRecipeId(recipeId);
            row.setDictDataId(dictDataId);
            row.setCreateBy(userId);
            row.setUpdateBy(userId);
            mapper.insert(row);
        }
    }

    @Override
    public void deleteByRecipe(Long recipeId) {
        mapper.delete(new LambdaQueryWrapper<RecipeTagDO>()
                .eq(RecipeTagDO::getRecipeId, recipeId));
    }
}
