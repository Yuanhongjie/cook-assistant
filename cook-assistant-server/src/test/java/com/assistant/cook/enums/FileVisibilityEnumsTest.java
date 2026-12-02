package com.assistant.cook.enums;
import com.assistant.cook.common.exception.BusinessException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
/**
 * 文件访问策略测试:覆盖缺省公开、合法参数解析、非法值错误码与键前缀不变量。
 */
class FileVisibilityEnumsTest {
    @Test
    void fromParamNullReturnsPublic() {
        assertEquals(FileVisibilityEnums.PUBLIC, FileVisibilityEnums.fromParam(null));
        assertEquals(FileVisibilityEnums.PUBLIC, FileVisibilityEnums.fromParam(""));
    }
    @Test
    void fromParamPrivateReturnsPrivate() {
        assertEquals(FileVisibilityEnums.PRIVATE, FileVisibilityEnums.fromParam("private"));
    }
    @Test
    void fromParamInvalidThrows80006() {
        BusinessException ex = assertThrows(BusinessException.class, () -> FileVisibilityEnums.fromParam("internal"));
        assertEquals(80006, ex.getCode());
    }
    @Test
    void keyPrefixMatchesParam() {
        assertEquals("public", FileVisibilityEnums.PUBLIC.param());
        assertEquals("public", FileVisibilityEnums.PUBLIC.keyPrefix());
        assertEquals("private", FileVisibilityEnums.PRIVATE.param());
        assertEquals("private", FileVisibilityEnums.PRIVATE.keyPrefix());
    }
    @Test
    void fromValueUnknownReturnsNull() {
        assertNull(FileVisibilityEnums.fromValue(999));
    }
}
