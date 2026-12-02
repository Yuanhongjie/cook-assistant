package com.assistant.cook.dto.recipe;

import java.time.LocalDateTime;

/**
 * 菜谱创建/保存/发布响应:回显菜谱 id、当前状态与发布时间(未发布为 null)。
 */
public record RecipeStateRespDTO(Long recipeId, Integer status, LocalDateTime publishTime) {
}
