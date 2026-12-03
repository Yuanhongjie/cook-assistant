package com.assistant.cook.entity;

import com.assistant.cook.common.entity.BaseDO;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 菜谱工具表 DO:工具明细,名称为自由文本,字典化关联列本期只建不写(预留规范)。
 */
@Getter
@Setter
@TableName("recipe_tool")
public class RecipeToolDO extends BaseDO {

    /** 所属菜谱 recipe.id */
    private Long recipeId;

    /** 工具名称,自由文本,如:炒锅 */
    private String toolName;

    /** 字典化工具 dict_data_id(烹饪设备);本期不写值 */
    private Long dictDataId;

    /** 展示序号,从 1 递增 */
    private Integer sortNo;

    /** 创建人 user.id */
    private Long createBy;

    /** 最后修改人 user.id */
    private Long updateBy;
}
