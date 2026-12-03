package com.assistant.cook.dto.recipe;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 菜谱列表项响应(分页摘要):不含明细;tags 为标签字典 id 列表。
 */
public record RecipeItemRespDTO(
        Long recipeId,
        String title,
        @Schema(description = "封面访问 URL,由 file_id 解析,无封面为 null")
        String coverUrl,
        String summary,
        Integer defaultServing,
        Integer totalMinutes,
        Long difficultyId,
        Long categoryId,
        List<Long> tags,
        @Schema(description = "菜谱状态:1 草稿,2 已发布")
        Integer status,
        LocalDateTime publishTime,
        String authorNickname) {
}
