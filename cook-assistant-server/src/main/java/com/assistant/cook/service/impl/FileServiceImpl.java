package com.assistant.cook.service.impl;

import com.assistant.cook.common.auth.UserContext;
import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.common.service.BaseService;
import com.assistant.cook.common.enums.DownloadTargetTypeEnums;
import com.assistant.cook.common.enums.FileFormatEnums;
import com.assistant.cook.common.storage.FileStorage;
import com.assistant.cook.common.util.FileTypeUtils;
import com.assistant.cook.common.util.StorageKeyUtils;
import com.assistant.cook.dto.DownloadTargetDTO;
import com.assistant.cook.dto.file.FileDownloadDecisionDTO;
import com.assistant.cook.dto.file.FileUploadRespDTO;
import com.assistant.cook.entity.FileMetaDO;
import com.assistant.cook.enums.FileBizTypeEnums;
import com.assistant.cook.enums.FileVisibilityEnums;
import com.assistant.cook.errorcode.FileErrorCode;
import com.assistant.cook.mapper.FileMetaMapper;
import com.assistant.cook.service.FileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 文件服务实现:上传按「校验 → 生成对象键 → 写存储 → 落元数据 → 补偿」编排,
 * 存储写入与落库非原子,落库失败必须补偿删除已写对象,防止存储残留孤儿文件;
 * 存储实现由配置条件装配为唯一 bean,本类直注 FileStorage 面向抽象编程;
 * storage_type 列仅作历史迁移依据,不参与运行时路由——切换存储后端前必须先迁移历史文件。
 * 实现要点:不加 @Transactional——写存储是事务外耗时 IO,单条元数据插入由补偿语义兜底。
 */
@Slf4j
@Service
public class FileServiceImpl extends BaseService<FileMetaMapper, FileMetaDO> implements FileService {

    /** 原始文件名落库截断长度,与 file_meta.original_name 列宽一致 */
    private static final int MAX_ORIGINAL_NAME_LENGTH = 255;

    /** 原始文件名剔除规则:路径分隔符与控制字符 */
    private static final String ILLEGAL_NAME_CHARS = "[/\\\\\\p{Cntrl}]";

    private final FileStorage storage;

    /** 上传大小上限(字节),由装配层从存储配置派生,业务不感知配置属性类 */
    private final long maxUploadBytes;

    public FileServiceImpl(FileStorage storage, long maxUploadBytes) {
        this.storage = storage;
        this.maxUploadBytes = maxUploadBytes;
    }

    @Override
    public FileUploadRespDTO upload(MultipartFile file, String bizType, String visibility) {
        byte[] bytes = readBytes(file);
        if (bytes.length == 0) {
            throw new BusinessException(FileErrorCode.FILE_EMPTY);
        }
        if (bytes.length > maxUploadBytes) {
            throw new BusinessException(FileErrorCode.FILE_TOO_LARGE);
        }
        FileFormatEnums format = FileTypeUtils.detect(bytes)
                .orElseThrow(() -> new BusinessException(FileErrorCode.FILE_TYPE_UNSUPPORTED));
        FileVisibilityEnums vis = FileVisibilityEnums.fromParam(visibility);
        FileBizTypeEnums biz = FileBizTypeEnums.fromParam(bizType);
        String key = StorageKeyUtils.build(vis.keyPrefix(), format.ext());
        storage.store(key, new ByteArrayInputStream(bytes), bytes.length, format.contentType());

        FileMetaDO meta = new FileMetaDO();
        meta.setStorageType(storage.type().value());
        meta.setStorageKey(key);
        meta.setVisibility(vis.value());
        meta.setOriginalName(sanitize(file.getOriginalFilename()));
        meta.setContentType(format.contentType());
        meta.setFileSize((long) bytes.length);
        meta.setBizType(biz.code());
        meta.setCreateBy(UserContext.requireUserId());
        try {
            mapper.insert(meta);
        } catch (DataAccessException e) {
            // 落库失败则已写对象成孤儿,先补偿删除再对外报错;根因 DataAccessException 需留堆栈供定位
            log.warn("文件元数据落库失败,补偿删除已写对象: key={}, fileId={}", key, meta.getId(), e);
            try {
                storage.delete(key);
            } catch (RuntimeException de) {
                // 补偿删除失败属预期分支,仅告警交由孤儿清理兜底,不得顶替落库失败根因向上抛
                log.warn("补偿删除已写对象失败,交由孤儿清理兜底: key={}, fileId={}, 失败原因: {}",
                        key, meta.getId(), de.getMessage(), de);
            }
            throw new BusinessException(FileErrorCode.STORAGE_WRITE_FAILED);
        }
        // 私有文件不提供直链,响应 url 为 null;公开文件返回存储实现拼接的直链
        String url = vis == FileVisibilityEnums.PUBLIC ? storage.publicUrl(key) : null;
        return FileUploadRespDTO.from(meta, url);
    }

