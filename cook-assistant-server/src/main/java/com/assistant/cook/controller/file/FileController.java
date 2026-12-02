package com.assistant.cook.controller.file;
import com.assistant.cook.common.enums.DownloadTargetTypeEnums;
import com.assistant.cook.common.result.ApiResponse;
import com.assistant.cook.dto.DownloadTargetDTO;
import com.assistant.cook.dto.file.FileDownloadDecisionDTO;
import com.assistant.cook.dto.file.FileUploadRespDTO;
import com.assistant.cook.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
/**
 * 文件接口:上传走统一返回体,HTTP 一律 200、错误语义由返回体 code 表达;
 * 下载是二进制端点例外,成功路径直写响应头不套返回体,失败由全局异常处理器落 JSON。
 */
@RestController
@Tag(name = "文件", description = "文件上传与下载")
public class FileController {
    private final FileService fileService;
    public FileController(FileService fileService) {
        this.fileService = fileService;
    }
    /**
     * @description 上传文件:真实格式以内容魔数判定,与扩展名和客户端 Content-Type 无关;校验不通过返回 80001~80007 段业务码
     * @param bizType 业务用途,recipe_cover / recipe_step / user_avatar
     * @param visibility 访问策略,public / private,缺省 public
     * @return 上传响应,含文件 id、访问 URL 与探测出的内容元信息
     */
    @Operation(summary = "上传文件", description = "真实格式以内容魔数判定,与扩展名和客户端 Content-Type 无关;校验不通过返回 80001~80007 段业务码")
    @PostMapping("/file")
    public ApiResponse<FileUploadRespDTO> upload(@RequestParam("file") MultipartFile file,
            @Parameter(description = "业务用途:recipe_cover / recipe_step / user_avatar")
            @RequestParam("bizType") String bizType,
            @Parameter(description = "访问策略:public / private,缺省 public")
            @RequestParam(value = "visibility", required = false, defaultValue = "public") String visibility) {
        return ApiResponse.ok(fileService.upload(file, bizType, visibility));
    }
    /**
     * @description 下载文件:响应方式由决策目标类型决定——REDIRECT 302 到直链(公开稳定直链或 MinIO 预签名 URL),
     * X_ACCEL_REDIRECT 经 X-Accel-Redirect 由 nginx 发送字节流,应用进程不落字节
     * @param fileId 文件 id
     * @throws BusinessException 文件不存在(80009)或无权访问该私有文件(80008),经全局异常处理器转返回体 code
     */
    @Operation(summary = "下载文件", description = "响应方式由存储决策决定:公开文件 302 到直链(稳定直链或 MinIO 预签名 URL),私有文件经 nginx X-Accel-Redirect 内部跳转发流,应用进程不落字节;失败为 JSON 返回体:80008 无权访问私有文件 / 80009 文件不存在")
    @GetMapping("/file/{fileId}/download")
    public void download(@PathVariable("fileId") Long fileId, HttpServletResponse response) {
        FileDownloadDecisionDTO decision = fileService.download(fileId);
        DownloadTargetDTO target = decision.target();
        if (target.type() == DownloadTargetTypeEnums.REDIRECT) {
            response.setStatus(HttpServletResponse.SC_FOUND);
            response.setHeader(HttpHeaders.LOCATION, target.value());
            return;
        }
        response.setStatus(HttpServletResponse.SC_OK);
        response.setHeader("X-Accel-Redirect", target.value());
        response.setContentType(decision.contentType());
        if (decision.originalName() != null) {
            // RFC 5987 空格必须是 %20,而 URLEncoder.encode 按表单编码给 +,encode 后统一回填
            String encodedName = URLEncoder.encode(decision.originalName(), StandardCharsets.UTF_8).replace("+", "%20");
            response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedName);
        }
    }
}
