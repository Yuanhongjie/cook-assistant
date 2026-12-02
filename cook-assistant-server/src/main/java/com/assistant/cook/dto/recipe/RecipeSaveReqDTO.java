package com.assistant.cook.dto.recipe;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * 菜谱保存请求(创建草稿与更新共用):整体覆盖语义,明细列表为最终态。
 */
public record RecipeSaveReqDTO(
        @NotBlank(message = "标题不能为空") @Size(max = 64, message = "标题最长 64 字") String title,
        @Size(max = 500, message = "简介最长 500 字") String summary,
        Long coverFileId,
        Integer defaultServing,
        Integer totalMinutes,
        Long difficultyId,
        Long categoryId,
        List<Long> tagIds,
        @Size(max = 1000, message = "补充说明最长 1000 字") String tips,
        @Valid List<IngredientItem> ingredients,
        @Valid List<ToolItem> tools,
        @Valid List<StepItem> steps) {

    /** 原料项:用量为展示文本(如"2个/适量"),unitId 可空 */
    public record IngredientItem(
            @NotBlank(message = "原料名称不能为空") @Size(max = 64, message = "原料名称最长 64 字") String name,
            @Size(max = 32, message = "用量最长 32 字") String amount,
            Long unitId,
            Long typeId) {
    }

    /** 工具项:名称为自由文本 */
    public record ToolItem(
            @NotBlank(message = "工具名称不能为空") @Size(max = 64, message = "工具名称最长 64 字") String toolName) {
    }

    /** 步骤项:描述必填,图片与耗时可空 */
    public record StepItem(
            @NotBlank(message = "步骤描述不能为空") @Size(max = 1000, message = "步骤描述最长 1000 字") String description,
            Long imageFileId,
            Integer minutes,
            @Size(max = 64, message = "占用工具名称最长 64 字") String toolName) {
    }
}
