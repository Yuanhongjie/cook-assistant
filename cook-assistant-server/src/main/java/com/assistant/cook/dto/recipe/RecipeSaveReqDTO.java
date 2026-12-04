package com.assistant.cook.dto.recipe;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * 菜谱保存请求(创建草稿与更新共用):整体覆盖语义,明细列表为最终态。
 * 明细项为独立顶级类(IngredientItemDTO 等):它们同时是明细服务 replaceForRecipe 的入参,不止本 DTO 使用。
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
        @Valid List<IngredientItemDTO> ingredients,
        @Valid List<ToolItemDTO> tools,
        @Valid List<StepItemDTO> steps) {
}
