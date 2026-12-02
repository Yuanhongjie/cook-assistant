package com.assistant.cook.mapper;
import com.assistant.cook.entity.FileMetaDO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
/**
 * 文件元数据实体与 Mapper 基础行为测试(H2 内存库):
 * 覆盖全字段插入回读与逻辑删除生效。
 */
@SpringBootTest
class FileMetaMapperTest {
    @Autowired
    private FileMetaMapper fileMetaMapper;
    @Test
    void insertAndSelectPersistsAllColumns() {
        FileMetaDO meta = new FileMetaDO();
        meta.setStorageType(1);
        meta.setStorageKey("public/2026/12/02/3f2a8b1c9d4e5f60718293a4b5c6d7e8.jpg");
        meta.setVisibility(1);
        meta.setOriginalName("封面.jpg");
        meta.setContentType("image/jpeg");
        meta.setFileSize(204800L);
        meta.setBizType("recipe_cover");
        meta.setCreateBy(1L);
        meta.setUpdateBy(2L);
        fileMetaMapper.insert(meta);
        assertNotNull(meta.getId(), "插入后应回填数据库自增主键");
        FileMetaDO loaded = fileMetaMapper.selectById(meta.getId());
        assertNotNull(loaded, "按主键应能查回刚插入的记录");
        assertEquals(1, loaded.getStorageType(), "storage_type 应持久化");
        assertEquals("public/2026/12/02/3f2a8b1c9d4e5f60718293a4b5c6d7e8.jpg", loaded.getStorageKey(), "storage_key 应持久化");
        assertEquals(1, loaded.getVisibility(), "visibility 应持久化");
        assertEquals("封面.jpg", loaded.getOriginalName(), "original_name 应持久化");
        assertEquals("image/jpeg", loaded.getContentType(), "content_type 应持久化");
        assertEquals(204800L, loaded.getFileSize(), "file_size 应持久化");
        assertEquals("recipe_cover", loaded.getBizType(), "biz_type 应持久化");
        assertEquals(1L, loaded.getCreateBy(), "create_by 应持久化");
        assertEquals(2L, loaded.getUpdateBy(), "update_by 应持久化");
        assertNotNull(loaded.getCreateTime(), "create_time 应由数据库默认值填充");
        assertNotNull(loaded.getUpdateTime(), "update_time 应由数据库默认值填充");
        assertEquals(0, loaded.getIsDeleted(), "新插入记录 is_deleted 应为默认值 0");
    }
    @Test
    void deleteByIdIsLogicalDelete() {
        FileMetaDO meta = new FileMetaDO();
        meta.setStorageType(2);
        meta.setStorageKey("private/2026/12/02/0a1b2c3d4e5f60718293a4b5c6d7e8f9.png");
        meta.setVisibility(2);
        meta.setContentType("image/png");
        meta.setFileSize(1024L);
        meta.setBizType("user_avatar");
        meta.setCreateBy(1L);
        fileMetaMapper.insert(meta);
        fileMetaMapper.deleteById(meta.getId());
        assertNull(fileMetaMapper.selectById(meta.getId()), "deleteById 走 @TableLogic 逻辑删除,查回应为 null");
    }
}
