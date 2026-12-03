package com.assistant.cook.controller.file;
import com.assistant.cook.common.enums.DownloadTargetTypeEnums;
import com.assistant.cook.common.result.ApiResponse;
import com.assistant.cook.dto.DownloadTargetDTO;
import com.assistant.cook.dto.file.FileDownloadDecisionDTO;
import com.assistant.cook.dto.file.FileInfoRespDTO;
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
@RestController
@Tag(name = "文件", description = "文件上传、下载与元信息查询")
public class FileController {
    private final FileService fileService;
    public FileController(FileService fileService) {
        this.fileService = fileService;
    }
    @Operation(summary = "上传文件", description = "真实格式以内容魔数判定,与扩展名和客户端 Content-Type 无关")
    @PostMapping("/file")
    public ApiResponse<FileUploadRespDTO> upload(@RequestParam("file") MultipartFile file,
            @Parameter(description = "业务用途:recipe_cover / recipe_step / user_avatar")
            @RequestParam("bizType") String bizType,
            @Parameter(description = "访问策略:public / private,缺省 public")
            @RequestParam(value = "visibility", required = false, defaultValue = "public") String visibility) {
        return ApiResponse.ok(fileService.upload(file, bizType, visibility));
    }
    @Operation(summary = "下载文件", description = "响应方式由存储决策决定:公开文件 302 到直链(稳定直链或 MinIO 预签名 URL),私有文件经 nginx X-Accel-Redirect 内部跳转发流,应用进程不落字节;失败为 JSON 返回体")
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
    @Operation(summary = "取文件信息", description = "返回文件元数据:图片含宽高(像素),前端可先据此确定展示布局再发起下载;非图片文件或无扩展属性时宽高为 null")
    @GetMapping("/file/{fileId}/info")
    public ApiResponse<FileInfoRespDTO> info(@PathVariable("fileId") Long fileId) {
        return ApiResponse.ok(fileService.info(fileId));
    }
}
