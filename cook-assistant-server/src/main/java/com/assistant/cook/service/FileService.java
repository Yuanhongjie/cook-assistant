package com.assistant.cook.service;
import com.assistant.cook.dto.file.FileDownloadDecisionDTO;
import com.assistant.cook.dto.file.FileUploadRespDTO;
import org.springframework.web.multipart.MultipartFile;
import java.util.Collection;
import java.util.Map;
/**
 * 文件服务:上传编排(校验 → 生成对象键 → 写存储 → 落元数据 → 落库失败补偿)
 * 与公开直链解析、下载决策;文件内容真实格式以魔数判定为准,不信任扩展名与客户端 Content-Type。
 */
public interface FileService {
    /**
     * @description 上传文件:按内容魔数判定格式并过白名单,生成对象键写入存储后落元数据;落库失败补偿删除已写对象
     * @param bizType 业务用途,recipe_cover / recipe_step / user_avatar
     * @param visibility 访问策略,public / private,空白缺省 public
     * @return 上传响应,含文件 id、访问 URL 与探测出的内容元信息
     * @throws BusinessException 80001 文件为空;80002 超过大小上限;80003 类型不在白名单;80005 业务用途不合法;
     * 80006 访问策略不合法;80007 存储写入或元数据落库失败
     */
    FileUploadRespDTO upload(MultipartFile file, String bizType, String visibility);
    /**
     * @description 取单个公开文件的直链 URL,按元数据行的存储类型分发解析
     * @return 直链 URL;文件不存在或非公开时为 null
     */
    String publicUrl(Long fileId);
    /**
     * @description 批量取公开文件直链 URL,按元数据行的存储类型分发解析
     * @param fileIds 文件 id 集合
     * @return 每个入参 id 恰好一个条目且保持入参顺序;非公开或不存在文件的条目值为 null
     */
    Map<Long, String> publicUrls(Collection<Long> fileIds);
    /**
     * @description 取文件下载决策:响应方式由 target.type 表达(REDIRECT 302 直链 / 预签名,X_ACCEL_REDIRECT 经 nginx 内部跳转),私有文件仅上传人可取
     * @return 下载决策
     * @throws BusinessException 80009 文件不存在或已逻辑删除;80008 非上传人访问私有文件
     */
    FileDownloadDecisionDTO download(Long fileId);
}
