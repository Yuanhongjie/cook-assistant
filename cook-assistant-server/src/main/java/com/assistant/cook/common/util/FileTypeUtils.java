package com.assistant.cook.common.util;

import com.assistant.cook.common.enums.FileFormatEnums;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * 文件类型探测器:按内容头部魔数判定真实格式,不信任扩展名与客户端 Content-Type。
 */
public final class FileTypeUtils {

    /** JPEG 魔数:仅前 3 字节,其后字节不限 */
    private static final byte[] JPG_MAGIC = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};

    /** PNG 魔数:8 字节全签名,缺一即不命中 */
    private static final byte[] PNG_MAGIC = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};

    /** WebP 容器魔数:RIFF 容器头,偏移 0~3 */
    private static final byte[] WEBP_CONTAINER_MAGIC = "RIFF".getBytes(StandardCharsets.US_ASCII);

    /** WebP 格式魔数:RIFF 块内的格式标识,偏移 8~11(偏移 4~7 为文件长度,不参与判定) */
    private static final byte[] WEBP_FORMAT_MAGIC = "WEBP".getBytes(StandardCharsets.US_ASCII);

    private FileTypeUtils() {
    }

    /**
     * @description 只读数据头部字节探测格式,按枚举顺序逐个比对魔数,命中即返回
     * @param data 文件内容字节,可为 null
     * @return 命中的格式;data 为 null、长度不足或无魔数命中时返回 empty
     */
    public static Optional<FileFormatEnums> detect(byte[] data) {
        if (data == null) {
            return Optional.empty();
        }
        if (matches(data, JPG_MAGIC)) {
            return Optional.of(FileFormatEnums.JPG);
        }
        if (matches(data, PNG_MAGIC)) {
            return Optional.of(FileFormatEnums.PNG);
        }
        if (matches(data, WEBP_CONTAINER_MAGIC) && matchesAt(data, 8, WEBP_FORMAT_MAGIC)) {
            return Optional.of(FileFormatEnums.WEBP);
        }
        return Optional.empty();
    }

    // 判定数据是否以指定魔数开头
    private static boolean matches(byte[] data, byte[] magic) {
        return matchesAt(data, 0, magic);
    }

    // 判定数据从指定偏移起是否与魔数逐字节一致(长度不足视为不命中)
    private static boolean matchesAt(byte[] data, int offset, byte[] magic) {
        if (offset < 0 || data.length - offset < magic.length) {
            return false;
        }
        for (int i = 0; i < magic.length; i++) {
            if (data[offset + i] != magic[i]) {
                return false;
            }
        }
        return true;
    }
}
