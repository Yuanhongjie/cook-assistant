package com.assistant.cook.dto.recipe;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 菜谱列表项响应(分页摘要):不含明细;图片出参一律为文件 id,由前端图片组件加载。
 * tags 由 service 按菜谱 id 批量组装后经 {@link #withTags(List)} 回填,SQL 直出时本字段为 null。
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

    /**
     * @description 返回仅替换 tags 的副本:record 不可变,标签组装只能以副本替换
     * @param tags 标签字典 id 列表
     * @return 替换 tags 后的副本
     */
    public RecipeItemRespDTO withTags(List<Long> tags) {
        return new RecipeItemRespDTO(recipeId, title, coverFileId, summary, defaultServing,
                totalMinutes, difficultyId, categoryId, tags, status, publishTime, authorNickname);
    }
}
