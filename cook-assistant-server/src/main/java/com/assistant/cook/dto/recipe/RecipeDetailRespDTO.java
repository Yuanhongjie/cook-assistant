package com.assistant.cook.dto.recipe;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 菜谱详情响应:主表全量 + 四组明细;图片字段为服务端生成的访问 URL(存的是 file_id)。
 */
public record RecipeDetailRespDTO(
        Long recipeId,
        String title,
        @Schema(description = "封面访问 URL,由 file_id 解析,无封面为 null")
        String coverUrl,
        String summary,
        Integer defaultServing,
        Integer totalMinutes,
        Long difficultyId,
        Long categoryId,
        List<Long> tagIds,
        String tips,
        @Schema(description = "菜谱状态:1 草稿,2 已发布")
        Integer status,
        LocalDateTime publishTime,
        String authorNickname,
        List<IngredientView> ingredients,
        List<ToolView> tools,
        List<StepView> steps) {

    /** 原料视图 */
    public record IngredientView(String name, String amount, Long unitId, Long typeId) {
    }

    /** 工具视图 */
    public record ToolView(String toolName) {
    }

    /** 步骤视图 */
    public record StepView(Integer stepNo, String description,
                           @Schema(description = "步骤图访问 URL,由 imageFileId 解析,查不到或非公开时为 null")
                           String imageUrl, Integer minutes, String toolName) {
    }
}
