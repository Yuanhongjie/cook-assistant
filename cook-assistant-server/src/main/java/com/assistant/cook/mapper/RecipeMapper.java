package com.assistant.cook.mapper;

import com.assistant.cook.entity.RecipeDO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/** 菜谱表 Mapper */
@Mapper
public interface RecipeMapper extends BaseMapper<RecipeDO> {
}
