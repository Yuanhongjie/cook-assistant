package com.assistant.cook.common.util;

import com.assistant.cook.common.enums.FileFormatEnums;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 文件类型探测测试:覆盖各格式魔数命中、全签名长度边界、伪装内容拒绝与空/短数据兜底。
 */
class FileTypeUtilsTest {

    @Test
    void detectsJpgByMagic() {
        byte[] data = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0x00};
        assertEquals(Optional.of(FileFormatEnums.JPG), FileTypeUtils.detect(data), "FF D8 FF 头部应识别为 JPG");
    }

    @Test
    void detectsPngByFullSignature() {
        byte[] full = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
        assertEquals(Optional.of(FileFormatEnums.PNG), FileTypeUtils.detect(full), "PNG 8 字节全签名应命中");
        byte[] truncated = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A};
        assertEquals(Optional.empty(), FileTypeUtils.detect(truncated), "PNG 前 7 字节不应命中,钉住全签名校验");
    }

    @Test
    void detectsWebpByRiffAndWebp() {
        byte[] riff = "RIFF".getBytes();
        byte[] webp = "WEBP".getBytes();
        byte[] data = new byte[riff.length + 4 + webp.length];
        System.arraycopy(riff, 0, data, 0, riff.length);
        // 偏移 4~7 为文件长度占位字节,取非零值钉住「不读该段」的契约
        data[4] = 0x12;
        data[5] = 0x34;
        data[6] = 0x56;
        data[7] = 0x78;
        System.arraycopy(webp, 0, data, 8, webp.length);
        assertEquals(Optional.of(FileFormatEnums.WEBP), FileTypeUtils.detect(data), "RIFF…WEBP 头部应识别为 WEBP");
    }

    @Test
    void rejectsGifAndTextAndSvg() {
        assertEquals(Optional.empty(), FileTypeUtils.detect("GIF8".getBytes()), "GIF8 不在白名单,应返回 empty");
        assertEquals(Optional.empty(), FileTypeUtils.detect("just plain text".getBytes()), "纯文本应返回 empty");
        assertEquals(Optional.empty(),
                FileTypeUtils.detect("<svg xmlns=\"http://www.w3.org/2000/svg\"></svg>".getBytes()),
                "SVG 伪装图片应返回 empty");
    }

    @Test
    void returnsEmptyOnNullOrShortData() {
        assertEquals(Optional.empty(), FileTypeUtils.detect(null), "null 输入应返回 empty");
        assertEquals(Optional.empty(), FileTypeUtils.detect(new byte[0]), "空数组应返回 empty");
        assertEquals(Optional.empty(), FileTypeUtils.detect(new byte[]{(byte) 0xFF, (byte) 0xD8}),
                "不足 3 字节的 JPG 前缀应返回 empty");
        assertEquals(Optional.empty(), FileTypeUtils.detect("RIFF0000WEB".getBytes()),
                "WEBP 头不完整(11 字节)应返回 empty");
    }
}
