package com.assistant.cook.mapper;

import com.assistant.cook.entity.RecipeIngredientDO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/** 菜谱原料表 Mapper */
@Mapper
public interface RecipeIngredientMapper extends BaseMapper<RecipeIngredientDO> {
}
