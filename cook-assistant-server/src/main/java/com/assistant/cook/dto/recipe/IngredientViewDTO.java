package com.assistant.cook.dto.recipe;

/**
 * 菜谱详情-原料视图:名称 + 用量文本 + 单位/类型字典 id。
 */
public record IngredientViewDTO(String name, String amount, Long unitId, Long typeId) {
}
