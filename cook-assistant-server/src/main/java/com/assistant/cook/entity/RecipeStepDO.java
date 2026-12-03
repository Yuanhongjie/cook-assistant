package com.assistant.cook.entity;

import com.assistant.cook.common.entity.BaseDO;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 菜谱步骤表 DO:步骤明细,耗时与占用工具为烹饪编排预留字段,本期不校验取值。
 */
@Getter
@Setter
@TableName("recipe_step")
public class RecipeStepDO extends BaseDO {

    /** 所属菜谱 recipe.id */
    private Long recipeId;

    /** 步骤序号,从 1 递增 */
    private Integer stepNo;

    /** 步骤描述 */
    private String description;

    /** 步骤图 file_meta.id;可空 */
    private Long imageFileId;

    /** 预计耗时(分钟);可空 */
    private Integer minutes;

    /** 占用工具名称;可空 */
    private String toolName;

    /** 创建人 user.id */
    private Long createBy;

    /** 最后修改人 user.id */
    private Long updateBy;
}
