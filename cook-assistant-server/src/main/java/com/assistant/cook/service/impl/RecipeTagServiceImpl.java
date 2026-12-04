package com.assistant.cook.service.impl;

import com.assistant.cook.common.service.BaseServiceImpl;
import com.assistant.cook.dto.recipe.RecipeItemRespDTO;
import com.assistant.cook.entity.RecipeTagDO;
import com.assistant.cook.mapper.RecipeTagMapper;
import com.assistant.cook.service.RecipeTagService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 菜谱标签服务实现:RecipeTagMapper 的读写口径(逻辑删 / 标签批量组装)唯一归口。
 */
@Service
public class RecipeTagServiceImpl extends BaseServiceImpl<RecipeTagMapper, RecipeTagDO>
        implements RecipeTagService {

    @Override
    public List<Long> listDictDataIds(Long recipeId) {
        return baseMapper.selectList(new LambdaQueryWrapper<RecipeTagDO>()
                        .eq(RecipeTagDO::getRecipeId, recipeId))
                .stream().map(RecipeTagDO::getDictDataId).toList();
    }

    @Override
    public List<RecipeItemRespDTO> attachTags(List<RecipeItemRespDTO> items) {
        if (items == null || items.isEmpty()) {
            return items;
        }
        // 按页内 recipeId 一次 in 查询分组回填副本,缺键即无数据,置空列表
        List<Long> recipeIds = items.stream().map(RecipeItemRespDTO::recipeId).toList();
        Map<Long, List<Long>> tagsByRecipe = baseMapper.selectList(new LambdaQueryWrapper<RecipeTagDO>()
                        .in(RecipeTagDO::getRecipeId, recipeIds))
                .stream().collect(Collectors.groupingBy(RecipeTagDO::getRecipeId,
                        Collectors.mapping(RecipeTagDO::getDictDataId, Collectors.toList())));
        return items.stream()
                .map(item -> item.withTags(tagsByRecipe.getOrDefault(item.recipeId(), List.of())))
                .toList();
    }

    @Override
    public void replaceForRecipe(Long recipeId, List<Long> dictDataIds, long identityId) {
        deleteByRecipe(recipeId);
        for (Long dictDataId : dictDataIds == null ? List.<Long>of() : dictDataIds) {
            RecipeTagDO row = new RecipeTagDO();
            row.setRecipeId(recipeId);
            row.setDictDataId(dictDataId);
            row.setCreateBy(identityId);
            row.setUpdateBy(identityId);
            baseMapper.insert(row);
        }
    }

    @Override
    public void deleteByRecipe(Long recipeId) {
        baseMapper.delete(new LambdaQueryWrapper<RecipeTagDO>()
                .eq(RecipeTagDO::getRecipeId, recipeId));
    }
}
