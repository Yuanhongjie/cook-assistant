package com.assistant.cook.controller.file;
import com.assistant.cook.common.auth.JwtTokenProvider;
import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.dto.file.FileUploadRespDTO;
import com.assistant.cook.errorcode.FileErrorCode;
import com.assistant.cook.service.FileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import java.nio.charset.StandardCharsets;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
/**
 * 文件上传接口测试:约定 HTTP 一律 200,错误语义由返回体 code 表达。
 */
@SpringBootTest
@AutoConfigureMockMvc
class FileControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private FileService fileService;
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    /** /file 不在白名单,测试请求统一携带合法 token 以通过鉴权 */
    private MockHttpServletRequestBuilder withAuth(MockHttpServletRequestBuilder builder) {
        return builder.header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtTokenProvider.createToken(1L, 2L));
    }
    /** 构建带 file part 与 bizType 的上传请求,visibility 走缺省 public */
    private MockHttpServletRequestBuilder uploadRequest() {
        return multipart("/file")
                .file(new MockMultipartFile("file", "cover.jpg", MediaType.IMAGE_JPEG_VALUE,
                        "fake-image-bytes".getBytes(StandardCharsets.UTF_8)))
                .param("bizType", "recipe_cover");
    }
    @Test
    void uploadReturnsCodeZeroWithFields() throws Exception {
        given(fileService.upload(any(), any(), any())).willReturn(
                new FileUploadRespDTO(101L, "http://localhost:8090/files/recipe/cover.jpg", "public", "image/jpeg", 2048L));
        mockMvc.perform(withAuth(uploadRequest()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.fileId").value(101))
                .andExpect(jsonPath("$.data.url").value("http://localhost:8090/files/recipe/cover.jpg"))
                .andExpect(jsonPath("$.data.visibility").value("public"))
                .andExpect(jsonPath("$.data.contentType").value("image/jpeg"))
                .andExpect(jsonPath("$.data.size").value(2048));
    }
    @Test
    void uploadWithoutTokenReturns401() throws Exception {
        mockMvc.perform(multipart("/file").param("bizType", "recipe_cover"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.data").isEmpty());
    }
    @Test
    void uploadUnsupportedTypeReturns80003() throws Exception {
        given(fileService.upload(any(), any(), any()))
                .willThrow(new BusinessException(FileErrorCode.FILE_TYPE_UNSUPPORTED));
        mockMvc.perform(withAuth(uploadRequest()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(80003))
                .andExpect(jsonPath("$.message").value("类型不支持(白名单外)"))
                .andExpect(jsonPath("$.data").isEmpty());
    }
    @Test
    void uploadMissingFilePartReturns400() throws Exception {
        // 只带 bizType 不带 file part;携带合法 token 先过拦截器,缺失 part 的校验发生在控制器绑定阶段
        mockMvc.perform(withAuth(multipart("/file").param("bizType", "recipe_cover")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.data").isEmpty());
    }
}