    @Override
    public String publicUrl(Long fileId) {
        return toPublicUrl(findById(fileId));
    }

    @Override
    public Map<Long, String> publicUrls(Collection<Long> fileIds) {
        if (fileIds == null || fileIds.isEmpty()) {
            return Map.of();
        }
        Map<Long, FileMetaDO> metaById = mapper.selectBatchIds(fileIds).stream()
                .collect(Collectors.toMap(FileMetaDO::getId, Function.identity()));
        Map<Long, String> urls = new LinkedHashMap<>();
        for (Long fileId : fileIds) {
            urls.put(fileId, toPublicUrl(metaById.get(fileId)));
        }
        return urls;
    }

    @Override
    public FileDownloadDecisionDTO download(Long fileId) {
        FileMetaDO meta = requireById(fileId, FileErrorCode.FILE_NOT_FOUND);
        if (FileVisibilityEnums.fromValue(meta.getVisibility()) == FileVisibilityEnums.PUBLIC) {
            // 公开文件统一表达为「302 到稳定直链」的下载目标,与私有预签名共用同一响应形态
            return new FileDownloadDecisionDTO(meta.getContentType(), meta.getOriginalName(),
                    new DownloadTargetDTO(DownloadTargetTypeEnums.REDIRECT, storage.publicUrl(meta.getStorageKey())));
        }
        // 私有(含未知可见性脏数据,从严按私有处理)仅上传人可取;无登录上下文视作编程错误,直接抛
        Long ownerId = meta.getCreateBy();
        if (ownerId == null || ownerId != UserContext.requireUserId()) {
            throw new BusinessException(FileErrorCode.FILE_ACCESS_DENIED);
        }
        return new FileDownloadDecisionDTO(meta.getContentType(), meta.getOriginalName(),
                storage.protectedDownload(meta.getStorageKey()));
    }

    /** 公开文件的直链解析;非公开或行不存在返回 null */
    private String toPublicUrl(FileMetaDO meta) {
        if (meta == null || FileVisibilityEnums.fromValue(meta.getVisibility()) != FileVisibilityEnums.PUBLIC) {
            return null;
        }
        return storage.publicUrl(meta.getStorageKey());
    }

    /** 读取上传内容;读取失败与存储写入同属服务端 IO 故障,转 80007 */
    private byte[] readBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException e) {
            log.error("读取上传文件内容失败: name={}", file.getName(), e);
            throw new BusinessException(FileErrorCode.STORAGE_WRITE_FAILED, "读取上传文件内容失败");
        }
    }

    /** 原始文件名仅作展示用:剔除路径分隔符与控制字符后截断,清理后为空白按无文件名处理 */
    private String sanitize(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        String cleaned = name.replaceAll(ILLEGAL_NAME_CHARS, "");
        if (cleaned.isBlank()) {
            return null;
        }
        return cleaned.length() > MAX_ORIGINAL_NAME_LENGTH ? cleaned.substring(0, MAX_ORIGINAL_NAME_LENGTH) : cleaned;
    }
}
