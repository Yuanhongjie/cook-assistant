package com.assistant.cook.util;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * 业务编码字符串工具:编码列表的拆分与归一化。
 * 归一化规则:去空格、跳过空段、去重且保持顺序。
 */
public final class CodeUtils {

    private CodeUtils() {
    }

    /**
     * @description 归一化编码集合;null 入参返回空列表
     * @param codes 编码集合,元素可为 null
     * @return 归一化后的不可变列表:去空格、跳过空段、去重且保持顺序
     */
    public static List<String> normalize(Collection<String> codes) {
        if (codes == null) {
            return List.of();
        }
        return codes.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(code -> !code.isEmpty())
                .distinct()
                .toList();
    }

    /**
     * @description 按逗号拆分编码串并归一化,如 " a , b,,c,a " → [a, b, c]
     * @param joined 逗号分隔的编码串
     * @return 归一化后的不可变列表;null 入参返回空列表
     */
    public static List<String> split(String joined) {
        if (joined == null) {
            return List.of();
        }
        return normalize(Arrays.asList(joined.split(",")));
    }
}
