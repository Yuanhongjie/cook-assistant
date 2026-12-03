package com.assistant.cook.common.util;

import com.assistant.cook.common.enums.FileFormatEnums;
import com.assistant.cook.common.util.ImageDimensionUtils.Dimension;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * 图片尺寸解析器测试(纯单测,不起 Spring 上下文):
 * 覆盖 JPEG SOF 扫描(基础段 / 渐进式 / 前置段跳过 / 填充与独立 marker)、PNG IHDR、
 * 各类截断与非法字节降级、JSON 组装格式、枚举可解析标记与解析能力的一致性。
 */
class ImageDimensionUtilsTest {

    /** 构造 SOF0(0xC0)基础帧头:段长 17、精度 8、高 height、宽 width,解析只读到宽度即返回 */
    private byte[] jpegSof0(int width, int height) {
        return new byte[]{
                (byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xC0,
                0x00, 0x11, 0x08,
                (byte) ((height >> 8) & 0xFF), (byte) (height & 0xFF),
                (byte) ((width >> 8) & 0xFF), (byte) (width & 0xFF),
                0x03, 0x01, 0x22, 0x00, 0x02, 0x11, 0x01, 0x03, 0x11, 0x01
        };
    }

    /** 构造渐进式 SOF2(0xC2)帧头,结构与 SOF0 一致仅 marker 不同 */
    private byte[] jpegSof2(int width, int height) {
        byte[] bytes = jpegSof0(width, height);
        bytes[3] = (byte) 0xC2;
        return bytes;
    }

    /** 构造 PNG:8 字节签名 + IHDR 块(长度 13 + 类型 + 宽 + 高),恰 24 字节满足解析所需 */
    private byte[] pngIhdr(int width, int height) {
        return new byte[]{
                (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
                0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52,
                (byte) ((width >> 24) & 0xFF), (byte) ((width >> 16) & 0xFF),
                (byte) ((width >> 8) & 0xFF), (byte) (width & 0xFF),
                (byte) ((height >> 24) & 0xFF), (byte) ((height >> 16) & 0xFF),
                (byte) ((height >> 8) & 0xFF), (byte) (height & 0xFF)
        };
    }

    /** 构造 WebP:RIFF 容器头 + WEBP 格式标识,魔数可过 FileTypeUtils 探测但宽高解析不支持 */
    private byte[] webp() {
        return "RIFF####WEBPVP8 ".getBytes(java.nio.charset.StandardCharsets.US_ASCII);
    }

    @Test
    void jpegSof0ParsesWidthAndHeight() {
        Dimension dim = ImageDimensionUtils.parse(jpegSof0(4032, 3024));
        assertNotNull(dim, "SOF0 帧头应解析出宽高");
        assertEquals(4032, dim.width(), "宽应取自 SOF 段体大端字节");
        assertEquals(3024, dim.height(), "高应取自 SOF 段体大端字节");
    }

    @Test
    void jpegProgressiveSof2ParsesWidthAndHeight() {
        Dimension dim = ImageDimensionUtils.parse(jpegSof2(4000, 3000));
        assertNotNull(dim, "渐进式 SOF2 帧头同样应解析出宽高");
        assertEquals(4000, dim.width(), "渐进式宽应解析正确");
        assertEquals(3000, dim.height(), "渐进式高应解析正确");
    }

    @Test
    void jpegSkipsAppSegmentBeforeSof() {
        // SOI + APP1(段长 4:仅长度自身 + 2 字节占位体)+ SOF0
        byte[] bytes = new byte[jpegSof0(1920, 1080).length + 6];
        bytes[0] = (byte) 0xFF;
        bytes[1] = (byte) 0xD8;
        bytes[2] = (byte) 0xFF;
        bytes[3] = (byte) 0xE1;
        bytes[4] = 0x00;
        bytes[5] = 0x04;
        bytes[6] = 0x11;
        bytes[7] = 0x22;
        System.arraycopy(jpegSof0(1920, 1080), 2, bytes, 8, jpegSof0(1920, 1080).length - 2);
        Dimension dim = ImageDimensionUtils.parse(bytes);
        assertNotNull(dim, "SOF 前的一般性段(APP1)应被跳过");
        assertEquals(1920, dim.width(), "跳过前置段后宽应解析正确");
        assertEquals(1080, dim.height(), "跳过前置段后高应解析正确");
    }

    @Test
    void jpegSkipsFillBytesAndStandaloneMarker() {
        // SOI + 两个填充 0xFF + 独立 marker RST0(0xD0)+ SOF0
        byte[] bytes = new byte[jpegSof0(800, 600).length + 4];
        bytes[0] = (byte) 0xFF;
        bytes[1] = (byte) 0xD8;
        bytes[2] = (byte) 0xFF;
        bytes[3] = (byte) 0xFF;
        bytes[4] = (byte) 0xFF;
        bytes[5] = (byte) 0xD0;
        System.arraycopy(jpegSof0(800, 600), 2, bytes, 6, jpegSof0(800, 600).length - 2);
        Dimension dim = ImageDimensionUtils.parse(bytes);
        assertNotNull(dim, "填充字节与无段长的独立 marker 应被跳过");
        assertEquals(800, dim.width(), "跳过填充后宽应解析正确");
        assertEquals(600, dim.height(), "跳过填充后高应解析正确");
    }

    @Test
    void jpegTruncatedBeforeLengthReturnsNull() {
        assertNull(ImageDimensionUtils.parse(new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xC0, 0x00}),
                "段长字段截断应返回 null");
    }

    @Test
    void jpegSosWithoutSofReturnsNull() {
        assertNull(ImageDimensionUtils.parse(new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xDA, 0x00, 0x02}),
                "扫描开始仍未见 SOF 应返回 null,其后熵编码数据不再有段结构");
    }

