package com.assistant.cook.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * 通用分页返回体:由 service 层从 ORM Page 转换,禁止接口直接返回 Page 对象。
 *
 * @param <T> 当前页数据类型
 */
@Schema(description = "通用分页返回体")
public record PageRespDTO<T>(

        @Schema(description = "当前页数据列表,可能为空列表")
        List<T> list,

        @Schema(description = "符合条件的总条数")
        long total,

        @Schema(description = "当前页码,从 1 开始")
        long pageNum,

        @Schema(description = "每页条数")
        long pageSize) {
}
