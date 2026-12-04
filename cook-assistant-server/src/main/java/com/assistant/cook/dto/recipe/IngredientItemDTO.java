package com.assistant.cook.dto.recipe;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 菜谱保存请求-原料项:用量为展示文本(如"2个/适量"),unitId 可空。
 */
public record IngredientItemDTO(
        @NotBlank(message = "原料名称不能为空") @Size(max = 64, message = "原料名称最长 64 字") String name,
        @Size(max = 32, message = "用量最长 32 字") String amount,
        Long unitId,
        Long typeId) {
}
