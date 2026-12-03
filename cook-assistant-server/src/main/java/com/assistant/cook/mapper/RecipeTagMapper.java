package com.assistant.cook.mapper;

import com.assistant.cook.entity.RecipeTagDO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/** 菜谱标签关联表 Mapper */
@Mapper
public interface RecipeTagMapper extends BaseMapper<RecipeTagDO> {
}
