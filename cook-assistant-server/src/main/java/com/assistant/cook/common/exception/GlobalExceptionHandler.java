package com.assistant.cook.common.exception;

import com.assistant.cook.common.result.ApiResponse;
import com.assistant.cook.common.result.CommonErrorCode;
import com.assistant.cook.errorcode.FileErrorCode;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 全局异常兜底:所有异常统一转为 {@link ApiResponse},HTTP 状态一律 200。
 *
 * <p>业务异常属预期流程,记 warn 且不打堆栈;其余异常记 error 并保留完整堆栈,
 * 对外只返回统一文案,不泄露内部细节。</p>
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 业务异常:返回业务码与文案,属预期流程,不打堆栈 */
    @ExceptionHandler(BusinessException.class)
    public ApiResponse<Void> handleBusinessException(BusinessException e) {
        log.warn("业务异常: code={}, message={}", e.getCode(), e.getMessage());
        return ApiResponse.fail(e.getCode(), e.getMessage());
    }

    /**
     * 参数校验失败(Spring 6 中 {@code MethodArgumentNotValidException} 是
     * {@code BindException} 的子类,本方法同时覆盖 @Valid 请求体校验与表单绑定校验):
     * 返回第一条字段错误的默认文案。
     */
    @ExceptionHandler(BindException.class)
    public ApiResponse<Void> handleBindException(BindException e) {
        FieldError fieldError = e.getBindingResult().getFieldError();
        String message = fieldError == null
                ? CommonErrorCode.BAD_REQUEST.getMessage()
                : fieldError.getDefaultMessage();
        log.warn("参数校验失败: {}", message);
        return ApiResponse.fail(CommonErrorCode.BAD_REQUEST, message);
    }

    /** 方法级参数校验失败(@Validated + 约束注解):返回第一条约束错误文案 */
    @ExceptionHandler(ConstraintViolationException.class)
    public ApiResponse<Void> handleConstraintViolationException(ConstraintViolationException e) {
        String message = e.getConstraintViolations().isEmpty()
                ? CommonErrorCode.BAD_REQUEST.getMessage()
                : e.getConstraintViolations().iterator().next().getMessage();
        log.warn("参数校验失败: {}", message);
        return ApiResponse.fail(CommonErrorCode.BAD_REQUEST, message);
    }

    /** 请求体 JSON 解析失败(格式错误、类型不匹配、缺必要字段等) */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ApiResponse<Void> handleHttpMessageNotReadable(HttpMessageNotReadableException e) {
        log.warn("请求体解析失败: {}", e.getMessage());
        return ApiResponse.fail(CommonErrorCode.BAD_REQUEST);
    }

    /** 缺失必填请求参数 */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ApiResponse<Void> handleMissingParameter(MissingServletRequestParameterException e) {
        log.warn("缺少请求参数: {}", e.getParameterName());
        return ApiResponse.fail(CommonErrorCode.BAD_REQUEST, "缺少必填参数:" + e.getParameterName());
    }

    /** multipart 请求缺失必填 part(如上传未带 file 字段) */
    @ExceptionHandler(MissingServletRequestPartException.class)
    public ApiResponse<Void> handleMissingRequestPart(MissingServletRequestPartException e) {
        log.warn("缺少请求 part: {}", e.getRequestPartName());
        return ApiResponse.fail(CommonErrorCode.BAD_REQUEST, "缺少必填参数:" + e.getRequestPartName());
    }

    /** 上传文件超过大小上限:容器在 multipart 解析阶段抛出,映射文件模块业务码 */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ApiResponse<Void> handleMaxUploadSize(MaxUploadSizeExceededException e) {
        log.warn("上传文件超过大小上限: {}", e.getMessage());
        return ApiResponse.fail(FileErrorCode.FILE_TOO_LARGE);
    }

    /** 请求参数类型不匹配(如数字参数传了非数字) */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ApiResponse<Void> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        log.warn("参数类型不匹配: {}", e.getName());
        return ApiResponse.fail(CommonErrorCode.BAD_REQUEST);
    }

    /** 未匹配的路由或静态资源 */
    @ExceptionHandler(NoResourceFoundException.class)
    public ApiResponse<Void> handleNoResourceFound(NoResourceFoundException e) {
        log.warn("资源不存在: {}", e.getResourcePath());
        return ApiResponse.fail(CommonErrorCode.NOT_FOUND);
    }

    /** 请求方法不支持(如 GET 接口用 POST 调) */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ApiResponse<Void> handleMethodNotSupported(HttpRequestMethodNotSupportedException e) {
        log.warn("请求方法不支持: {}", e.getMethod());
        return ApiResponse.fail(CommonErrorCode.METHOD_NOT_ALLOWED);
    }

    /** 请求 Content-Type 不支持(如 JSON 接口未带 application/json) */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ApiResponse<Void> handleMediaTypeNotSupported(HttpMediaTypeNotSupportedException e) {
        log.warn("Content-Type 不支持: {}", e.getContentType());
        return ApiResponse.fail(CommonErrorCode.UNSUPPORTED_MEDIA_TYPE);
    }

    /** 兜底:未预期异常,记完整堆栈,对外统一文案 */
    @ExceptionHandler(Exception.class)
    public ApiResponse<Void> handleException(Exception e) {
        log.error("系统异常", e);
        return ApiResponse.fail(CommonErrorCode.INTERNAL_ERROR);
    }
}
