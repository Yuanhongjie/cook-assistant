package com.assistant.cook.common.storage;

import com.assistant.cook.common.enums.StorageTypeEnums;
import com.assistant.cook.dto.DownloadTargetDTO;

import java.io.InputStream;

/**
 * 文件存储抽象:接口只出现对象键与流,本地目录等后端概念由实现类内部消化;
 * MinIO 等新后端实现本接口即可接入,调用方不感知差异。
 */
public interface FileStorage {

    /**
     * @description 取当前存储后端类型
     * @return 存储类型枚举
     */
    StorageTypeEnums type();

    /**
     * @description 写入对象;同一对象键已有对象时拒绝覆盖,不做静默替换
     * @param key 对象键
     * @param in 对象内容输入流,由调用方负责关闭
     * @param size 对象字节数(供对象存储后端设置 content-length,本地实现忽略)
     * @param contentType 对象 MIME 类型(供对象存储后端设置元数据,本地实现忽略)
     * @throws BusinessException 对象键已存在或后端写入失败(80007)
     */
    void store(String key, InputStream in, long size, String contentType);

    /**
     * @description 删除对象;幂等语义,对象本不存在时不报错
     * @param key 对象键
     */
    void delete(String key);

    /**
     * @description 取公开对象的直链 URL
     * @param key 对象键
     * @return 完整可访问 URL
     */
    String publicUrl(String key);

    /**
     * @description 取受保护对象的下载目标
     * @param key 对象键
     * @return 下载目标,含响应方式与内部跳转路径
     */
    DownloadTargetDTO protectedDownload(String key);
}
