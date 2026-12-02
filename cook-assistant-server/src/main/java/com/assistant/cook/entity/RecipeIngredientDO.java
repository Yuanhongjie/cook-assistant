package com.assistant.cook.entity;

import com.assistant.cook.common.entity.BaseDO;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 菜谱原料表 DO:原料明细,单位与类型引用字典,可空(适量类无单位)。
 */
@Getter
@Setter
@TableName("recipe_ingredient")
public class RecipeIngredientDO extends BaseDO {

    /** 所属菜谱 recipe.id */
    private Long recipeId;

    /** 原料名称,如:土豆 */
    private String name;

    /** 用量展示文本,如:2个/适量/少许 */
    private String amount;

    /** 单位 dict_data.id;可空(适量类无单位) */
    private Long unitId;

    /** 类型 dict_data.id:主料/辅料/调料 */
    private Long typeId;

    /** 展示序号,从 1 递增 */
    private Integer sortNo;

    /** 创建人 user.id */
    private Long createBy;

    /** 最后修改人 user.id */
    private Long updateBy;
}
