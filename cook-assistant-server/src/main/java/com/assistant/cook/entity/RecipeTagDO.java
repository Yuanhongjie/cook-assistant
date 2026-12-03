package com.assistant.cook.entity;

import com.assistant.cook.common.entity.BaseDO;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 菜谱标签关联表 DO:菜谱与字典标签的多对多关联,无业务字段。
 */
@Getter
@Setter
@TableName("recipe_tag")
public class RecipeTagDO extends BaseDO {

    /** 菜谱 recipe.id */
    private Long recipeId;

    /** 标签 dict_data.id */
    private Long dictDataId;

    /** 创建人 user.id */
    private Long createBy;

    /** 最后修改人 user.id */
    private Long updateBy;
}
