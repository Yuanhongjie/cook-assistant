package com.assistant.cook.errorcode;

import com.assistant.cook.common.result.ErrorCode;

/**
 * 用户模块错误码(10xxx 段,见 CommonErrorCode 的分段约定)。
 */
public enum UserErrorCode implements ErrorCode {

    /** 微信配置缺失:WX_SECRET 未设置,服务端无法调微信接口 */
    WECHAT_CONFIG_MISSING(10001, "微信登录暂不可用,请联系管理员"),

    /** 微信登录失败:code 无效/过期、appid 与 secret 不匹配等 */
    WECHAT_LOGIN_FAILED(10002, "微信登录失败,请重试"),

    /** 微信接口调用异常:网络超时、返回结构异常等 */
    WECHAT_API_ERROR(10003, "微信登录暂不可用,请稍后重试"),

    /** 账号被禁用 */
    USER_DISABLED(10004, "账号已被禁用,请联系管理员"),

    /** openid 未绑定账户:测试登录传入的 openid 无绑定记录 */
    OPENID_NOT_BOUND(10005, "openid 未绑定账户,请先完成微信登录注册"),

    /** 用户无启用身份:正常注册流程必有默认身份,出现即数据异常 */
    IDENTITY_MISSING(10006, "用户身份信息异常,请重新登录"),

    /** 切换身份目标不可用:身份不存在、不属于本人或已禁用 */
    IDENTITY_SWITCH_INVALID(10007, "目标身份不可用,请刷新后重试");

    private final int code;
    private final String message;

    UserErrorCode(int code, String message) {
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
