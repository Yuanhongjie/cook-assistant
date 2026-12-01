package com.assistant.cook.common.exception;

import com.assistant.cook.common.result.ErrorCode;

/**
 * 业务异常:service 层主动抛出以中断流程,
 * 由 {@link GlobalExceptionHandler} 统一转为 ApiResponse 返回。
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int code;

    /** 按错误码枚举抛出,文案取枚举默认值 */
    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
    }

    /** 按错误码枚举抛出,但使用自定义文案(如更具体的业务提示) */
    public BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.code = errorCode.getCode();
    }

    /** 一次性业务码直接抛出 */
    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
