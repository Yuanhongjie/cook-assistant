package com.assistant.cook.dto.recipe;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 菜谱列表项响应(分页摘要):不含明细;tags 为标签字典 id 列表;图片出参一律为文件 id,由前端图片组件加载。
 */
public record RecipeItemRespDTO(
        Long recipeId,
        String title,
        @Schema(description = "封面图片文件 id,由前端图片组件按 id 加载,无封面为 null")
        Long coverFileId,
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
