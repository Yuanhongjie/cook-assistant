package com.assistant.cook.common.result;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 统一返回体:所有 REST 接口的出参均包装为本结构。
 *
 * <p>约定 HTTP 状态一律 200,成败由 code 区分(0 为成功),
 * 小程序端 request 封装只需统一判断 code 是否为 0。</p>
 *
 * @param <T> 业务数据类型
 */
@Schema(description = "统一返回体:HTTP 恒为 200,成败由 code 区分")
public class ApiResponse<T> {

    /** 业务码:0 成功,非 0 失败 */
    @Schema(description = "业务码:0 成功,非 0 为失败,取值见各模块错误码段位")
    private int code;

    /** 提示文案 */
    @Schema(description = "提示文案")
    private String message;

    /** 业务数据,失败时一般为 null */
    @Schema(description = "业务数据,失败时一般为 null")
    private T data;

    public ApiResponse() {
    }

    private ApiResponse(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /**
     * @description 成功且不携带数据
     * @return code=0,data=null 的统一返回体
     */
    public static ApiResponse<Void> ok() {
        return ok(null);
    }

    /**
     * @description 成功并携带数据
     * @return code=0 的统一返回体,data=入参数据
     */
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(CommonErrorCode.SUCCESS.getCode(), CommonErrorCode.SUCCESS.getMessage(), data);
    }

    /**
     * @description 按错误码枚举返回失败
     * @return code/message 取枚举,data=null 的统一返回体
     */
    public static <T> ApiResponse<T> fail(ErrorCode errorCode) {
        return new ApiResponse<>(errorCode.getCode(), errorCode.getMessage(), null);
    }

    /**
     * @description 按错误码枚举返回失败,但覆盖对外文案
     * @return code 取枚举、message 取入参,data=null 的统一返回体
     */
    public static <T> ApiResponse<T> fail(ErrorCode errorCode, String message) {
        return new ApiResponse<>(errorCode.getCode(), message, null);
    }

    /**
     * @description 一次性业务码直接返回失败
     * @return code/message 取入参,data=null 的统一返回体
     */
    public static <T> ApiResponse<T> fail(int code, String message) {
        return new ApiResponse<>(code, message, null);
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
