package com.assistant.cook.dto.recipe;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 菜谱详情响应:主表全量 + 四组明细;图片出参一律为文件 id,由前端图片组件加载。
 */
public record RecipeDetailRespDTO(
        Long recipeId,
        String title,
        @Schema(description = "封面图片文件 id,由前端图片组件按 id 加载,无封面为 null")
        Long coverFileId,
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
                           @Schema(description = "步骤图图片文件 id,由前端图片组件按 id 加载,无图为 null")
                           Long imageFileId, Integer minutes, String toolName) {
    }
}
