package com.assistant.cook.common.storage.impl;

import com.assistant.cook.common.enums.DownloadTargetTypeEnums;
import com.assistant.cook.common.enums.StorageTypeEnums;
import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.dto.DownloadTargetDTO;
import com.assistant.cook.common.storage.FileStorage;
import com.assistant.cook.common.config.FileStorageProperties;
import com.assistant.cook.errorcode.FileErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * 本地磁盘存储实现:对象键映射为本地根目录下的相对路径,本地目录概念只存在于本类。
 * 实现要点:对象键先归一化并校验不逃逸出根目录;内容先写同目录临时文件再 ATOMIC_MOVE 原子落盘;
 * Unix 的 rename 对已存在目标是静默替换语义,拒绝覆盖由移动前的存在性检查保证,
 * FileAlreadyExistsException 仅作补充兜底;对象键校验对删除同样生效,防止借删除穿越目录。
 * 装配:file.storage.type=local(缺省)时生效,任一时刻容器内只有配置选中的唯一 FileStorage 实现。
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "file.storage", name = "type", havingValue = StorageTypeEnums.LOCAL_VALUE, matchIfMissing = true)
public class LocalFileStorage implements FileStorage {

    private final Path root;

    private final String publicBaseUrl;

    public LocalFileStorage(FileStorageProperties properties) {
        this.root = Paths.get(properties.local().root()).toAbsolutePath().normalize();
        this.publicBaseUrl = properties.publicBaseUrl();
    }

    @Override
    public StorageTypeEnums type() {
        return StorageTypeEnums.LOCAL;
    }

    @Override
    public void store(String key, InputStream in, long size, String contentType) {
        Path target = requireSafePath(key);
        try {
            Files.createDirectories(target.getParent());
            // 临时文件与目标同目录,保证 ATOMIC_MOVE 不跨文件系统
            Path temp = target.getParent().resolve(UUID.randomUUID() + ".tmp");
            try {
                Files.copy(in, temp, StandardCopyOption.REPLACE_EXISTING);
                if (Files.exists(target)) {
                    deleteTempQuietly(temp);
                    throw new BusinessException(FileErrorCode.STORAGE_WRITE_FAILED, "对象键已存在");
                }
                Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE);
            } catch (FileAlreadyExistsException e) {
                deleteTempQuietly(temp);
                throw new BusinessException(FileErrorCode.STORAGE_WRITE_FAILED, "对象键已存在");
            }
        } catch (IOException e) {
            log.error("对象写入本地磁盘失败: key={}", key, e);
            throw new BusinessException(FileErrorCode.STORAGE_WRITE_FAILED);
        }
    }

    @Override
    public void delete(String key) {
        Path target = requireSafePath(key);
        try {
            Files.deleteIfExists(target);
        } catch (NoSuchFileException e) {
            // 幂等:对象本不存在,视为删除成功
        } catch (IOException e) {
            log.error("对象删除失败: key={}", key, e);
            throw new BusinessException(FileErrorCode.STORAGE_WRITE_FAILED, "对象删除失败");
        }
    }

    @Override
    public String publicUrl(String key) {
        return publicBaseUrl.replaceAll("/+$", "") + "/" + key;
    }

    @Override
    public DownloadTargetDTO protectedDownload(String key) {
        return new DownloadTargetDTO(DownloadTargetTypeEnums.X_ACCEL_REDIRECT, "/_protected/" + key);
    }

    private Path requireSafePath(String key) {
        Path target = root.resolve(key).normalize();
        if (!target.startsWith(root)) {
            throw new IllegalArgumentException("非法对象键");
        }
        return target;
    }

    /** 冲突路径下的临时文件清理,失败不影响主流程 */
    private void deleteTempQuietly(Path temp) {
        try {
            Files.deleteIfExists(temp);
        } catch (IOException e) {
            log.warn("临时文件清理失败: path={}", temp);
        }
    }
}
