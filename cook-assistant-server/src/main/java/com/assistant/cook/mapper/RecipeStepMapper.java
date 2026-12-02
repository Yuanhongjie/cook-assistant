package com.assistant.cook.mapper;

import com.assistant.cook.entity.RecipeStepDO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/** 菜谱步骤表 Mapper */
@Mapper
public interface RecipeStepMapper extends BaseMapper<RecipeStepDO> {
}
