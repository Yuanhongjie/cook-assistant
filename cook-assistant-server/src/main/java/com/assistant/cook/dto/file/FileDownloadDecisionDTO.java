package com.assistant.cook.dto.file;

import com.assistant.cook.dto.DownloadTargetDTO;

/**
 * 下载决策:是否可下载及如何响应统一由 target 表达——
 * type=REDIRECT 时 302 到 value(公开稳定直链或 MinIO 预签名 URL),type=X_ACCEL_REDIRECT 时经 nginx 内部跳转发流。
 */
public record FileDownloadDecisionDTO(String contentType, String originalName, DownloadTargetDTO target) {
}
