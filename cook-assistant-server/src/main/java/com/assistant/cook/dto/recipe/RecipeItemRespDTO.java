package com.assistant.cook.dto.recipe;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 菜谱列表项响应(分页摘要):不含明细;tags 为标签字典 id 列表。
 */
public record RecipeItemRespDTO(
        Long recipeId,
        String title,
        String coverUrl,
        String summary,
        Integer defaultServing,
        Integer totalMinutes,
        Long difficultyId,
        Long categoryId,
        List<Long> tags,
        Integer status,
        LocalDateTime publishTime,
        String authorNickname) {
}
