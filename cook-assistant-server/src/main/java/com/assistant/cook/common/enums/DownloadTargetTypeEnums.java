package com.assistant.cook.common.enums;

/**
 * 受保护文件下载响应方式:下载端点应采用的响应策略。
 */
public enum DownloadTargetTypeEnums {

    /** Nginx X-Accel-Redirect 内部跳转,文件不经应用进程转发 */
    X_ACCEL_REDIRECT,

    /** 302 重定向到对象存储签名直链 */
    REDIRECT
}
