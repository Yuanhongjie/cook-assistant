package com.assistant.cook.errorcode;

import com.assistant.cook.common.result.ErrorCode;

/**
 * 字典模块业务错误码枚举,分段 70000 ~ 70999。
 */
public enum DictErrorCode implements ErrorCode {

    /** 字典类型不存在或已停用 */
    DICT_TYPE_NOT_FOUND(70001, "字典类型不存在或已停用");

    private final int code;

    private final String message;

    DictErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override
    public int getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
