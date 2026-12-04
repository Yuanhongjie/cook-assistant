package com.assistant.cook.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Value;

import java.util.List;

/**
 * 通用分页返回体:构造器私有,统一经 {@link #of} 组装,外部不可 new;不携带 ORM 类型依赖,
 * ORM 分页结果到本类的转换入口在 service 基类(基类方法从分页对象取骨架后调本工厂)。
 *
 * @param <T> 当前页数据类型
 */
@Value
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Schema(description = "通用分页返回体")
public class PageRespDTO<T> {

    @Schema(description = "当前页数据列表,可能为空列表")
    List<T> list;

    @Schema(description = "符合条件的总条数")
    long total;

    @Schema(description = "当前页码,从 1 开始")
    long pageNum;

    @Schema(description = "每页条数")
    long pageSize;

    /**
     * @description 按字段值组装分页响应,仅供 service 基类转换入口调用
     * @return 分页响应体
     */
    public static <T> PageRespDTO<T> of(List<T> list, long total, long pageNum, long pageSize) {
        return new PageRespDTO<>(list, total, pageNum, pageSize);
    }
}
