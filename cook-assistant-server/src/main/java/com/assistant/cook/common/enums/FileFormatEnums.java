package com.assistant.cook.common.enums;

/**
 * 文件格式:魔数探测命中后的归一化结果,扩展名与内容类型为上传白名单判定的唯一取值来源。
 */
public enum FileFormatEnums {

    /** JPEG 图片 */
    JPG("jpg", "image/jpeg"),

    /** PNG 图片 */
    PNG("png", "image/png"),

    /** WebP 图片 */
    WEBP("webp", "image/webp");

    private final String ext;

    private final String contentType;

    FileFormatEnums(String ext, String contentType) {
        this.ext = ext;
        this.contentType = contentType;
    }

    /**
     * @description 取文件扩展名
     * @return 扩展名小写且不含点,如 jpg
     */
    public String ext() {
        return ext;
    }

    /**
     * @description 取标准内容类型,即探测通过后落库与响应使用的 Content-Type
     * @return 内容类型,如 image/jpeg
     */
    public String contentType() {
        return contentType;
    }
}
