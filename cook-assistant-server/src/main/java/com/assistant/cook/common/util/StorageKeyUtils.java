package com.assistant.cook.common.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * 对象键生成器:单点保证对象键格式为 前缀/yyyy/MM/dd/32位小写hex.扩展名,
 * 日期目录便于按天归档;前缀由调用方给定(文件模块传访问策略的 keyPrefix)。
 */
public final class StorageKeyUtils {

    /** 日期目录段格式 */
    private static final DateTimeFormatter DATE_DIR = DateTimeFormatter.ofPattern("yyyy/MM/dd");

    /** 合法扩展名:1~8 位小写字母或数字 */
    private static final Pattern EXT_PATTERN = Pattern.compile("[a-z0-9]{1,8}");

    private StorageKeyUtils() {
    }

    /**
     * @description 生成全局唯一的对象键
     * @param keyPrefix 对象键前缀(如 public / private),决定归档顶层目录
     * @param ext 文件扩展名(不含点)
     * @return 形如 public/2026/12/02/<32位小写hex>.jpg 的对象键
     * @throws IllegalArgumentException keyPrefix 为 null 或空白,或 ext 不匹配 [a-z0-9]{1,8}
     */
    public static String build(String keyPrefix, String ext) {
        if (keyPrefix == null || keyPrefix.isBlank()) {
            throw new IllegalArgumentException("对象键前缀不能为空");
        }
        if (ext == null || !EXT_PATTERN.matcher(ext).matches()) {
            throw new IllegalArgumentException("非法扩展名: " + ext + "(须匹配 [a-z0-9]{1,8})");
        }
        return keyPrefix + "/" + LocalDate.now().format(DATE_DIR) + "/"
                + UUID.randomUUID().toString().replace("-", "") + "." + ext;
    }
}