    @Test
    void jpegBrokenStructureReturnsNull() {
        assertNull(ImageDimensionUtils.parse(new byte[]{(byte) 0xFF, (byte) 0xD8, 0x00, 0x01, 0x02, 0x03}),
                "marker 前缺失 0xFF 应视为结构损坏返回 null");
    }

    @Test
    void pngIhdrParsesWidthAndHeight() {
        Dimension dim = ImageDimensionUtils.parse(pngIhdr(4032, 3024));
        assertNotNull(dim, "IHDR 块应解析出宽高");
        assertEquals(4032, dim.width(), "宽应取自 IHDR 块体无符号 4 字节大端");
        assertEquals(3024, dim.height(), "高应取自 IHDR 块体无符号 4 字节大端");
    }

    @Test
    void pngTruncatedReturnsNull() {
        byte[] bytes = pngIhdr(100, 100);
        assertNull(ImageDimensionUtils.parse(java.util.Arrays.copyOf(bytes, bytes.length - 1)),
                "IHDR 块体截断应返回 null");
    }

    @Test
    void pngFirstChunkNotIhdrReturnsNull() {
        // IHDR 类型位替换为 IDAT,首块类型不符视为非预期结构
        byte[] bytes = pngIhdr(100, 100);
        bytes[12] = 0x49;
        bytes[15] = 0x54;
        assertNull(ImageDimensionUtils.parse(bytes), "首块类型非 IHDR 应返回 null");
    }

    @Test
    void pngZeroWidthReturnsNull() {
        assertNull(ImageDimensionUtils.parse(pngIhdr(0, 100)), "零宽属非法尺寸应返回 null");
    }

    @Test
    void pngDimensionBeyondIntLimitReturnsNull() {
        // 0xFFFFFFFF 按无符号读为 4294967295,超出整型上限 2147483647
        assertNull(ImageDimensionUtils.parse(pngIhdr(0xFFFFFFFF, 100)), "超出整型上限的宽应返回 null");
    }

    @Test
    void webpReturnsNull() {
        assertNull(ImageDimensionUtils.parse(webp()), "WebP 暂不支持宽高解析应返回 null");
    }

    @Test
    void nullAndEmptyReturnNull() {
        assertNull(ImageDimensionUtils.parse(null), "null 输入应返回 null");
        assertNull(ImageDimensionUtils.parse(new byte[0]), "空输入应返回 null");
    }

    @Test
    void toJsonFormatsCompactJson() {
        assertEquals("{\"width\":4032,\"height\":3024}",
                ImageDimensionUtils.toJson(new Dimension(4032, 3024)), "JSON 串应为紧凑无空格格式,与 extra_attributes 存储约定一致");
    }

    @Test
    void fromJsonParsesWidthAndHeight() {
        Dimension dim = ImageDimensionUtils.fromJson("{\"width\":4032,\"height\":3024}");
        assertNotNull(dim, "合法扩展属性 JSON 应解析出宽高");
        assertEquals(4032, dim.width(), "宽应解析正确");
        assertEquals(3024, dim.height(), "高应解析正确");
    }

    @Test
    void fromJsonMissingKeyReturnsNull() {
        assertNull(ImageDimensionUtils.fromJson("{\"width\":4032}"), "缺少 height 键应返回 null");
    }

    @Test
    void fromJsonMalformedReturnsNull() {
        assertNull(ImageDimensionUtils.fromJson("{not-json"), "非法 JSON 应回返 null 不抛异常");
    }

    @Test
    void fromJsonNonIntegerValueReturnsNull() {
        assertNull(ImageDimensionUtils.fromJson("{\"width\":4032.5,\"height\":3024}"), "非整数宽应返回 null");
    }

    @Test
    void fromJsonNonPositiveValueReturnsNull() {
        assertNull(ImageDimensionUtils.fromJson("{\"width\":0,\"height\":3024}"), "零宽应返回 null");
    }

    @Test
    void fromJsonBeyondIntLimitReturnsNull() {
        assertNull(ImageDimensionUtils.fromJson("{\"width\":4294967295,\"height\":100}"),
                "超出整型上限的宽应返回 null");
    }

    @Test
    void fromJsonNullAndBlankReturnNull() {
        assertNull(ImageDimensionUtils.fromJson(null), "null 输入应返回 null");
        assertNull(ImageDimensionUtils.fromJson("  "), "空白输入应返回 null");
    }

    /** 一致性守护:枚举标记可解析的格式必须能被 parse 解析成功,未标记的必须解析失败,防止两处口径漂移 */
    @Test
    void dimensionParseableMarkAlignsWithParserCapability() {
        for (FileFormatEnums format : FileFormatEnums.values()) {
            byte[] sample = switch (format) {
                case JPG -> jpegSof0(4032, 3024);
                case PNG -> pngIhdr(4032, 3024);
                case WEBP -> webp();
            };
            Dimension dim = ImageDimensionUtils.parse(sample);
            if (format.dimensionParseable()) {
                assertNotNull(dim, format + " 标记宽高可解析,真实结构样本必须解析成功");
            } else {
                assertNull(dim, format + " 未标记宽高可解析,parse 必须返回 null");
            }
        }
    }
}
