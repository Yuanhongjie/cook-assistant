package com.assistant.cook.common.constant;

/**
 * 通用状态常量:项目统一约定 0=停用/否,1=启用/是,适用于 status 与 is_* 字段。
 */
public final class CommonStatusConstants {

    /** 停用 / 否 */
    public static final int DISABLED = 0;

    /** 启用 / 是 */
    public static final int ENABLED = 1;

    private CommonStatusConstants() {
    }
}
