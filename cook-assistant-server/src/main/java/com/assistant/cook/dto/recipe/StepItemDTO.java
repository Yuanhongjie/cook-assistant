package com.assistant.cook.dto.recipe;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 菜谱保存请求-步骤项:描述必填,图片与耗时可空。
 */
public record StepItemDTO(
        @NotBlank(message = "步骤描述不能为空") @Size(max = 1000, message = "步骤描述最长 1000 字") String description,
        Long imageFileId,
        Integer minutes,
        @Size(max = 64, message = "占用工具名称最长 64 字") String toolName) {
}
