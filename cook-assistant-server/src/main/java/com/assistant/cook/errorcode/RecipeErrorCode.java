package com.assistant.cook.errorcode;

import com.assistant.cook.common.result.ErrorCode;

/**
 * 菜谱模块业务错误码枚举,分段 20000 ~ 20999。
 */
public enum RecipeErrorCode implements ErrorCode {

    /** 菜谱不存在或已删除 */
    RECIPE_NOT_FOUND(20000, "菜谱不存在"),

    /** 非作者,无权操作该草稿/菜谱 */
    RECIPE_ACCESS_DENIED(20001, "无权操作该菜谱"),

    /** 参数校验失败(标题超长、明细超限、明细缺关键字段等) */
    RECIPE_PARAM_INVALID(20002, "菜谱内容校验失败"),

    /** 重复发布(菜谱已是已发布状态) */
    RECIPE_ALREADY_PUBLISHED(20003, "菜谱已发布"),

    /** 发布条件不满足(缺标题/原料/步骤) */
    RECIPE_PUBLISH_CONDITION_NOT_MET(20004, "发布条件不满足:需标题、至少一条原料与至少一个步骤"),

    /** 菜谱被点单间引用,禁止删除 */
    RECIPE_REFERENCED(20005, "菜谱已被点单间引用,禁止删除"),

    /** 明细条数超限 */
    RECIPE_DETAIL_LIMIT_EXCEEDED(20006, "明细条数超限");

    private final int code;

    private final String message;

    RecipeErrorCode(int code, String message) {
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
