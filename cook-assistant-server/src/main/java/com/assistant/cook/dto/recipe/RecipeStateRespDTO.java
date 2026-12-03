package com.assistant.cook.dto.recipe;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * 菜谱创建/保存/发布响应:回显菜谱 id、当前状态与发布时间(未发布为 null)。
 */
@Schema(description = "菜谱状态变更结果")
public record RecipeStateRespDTO(
        Long recipeId,
        @Schema(description = "菜谱状态:1 草稿,2 已发布")
        Integer status,
        @Schema(description = "发布时间,仅首次发布写入,后续编辑不刷新;未发布为 null")
        LocalDateTime publishTime) {
}
