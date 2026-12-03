package com.assistant.cook.enums;

/**
 * 菜谱状态枚举:本期仅草稿与已发布两态;值 3 预留给未来"下架",编码空间不回收。
 */
public enum RecipeStatusEnums {

    /** 草稿:仅作者可见 */
    DRAFT(1, "草稿"),

    /** 已发布:全员可见 */
    PUBLISHED(2, "已发布");

    private final int value;

    private final String label;

    RecipeStatusEnums(int value, String label) {
        this.value = value;
        this.label = label;
    }

    public int getValue() {
        return value;
    }

    public String getLabel() {
        return label;
    }

    /** @description 按库中数值解析;未知值返回 null(从严交由调用方处理,不猜默认态) */
    public static RecipeStatusEnums fromValue(Integer value) {
        if (value == null) {
            return null;
        }
        for (RecipeStatusEnums status : values()) {
            if (status.value == value) {
                return status;
            }
        }
        return null;
    }
}
