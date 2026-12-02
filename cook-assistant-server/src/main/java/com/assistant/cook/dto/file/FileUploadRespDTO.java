package com.assistant.cook.dto.file;

import com.assistant.cook.entity.FileMetaDO;
import com.assistant.cook.enums.FileVisibilityEnums;

/**
 * 文件上传响应:落库元数据 id、访问 URL、访问策略与魔数判定出的内容元信息。
 */
public record FileUploadRespDTO(Long id, String url, String visibility, String contentType, long size) {

    /**
     * @description 由落库后的文件元数据组装上传响应
     * @param meta 落库后的文件元数据(含回填主键)
     * @param url 访问 URL
     * @return 上传响应 DTO
     */
    public static FileUploadRespDTO from(FileMetaDO meta, String url) {
        return new FileUploadRespDTO(meta.getId(), url,
                FileVisibilityEnums.fromValue(meta.getVisibility()).param(), meta.getContentType(), meta.getFileSize());
    }
}
