package com.assistant.cook.dto.recipe;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 菜谱详情-步骤视图:序号连续从 1 开始,按 stepNo 升序返回。
 */
public record StepViewDTO(Integer stepNo, String description,
                          @Schema(description = "步骤图图片文件 id,由前端图片组件按 id 加载,无图为 null")
                          Long imageFileId, Integer minutes, String toolName) {
}
