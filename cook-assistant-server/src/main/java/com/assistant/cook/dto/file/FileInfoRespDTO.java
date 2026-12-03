package com.assistant.cook.dto.file;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 文件元信息响应:供前端在下载文件内容前获取元数据(如图片宽高),以预先确定展示布局
 */
@Schema(description = "文件元信息")
public record FileInfoRespDTO(
        Long fileId,
        @Schema(description = "图片宽,单位像素;非图片文件或无扩展属性时为 null")
        Integer width,
        @Schema(description = "图片高,单位像素;非图片文件或无扩展属性时为 null")
        Integer height) {
}
