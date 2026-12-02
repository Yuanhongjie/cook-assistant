package com.assistant.cook.dto.recipe;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 菜谱详情响应:主表全量 + 四组明细;图片字段为服务端生成的访问 URL(存的是 file_id)。
 */
public record RecipeDetailRespDTO(
        Long recipeId,
        String title,
        String coverUrl,
        String summary,
        Integer defaultServing,
        Integer totalMinutes,
        Long difficultyId,
        Long categoryId,
        List<Long> tagIds,
        String tips,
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

    /** 步骤视图:imageUrl 由 imageFileId 解析,查不到或非公开时为 null */
    public record StepView(Integer stepNo, String description, String imageUrl, Integer minutes, String toolName) {
    }
}
