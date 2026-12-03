package com.assistant.cook.common.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 图片尺寸解析器:从文件内容字节解析图片宽高(单位像素),仅支持 JPEG(SOF 段)与 PNG(IHDR 块),
 * WebP 因容器内子格式多变暂不支持;只读字节不校验图片完整性(不校验 CRC / 哈夫曼数据),
 * 任何不支持、截断或非法宽高一律返回 null,降级语义由调用方决定。
 */
public final class ImageDimensionUtils {

    /** JPEG 魔数:SOI 起始 3 字节,与 FileTypeUtils 的判定口径一致 */
    private static final byte[] JPEG_MAGIC = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};

    /** PNG 魔数:8 字节全签名 */
    private static final byte[] PNG_MAGIC = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};

    /** 扩展属性 JSON 序列化 / 反序列化共用:readTree 只读操作线程安全,仅用于宽高结构的受限解析 */
    private static final ObjectMapper JSON_MAPPER = new ObjectMapper();

    private ImageDimensionUtils() {
    }

    /** 图片宽高(单位像素) */
    public record Dimension(int width, int height) {
    }

    /**
     * @description 从文件内容字节解析图片宽高,按魔数分流 JPEG / PNG 解析
     * @param data 文件内容字节,可为 null
     * @return 宽高;data 为 null、非可解析格式、字节截断或宽高非法(非正数、超出整型上限)时返回 null
     */
    public static Dimension parse(byte[] data) {
        if (data == null) {
            return null;
        }
        if (matchesAt(data, 0, JPEG_MAGIC)) {
            return parseJpeg(data);
        }
        if (matchesAt(data, 0, PNG_MAGIC)) {
            return parsePng(data);
        }
        return null;
    }

    /**
     * @description 将宽高组装为扩展属性 JSON 串,格式与 file_meta.extra_attributes 列的存储约定一致
     * @param dimension 宽高
     * @return JSON 串,如 {"width":4032,"height":3024}
     */
    public static String toJson(Dimension dimension) {
        return "{\"width\":" + dimension.width() + ",\"height\":" + dimension.height() + "}";
    }

    /**
     * @description 从扩展属性 JSON 串解析宽高,与 toJson 互逆
     * @param json 扩展属性 JSON 串,可为 null
     * @return 宽高;输入为空、格式非法或宽高缺失、非整数、非正数、超出整型上限时返回 null
     */
    public static Dimension fromJson(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            JsonNode node = JSON_MAPPER.readTree(json);
            JsonNode width = node.get("width");
            JsonNode height = node.get("height");
            if (width == null || height == null || !width.isIntegralNumber() || !height.isIntegralNumber()
                    || !width.canConvertToInt() || !height.canConvertToInt()) {
                return null;
            }
            return validDimension(width.asInt(), height.asInt());
        } catch (JsonProcessingException e) {
            return null;
        }
    }

    /**
     * JPEG 段结构扫描:SOI 后依次为 [0xFF marker][段长 2 字节大端][段体],
     * SOF 段体首 3 字节为精度 + 高度 + 宽度;连续 0xFF 为填充字节,0x01 与 0xD0~0xD9 为无段长的独立 marker;
     * 扫描到 SOS(0xDA) 仍未见 SOF 即失败,其后是熵编码数据不再有段结构。
     */
    private static Dimension parseJpeg(byte[] data) {
        int i = 2;
        while (i + 1 < data.length) {
            if (data[i] != (byte) 0xFF) {
                return null;
            }
            byte marker = data[i + 1];
            if (marker == (byte) 0xFF) {
                i++;
                continue;
            }
            if (marker == 0x01 || (marker >= (byte) 0xD0 && marker <= (byte) 0xD9)) {
                i += 2;
                continue;
            }
            if (i + 3 >= data.length) {
                return null;
            }
            int segmentLength = ((data[i + 2] & 0xFF) << 8) | (data[i + 3] & 0xFF);
            if (segmentLength < 2) {
                return null;
            }
            if (marker == (byte) 0xDA) {
                return null;
            }
            if (isStartOfFrame(marker)) {
                // SOF 段体:i+4 精度 1 字节,i+5 高度 2 字节,i+7 宽度 2 字节,均大端
                if (i + 8 >= data.length) {
                    return null;
                }
                int height = ((data[i + 5] & 0xFF) << 8) | (data[i + 6] & 0xFF);
                int width = ((data[i + 7] & 0xFF) << 8) | (data[i + 8] & 0xFF);
                return validDimension(width, height);
            }
            i += 2 + segmentLength;
        }
        return null;
    }

    /** SOF 段判定:0xC0~0xCF 中除去 DHT(0xC4)、JPG(0xC8)、DAC(0xCC) 三个非帧头 marker */
    private static boolean isStartOfFrame(byte marker) {
        return (marker & 0xF0) == 0xC0 && marker != (byte) 0xC4 && marker != (byte) 0xC8 && marker != (byte) 0xCC;
    }

    /**
     * PNG 块结构:签名 8 字节后首块必为 IHDR,块头为长度 4 + 类型 4,块体首 8 字节为宽 + 高(均无符号 4 字节大端)
     */
    private static Dimension parsePng(byte[] data) {
        if (data.length < 24) {
            return null;
        }
        if (!matchesAt(data, 12, ascii("IHDR"))) {
            return null;
        }
        long width = readUnsignedInt(data, 16);
        long height = readUnsignedInt(data, 20);
        return validDimension(width, height);
    }

    /** 4 字节大端读为无符号长整型 */
    private static long readUnsignedInt(byte[] data, int offset) {
        return ((long) (data[offset] & 0xFF) << 24) | ((data[offset + 1] & 0xFF) << 16)
                | ((data[offset + 2] & 0xFF) << 8) | (data[offset + 3] & 0xFF);
    }

    /** 宽高必须为正数且不超整型上限(数据库与下游出参按整型承载),否则视为解析失败 */
    private static Dimension validDimension(long width, long height) {
        if (width <= 0 || height <= 0 || width > Integer.MAX_VALUE || height > Integer.MAX_VALUE) {
            return null;
        }
        return new Dimension((int) width, (int) height);
    }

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

    private static byte[] ascii(String text) {
        return text.getBytes(java.nio.charset.StandardCharsets.US_ASCII);
    }
}
