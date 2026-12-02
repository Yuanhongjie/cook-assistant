package com.assistant.cook.enums;
import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.errorcode.FileErrorCode;
/**
 * 文件访问策略:决定对象键前缀与下载可见性,取值与前端入参一致。
 */
public enum FileVisibilityEnums {
    /** 公开:可不经鉴权经直链访问 */
    PUBLIC(1, "public"),
    /** 私有:仅上传人可经下载端点访问 */
    PRIVATE(2, "private");
    private final int value;
    private final String param;
    FileVisibilityEnums(int value, String param) {
        this.value = value;
        this.param = param;
    }
    /**
     * @description 取库表存储值
     * @return 库表存储值,public=1、private=2
     */
    public int value() {
        return value;
    }
    /**
     * @description 取前端入参用的策略字符串
     * @return 策略字符串,如 public
     */
    public String param() {
        return param;
    }
    /**
     * @description 取对象键前缀;与 param 同值由单点生成保证 storage_key 前缀与 visibility 恒一致
     * @return 对象键前缀,public 或 private
     */
    public String keyPrefix() {
        return param;
    }
    /**
     * @description 按前端入参解析访问策略,缺省公开
     * @param param 前端传入的访问策略字符串
     * @return 匹配的枚举;入参为 null 或空白时返回 PUBLIC(上传缺省)
     * @throws BusinessException 入参为未知非空值(80006)
     */
    public static FileVisibilityEnums fromParam(String param) {
        if (param == null || param.isBlank()) {
            return PUBLIC;
        }
        for (FileVisibilityEnums visibility : values()) {
            if (visibility.param.equals(param)) {
                return visibility;
            }
        }
        throw new BusinessException(FileErrorCode.VISIBILITY_INVALID);
    }
    /**
     * @description 按库表存储值反查访问策略
     * @param value 库表存储值
     * @return 匹配的枚举;未知值返回 null
     */
    public static FileVisibilityEnums fromValue(int value) {
        for (FileVisibilityEnums visibility : values()) {
            if (visibility.value == value) {
                return visibility;
            }
        }
        return null;
    }
}
