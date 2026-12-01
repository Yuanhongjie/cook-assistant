package com.assistant.cook.common.result;

/**
 * 通用错误码枚举。
 *
 * <p>约定:0 为成功;通用码沿用 HTTP 风格便于记忆;
 * 业务自定义码从 10000 起按模块分段(如用户 10xxx、菜谱 20xxx),
 * 各模块错误码枚举统一放根包 errorcode/ 下,实现 {@link ErrorCode} 即可,
 * 全局异常处理器无需改动。</p>
 */
public enum CommonErrorCode implements ErrorCode {

    /** 成功 */
    SUCCESS(0, "成功"),

    /** 请求参数错误:JSON 解析失败、参数缺失、类型不匹配、校验不通过等 */
    BAD_REQUEST(400, "请求参数错误"),

    /** 未登录或凭证失效(预留给 M1 账号模块) */
    UNAUTHORIZED(401, "未登录或凭证失效"),

    /** 无权限(预留给 M1 账号模块) */
    FORBIDDEN(403, "无权限"),

    /** 资源或路由不存在 */
    NOT_FOUND(404, "资源不存在"),

    /** 请求方法不支持 */
    METHOD_NOT_ALLOWED(405, "请求方法不支持"),

    /** 请求 Content-Type 不支持:如 JSON 接口未带 application/json */
    UNSUPPORTED_MEDIA_TYPE(415, "请求 Content-Type 不支持"),

    /** 系统异常:对外统一文案,不泄露内部细节 */
    INTERNAL_ERROR(500, "系统繁忙,请稍后重试");

    private final int code;
    private final String message;

    CommonErrorCode(int code, String message) {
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
