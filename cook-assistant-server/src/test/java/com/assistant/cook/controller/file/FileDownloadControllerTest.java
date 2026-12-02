package com.assistant.cook.controller.file;
import com.assistant.cook.common.auth.JwtTokenProvider;
import com.assistant.cook.common.enums.DownloadTargetTypeEnums;
import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.dto.DownloadTargetDTO;
import com.assistant.cook.dto.file.FileDownloadDecisionDTO;
import com.assistant.cook.errorcode.FileErrorCode;
import com.assistant.cook.service.FileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
/**
 * 文件下载接口测试:公开文件 302 到存储直链,私有文件经 X-Accel-Redirect 交由 nginx 发流;
 * 成功路径不套统一返回体,失败由全局异常处理器落 JSON,未登录由登录拦截器拦下。
 */
@SpringBootTest
@AutoConfigureMockMvc
class FileDownloadControllerTest {
    /** 测试用文件 id,URL 与 mock 打桩使用同一值,固化路径变量透传 service 的契约 */
    private static final long FILE_ID = 7L;
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private FileService fileService;
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    /** /file/{fileId}/download 不在白名单,带鉴权请求统一携带合法 token 以通过登录拦截器 */
    private MockHttpServletRequestBuilder withAuth(MockHttpServletRequestBuilder builder) {
        return builder.header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtTokenProvider.createToken(1L, 2L));
    }
    @Test
    void downloadWithoutTokenReturns401() throws Exception {
        mockMvc.perform(get("/file/{fileId}/download", FILE_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(401))
                .andExpect(jsonPath("$.data").isEmpty());
    }
    @Test
    void downloadDeniedReturns80008() throws Exception {
        given(fileService.download(FILE_ID))
                .willThrow(new BusinessException(FileErrorCode.FILE_ACCESS_DENIED));
        mockMvc.perform(withAuth(get("/file/{fileId}/download", FILE_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(80008))
                .andExpect(jsonPath("$.message").value("无权访问该私有文件"))
                .andExpect(jsonPath("$.data").isEmpty());
    }
    @Test
    void downloadMissingReturns80009() throws Exception {
        given(fileService.download(FILE_ID))
                .willThrow(new BusinessException(FileErrorCode.FILE_NOT_FOUND));
        mockMvc.perform(withAuth(get("/file/{fileId}/download", FILE_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(80009))
                .andExpect(jsonPath("$.message").value("文件不存在或已删除"))
                .andExpect(jsonPath("$.data").isEmpty());
    }
    @Test
    void downloadPublicReturns302ToPublicUrl() throws Exception {
        given(fileService.download(FILE_ID)).willReturn(new FileDownloadDecisionDTO(
                "image/jpeg", "cover.jpg",
                new DownloadTargetDTO(DownloadTargetTypeEnums.REDIRECT, "https://cdn.example.com/recipe/cover.jpg")));
        mockMvc.perform(withAuth(get("/file/{fileId}/download", FILE_ID)))
                .andExpect(status().isFound())
                .andExpect(header().string(HttpHeaders.LOCATION, "https://cdn.example.com/recipe/cover.jpg"));
    }
    @Test
    void downloadPrivatePresignedReturns302ToPresignedUrl() throws Exception {
        // 分发只看 target.type 不看公私:私有 + MinIO 预签名同为 REDIRECT,应与公开直链同一 302 形态
        given(fileService.download(FILE_ID)).willReturn(new FileDownloadDecisionDTO(
                "image/jpeg", "cover.jpg",
                new DownloadTargetDTO(DownloadTargetTypeEnums.REDIRECT,
                        "http://minio.local:9000/cook/private/a.jpg?X-Amz-Signature=abc")));
        mockMvc.perform(withAuth(get("/file/{fileId}/download", FILE_ID)))
                .andExpect(status().isFound())
                .andExpect(header().string(HttpHeaders.LOCATION,
                        "http://minio.local:9000/cook/private/a.jpg?X-Amz-Signature=abc"));
    }
    @Test
    void downloadPrivateReturns200WithXAccelHeader() throws Exception {
        given(fileService.download(FILE_ID)).willReturn(new FileDownloadDecisionDTO(
                "image/jpeg", "晚餐食谱.jpg",
                new DownloadTargetDTO(DownloadTargetTypeEnums.X_ACCEL_REDIRECT, "/_protected/recipe/cover.jpg")));
        mockMvc.perform(withAuth(get("/file/{fileId}/download", FILE_ID)))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Accel-Redirect", "/_protected/recipe/cover.jpg"))
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, "image/jpeg"))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''%E6%99%9A%E9%A4%90%E9%A3%9F%E8%B0%B1.jpg"))
                .andExpect(content().string(""));
    }
    @Test
    void downloadPrivateNullOriginalNameOmitsContentDisposition() throws Exception {
        // brief 接口行为「originalName 为 null 时省略 Content-Disposition 头」的补断言用例,独立成测保证一测一行为
        given(fileService.download(FILE_ID)).willReturn(new FileDownloadDecisionDTO(
                "application/pdf", null,
                new DownloadTargetDTO(DownloadTargetTypeEnums.X_ACCEL_REDIRECT, "/_protected/recipe/doc.pdf")));
        mockMvc.perform(withAuth(get("/file/{fileId}/download", FILE_ID)))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Accel-Redirect", "/_protected/recipe/doc.pdf"))
                .andExpect(header().doesNotExist(HttpHeaders.CONTENT_DISPOSITION))
                .andExpect(content().string(""));
    }
    @Test
    void downloadPrivateSpacedNameUsesPercent20NotPlus() throws Exception {
        // RFC 5987 要求空格编为 %20;URLEncoder.encode 会给 +,控制器须在 encode 后回填 %20,否则 filename* 非法
        given(fileService.download(FILE_ID)).willReturn(new FileDownloadDecisionDTO(
                "image/jpeg", "菜 谱.jpg",
                new DownloadTargetDTO(DownloadTargetTypeEnums.X_ACCEL_REDIRECT, "/_protected/recipe/spaced.jpg")));
        mockMvc.perform(withAuth(get("/file/{fileId}/download", FILE_ID)))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''%E8%8F%9C%20%E8%B0%B1.jpg"));
    }
}
