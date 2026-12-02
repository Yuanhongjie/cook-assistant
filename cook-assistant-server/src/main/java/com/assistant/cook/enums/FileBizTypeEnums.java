package com.assistant.cook.enums;

import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.errorcode.FileErrorCode;

/**
 * 文件业务用途:标记上传文件归属的业务场景,取值与前端入参一致。
 */
public enum FileBizTypeEnums {

    /** 菜谱封面 */
    RECIPE_COVER("recipe_cover"),

    /** 菜谱步骤图 */
    RECIPE_STEP("recipe_step"),

    /** 用户头像 */
    USER_AVATAR("user_avatar");

    private final String code;

    FileBizTypeEnums(String code) {
        this.code = code;
    }

    /**
     * @description 取前端入参用的业务用途字符串
     * @return 业务用途字符串,如 recipe_cover
     */
    public String code() {
        return code;
    }

    /**
     * @description 按前端入参解析业务用途枚举
     * @param param 前端传入的业务用途字符串
     * @return 匹配的枚举
     * @throws BusinessException 入参为 null、空白或未知值(80005)
     */
    public static FileBizTypeEnums fromParam(String param) {
        for (FileBizTypeEnums type : values()) {
            if (type.code.equals(param)) {
                return type;
            }
        }
        throw new BusinessException(FileErrorCode.BIZ_TYPE_INVALID);
    }
}
