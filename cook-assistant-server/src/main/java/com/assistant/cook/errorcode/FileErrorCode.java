package com.assistant.cook.errorcode;
import com.assistant.cook.common.result.ErrorCode;
/**
 * 文件模块业务错误码枚举,分段 80000 ~ 80999。
 */
public enum FileErrorCode implements ErrorCode {
    /** 上传文件为空 */
    FILE_EMPTY(80001, "上传文件为空"),
    /** 超过大小限制 */
    FILE_TOO_LARGE(80002, "超过大小限制"),
    /** 类型不支持(白名单外) */
    FILE_TYPE_UNSUPPORTED(80003, "类型不支持(白名单外)"),
    /** 文件内容与声明类型不符(魔数判定失败),本期预留不触发 */
    FILE_CONTENT_MISMATCH(80004, "文件内容与声明类型不符(魔数判定失败)"),
    /** 业务用途不合法 */
    BIZ_TYPE_INVALID(80005, "业务用途不合法"),
    /** 访问策略不合法 */
    VISIBILITY_INVALID(80006, "访问策略不合法"),
    /** 存储写入失败 */
    STORAGE_WRITE_FAILED(80007, "存储写入失败"),
    /** 无权访问该私有文件 */
    FILE_ACCESS_DENIED(80008, "无权访问该私有文件"),
    /** 文件不存在或已删除 */
    FILE_NOT_FOUND(80009, "文件不存在或已删除");
    private final int code;
    private final String message;
    FileErrorCode(int code, String message) {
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
