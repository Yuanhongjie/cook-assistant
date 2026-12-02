package com.assistant.cook.common.exception;

import com.assistant.cook.common.auth.JwtTokenProvider;
import com.assistant.cook.common.result.ApiResponse;
import com.assistant.cook.common.result.CommonErrorCode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * {@link GlobalExceptionHandler} 各异常场景的 MockMvc 测试。
 * 约定:HTTP 一律 200,错误语义由返回体 code 表达。
 */
@SpringBootTest
@AutoConfigureMockMvc
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    /** 拦截器已默认启用,测试请求统一携带合法 token 以通过鉴权 */
    private MockHttpServletRequestBuilder withAuth(MockHttpServletRequestBuilder builder) {
        return builder.header("Authorization", "Bearer " + jwtTokenProvider.createToken(1L, 2L));
    }

    /** 仅测试用:提供能触发各类异常的端点,不进入生产代码 */
    @TestConfiguration
    static class TestEndpointsConfig {

        @Bean
        ExceptionTestController exceptionTestController() {
            return new ExceptionTestController();
        }
    }

    @RestController
    static class ExceptionTestController {

        /** 校验用请求体 */
        record EchoRequest(@NotBlank(message = "名称不能为空") String name) {
        }

        @PostMapping("/test/echo")
        public ApiResponse<String> echo(@Valid @RequestBody EchoRequest request) {
            return ApiResponse.ok(request.name());
        }

        @GetMapping("/test/business")
        public ApiResponse<Void> business() {
            throw new BusinessException(CommonErrorCode.NOT_FOUND, "菜谱不存在");
        }

        @GetMapping("/test/unknown")
        public ApiResponse<Void> unknown() {
            throw new IllegalStateException("模拟未预期异常");
        }
    }

    @Test
    void businessExceptionShouldReturnItsCodeAndMessage() throws Exception {
        mockMvc.perform(withAuth(get("/test/business")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message").value("菜谱不存在"))
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    void invalidBodyShouldReturnBadRequestWithFieldMessage() throws Exception {
        mockMvc.perform(withAuth(post("/test/echo"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("名称不能为空"));
    }

    @Test
    void malformedJsonShouldReturnBadRequest() throws Exception {
        mockMvc.perform(withAuth(post("/test/echo"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("not-json"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    void missingParameterShouldReturnBadRequest() throws Exception {
        // name 为必填字段,传空对象时反序列化成功但 @NotBlank 校验失败
        mockMvc.perform(withAuth(post("/test/echo"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("名称不能为空"));
    }

    @Test
    void unexpectedExceptionShouldReturnInternalServerError() throws Exception {
        mockMvc.perform(withAuth(get("/test/unknown")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("系统繁忙,请稍后重试"));
    }

    @Test
    void unmappedPathShouldReturnNotFound() throws Exception {
        mockMvc.perform(withAuth(get("/test/no-such-path")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message").value("资源不存在"));
    }

    @Test
    void wrongMethodShouldReturnMethodNotAllowed() throws Exception {
        mockMvc.perform(post("/test/business"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(405))
                .andExpect(jsonPath("$.message").value("请求方法不支持"));
    }

    @Test
    void unsupportedContentTypeShouldReturnUnsupportedMediaType() throws Exception {
        mockMvc.perform(withAuth(post("/test/echo"))
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("name=张三"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(415))
                .andExpect(jsonPath("$.message").value("请求 Content-Type 不支持"));
    }

    @Test
    void maxUploadSizeMapsTo80002() {
        // multipart 超限在容器解析阶段抛出,MockMvc 无法便捷构造,直接 new 异常调 handler 验证映射
        ApiResponse<Void> response = new GlobalExceptionHandler()
                .handleMaxUploadSize(new MaxUploadSizeExceededException(10 * 1024 * 1024));
        assertEquals(80002, response.getCode());
        assertEquals("超过大小限制", response.getMessage());
        assertNull(response.getData());
    }

    @Test
    void missingPartMapsTo400() {
        ApiResponse<Void> response = new GlobalExceptionHandler()
                .handleMissingRequestPart(new MissingServletRequestPartException("file"));
        assertEquals(400, response.getCode());
        assertTrue(response.getMessage().contains("file"));
    }
}
