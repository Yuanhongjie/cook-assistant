package com.assistant.cook.dto;

import com.assistant.cook.common.enums.DownloadTargetTypeEnums;

/**
 * 受保护文件下载目标:存储层返回给服务层的传输对象,描述下载端点应采用的响应方式与内部路径。
 *
 * @param type  目标类型(nginx 内部跳转 / 302 直链)
 * @param value type 为 X_ACCEL 时是 internal location 路径,为 REDIRECT 时是预签名直链 URL
 */
public record DownloadTargetDTO(DownloadTargetTypeEnums type, String value) {
}
