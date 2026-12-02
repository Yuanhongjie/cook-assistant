package com.assistant.cook.common.enums;

/**
 * 存储后端类型:库表存储值、配置字符串解析与条件装配取值的唯一来源。
 */
public enum StorageTypeEnums {

    /** 本地磁盘 */
    LOCAL(1),

    /** MinIO 对象存储 */
    MINIO(2);

    /**
     * file.storage.type 配置取值:注解属性(@ConditionalOnProperty havingValue)只接受编译期常量,
     * 无法引用枚举实例,故以 String 常量随枚举暴露;与 fromName 解析结果的一致性由 StorageTypeEnumsTest 守护。
     */
    public static final String LOCAL_VALUE = "local";
    public static final String MINIO_VALUE = "minio";

    private final int value;

    StorageTypeEnums(int value) {
        this.value = value;
    }

    /**
     * @description 取库表存储值
     * @return 库表存储值,local=1、minio=2
     */
    public int value() {
        return value;
    }

    /**
     * @description 按库表存储值反查存储类型
     * @param value 库表存储值
     * @return 匹配的枚举;未知值(脏数据)返回 null,调用方必须自行裁决 null(转业务错误码或按行跳过),不可直接传入策略工厂
     */
    public static StorageTypeEnums fromValue(int value) {
        for (StorageTypeEnums type : values()) {
            if (type.value == value) {
                return type;
            }
        }
        return null;
    }

    /**
     * @description 按配置字符串解析存储类型
     * @param name 配置中的类型字符串,取值为 LOCAL_VALUE / MINIO_VALUE
     * @return 匹配的枚举
     * @throws IllegalArgumentException name 为 null 或未知值
     */
    public static StorageTypeEnums fromName(String name) {
        if (name == null) {
            throw new IllegalArgumentException("存储类型不能为 null");
        }
        switch (name) {
            case LOCAL_VALUE:
                return LOCAL;
            case MINIO_VALUE:
                return MINIO;
            default:
                throw new IllegalArgumentException("未知存储类型: " + name);
        }
    }
}
