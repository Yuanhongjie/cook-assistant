package com.assistant.cook.common.result;

/**
 * 错误码统一接口:各模块的错误码枚举实现本接口,
 * 便于 ApiResponse / BusinessException / GlobalExceptionHandler 统一处理。
 */
public interface ErrorCode {

    /** 业务码:0 为成功,非 0 为失败 */
    int getCode();

    /** 对外展示的错误文案 */
    String getMessage();
}
