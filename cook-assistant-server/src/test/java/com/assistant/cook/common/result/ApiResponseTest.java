package com.assistant.cook.common.result;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * {@link ApiResponse} 工厂方法单元测试。
 */
class ApiResponseTest {

    @Test
    void okWithoutDataShouldReturnSuccessCodeAndNullData() {
        ApiResponse<Void> resp = ApiResponse.ok();
        assertEquals(0, resp.getCode());
        assertEquals("成功", resp.getMessage());
        assertNull(resp.getData());
    }

    @Test
    void okShouldCarryData() {
        ApiResponse<String> resp = ApiResponse.ok("pong");
        assertEquals(0, resp.getCode());
        assertEquals("成功", resp.getMessage());
        assertEquals("pong", resp.getData());
    }

    @Test
    void failWithErrorCodeShouldUseEnumCodeAndMessage() {
        ApiResponse<Void> resp = ApiResponse.fail(CommonErrorCode.BAD_REQUEST);
        assertEquals(400, resp.getCode());
        assertEquals("请求参数错误", resp.getMessage());
        assertNull(resp.getData());
    }

    @Test
    void failWithErrorCodeAndMessageShouldOverrideMessage() {
        ApiResponse<Void> resp = ApiResponse.fail(CommonErrorCode.BAD_REQUEST, "份数必须大于 0");
        assertEquals(400, resp.getCode());
        assertEquals("份数必须大于 0", resp.getMessage());
    }

    @Test
    void failWithCustomCodeShouldKeepCodeAndMessage() {
        ApiResponse<String> resp = ApiResponse.fail(10001, "用户不存在");
        assertEquals(10001, resp.getCode());
        assertEquals("用户不存在", resp.getMessage());
        assertNull(resp.getData());
    }
}
