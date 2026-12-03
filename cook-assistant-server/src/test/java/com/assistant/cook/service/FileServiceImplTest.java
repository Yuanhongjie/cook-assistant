package com.assistant.cook.service;

import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.common.storage.FileStorage;
import com.assistant.cook.dto.file.FileInfoRespDTO;
import com.assistant.cook.entity.FileMetaDO;
import com.assistant.cook.errorcode.FileErrorCode;
import com.assistant.cook.mapper.FileMetaMapper;
import com.assistant.cook.service.impl.FileServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 文件服务纯单测:仅覆盖不依赖登录态与存储 IO 的元信息查询逻辑。
 * mapper 为泛型基类字段注入,不便走构造替换,按测试侧反射注入 Mockito 打桩
 * (生产侧不增设测试专用构造器,见 00 §3.7);上传 / 下载含存储 IO 与登录态语义,
 * 归真实环境验证,不在单测覆盖。
 */
class FileServiceImplTest {

    private FileMetaMapper mapper;

    private FileServiceImpl service;

    @BeforeEach
    void setUp() {
        mapper = mock(FileMetaMapper.class);
        service = new FileServiceImpl(mock(FileStorage.class), 1024L);
        ReflectionTestUtils.setField(service, "mapper", mapper);
    }

    /** 构造已落库的元数据行,仅设置 info 逻辑关心的字段 */
    private FileMetaDO meta(Long fileId, String extraAttributes) {
        FileMetaDO meta = new FileMetaDO();
        meta.setId(fileId);
        meta.setExtraAttributes(extraAttributes);
        return meta;
    }

    @Test
    void infoReturnsDimensionsFromExtraAttributes() {
        when(mapper.selectById(1L)).thenReturn(meta(1L, "{\"width\":4032,\"height\":3024}"));
        FileInfoRespDTO info = service.info(1L);
        assertEquals(1L, info.fileId(), "出参 fileId 应回显查询 id");
        assertEquals(4032, info.width(), "宽应取自扩展属性 JSON");
        assertEquals(3024, info.height(), "高应取自扩展属性 JSON");
    }

    @Test
    void infoReturnsNullDimensionsWithoutExtraAttributes() {
        when(mapper.selectById(2L)).thenReturn(meta(2L, null));
        FileInfoRespDTO info = service.info(2L);
        assertNull(info.width(), "无扩展属性时宽应为 null");
        assertNull(info.height(), "无扩展属性时高应为 null");
    }

    @Test
    void infoThrowsNotFoundForMissingFile() {
        when(mapper.selectById(9L)).thenReturn(null);
        BusinessException e = assertThrows(BusinessException.class, () -> service.info(9L),
                "文件不存在应抛业务异常");
        assertEquals(FileErrorCode.FILE_NOT_FOUND.getCode(), e.getCode(), "业务码应为 80009");
    }
}
