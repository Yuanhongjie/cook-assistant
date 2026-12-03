package com.assistant.cook.common.enums;

/**
 * 文件格式:魔数探测命中后的归一化结果,扩展名与内容类型为上传白名单判定的唯一取值来源。
 */
public enum FileFormatEnums {

    /** JPEG 图片 */
    JPG("jpg", "image/jpeg", true),

    /** PNG 图片 */
    PNG("png", "image/png", true),

    /** WebP 图片:容器内子格式多变(VP8 / VP8L / VP8X),宽高解析暂不支持 */
    WEBP("webp", "image/webp", false);

    private final String ext;

    private final String contentType;

    /** 宽高是否可由图片头解析,决定上传时是否尝试写扩展属性 */
    private final boolean dimensionParseable;

    FileFormatEnums(String ext, String contentType, boolean dimensionParseable) {
        this.ext = ext;
        this.contentType = contentType;
        this.dimensionParseable = dimensionParseable;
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

    /**
     * @description 取宽高是否可由图片头解析
     * @return 可解析返回 true;不可解析格式上传时跳过扩展属性,不视为异常
     */
    public boolean dimensionParseable() {
        return dimensionParseable;
    }
}
