package com.assistant.cook.common.enums;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
/**
 * 存储类型枚举纯单测:重点守护注解装配常量(LOCAL_VALUE / MINIO_VALUE)与 fromName 解析不漂移——
 * 常量写错不会编译报错,只会在运行期导致条件装配失配,必须靠本测试兜底。
 */
class StorageTypeEnumsTest {
    @Test
    void configValueConstantsResolveBackToMatchingEnum() {
        assertEquals(StorageTypeEnums.LOCAL, StorageTypeEnums.fromName(StorageTypeEnums.LOCAL_VALUE),
                "LOCAL_VALUE 常量应解析回 LOCAL");
        assertEquals(StorageTypeEnums.MINIO, StorageTypeEnums.fromName(StorageTypeEnums.MINIO_VALUE),
                "MINIO_VALUE 常量应解析回 MINIO");
    }
    @Test
    void fromNameRejectsUnknownAndNull() {
        assertThrows(IllegalArgumentException.class, () -> StorageTypeEnums.fromName("oss"),
                "未知存储类型应抛 IllegalArgumentException");
        assertThrows(IllegalArgumentException.class, () -> StorageTypeEnums.fromName(null),
                "null 类型应抛 IllegalArgumentException");
    }
    @Test
    void fromValueRoundTripsAndUnknownReturnsNull() {
        for (StorageTypeEnums type : StorageTypeEnums.values()) {
            assertEquals(type, StorageTypeEnums.fromValue(type.value()),
                    "库表存储值应能反查回枚举: " + type);
        }
        assertEquals(null, StorageTypeEnums.fromValue(99), "未知库表存储值应返回 null 由调用方裁决");
    }
}
