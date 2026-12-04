package com.assistant.cook.dto.recipe;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 菜谱保存请求-工具项:名称为自由文本。
 */
public record ToolItemDTO(
        @NotBlank(message = "工具名称不能为空") @Size(max = 64, message = "工具名称最长 64 字") String toolName) {
}
