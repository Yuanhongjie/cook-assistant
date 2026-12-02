package com.assistant.cook.common.dto;

import java.util.List;

/**
 * 通用分页返回体:由 service 层从 ORM Page 转换,禁止接口直接返回 Page 对象。
 *
 * @param <T> 当前页数据类型
 */
public record PageRespDTO<T>(List<T> list, long total, long pageNum, long pageSize) {
}
