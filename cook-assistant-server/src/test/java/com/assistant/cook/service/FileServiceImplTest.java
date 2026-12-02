package com.assistant.cook.service;
import com.assistant.cook.common.auth.UserContext;
import com.assistant.cook.common.dto.LoginUser;
import com.assistant.cook.common.enums.DownloadTargetTypeEnums;
import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.dto.DownloadTargetDTO;
import com.assistant.cook.common.storage.FileStorage;
import com.assistant.cook.common.enums.StorageTypeEnums;
import com.assistant.cook.dto.file.FileDownloadDecisionDTO;
import com.assistant.cook.dto.file.FileUploadRespDTO;
import com.assistant.cook.entity.FileMetaDO;
import com.assistant.cook.mapper.FileMetaMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.util.unit.DataSize;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.mock;
/**
 * 文件服务测试(H2 内存库 + 桩存储):
 * 覆盖上传编排(校验 → 生成对象键 → 写存储 → 落元数据 → 补偿)、
 * 公开直链解析与下载决策(公开直链 / 私有受保护目标互斥)。
 * 服务直注唯一 FileStorage bean,测试以 @Primary 桩存储顶替条件装配的本地实现。
 */
@SpringBootTest
class FileServiceImplTest {
    /** 与测试 yml 的 file.max-size 一致;超限用例按该值 + 1 构造数据 */
    private static final DataSize MAX_SIZE = DataSize.ofMegabytes(10);
    /** 与测试 yml 的 file.public-base-url 一致;用于断言直链拼接结果 */
    private static final String PUBLIC_BASE_URL = "http://localhost:8090/files";
    @Autowired
    private FileService fileService;
    @Autowired
    private FileMetaMapper fileMetaMapper;
    /** 测试桩:记录 store / delete 调用的存储替身,经 StorageStubConfig 以 @Primary 顶替真实实现 */
    @Autowired
    private RecordingStorage recordingStorage;
    @BeforeEach
    void setUp() {
        UserContext.set(new LoginUser(9L, null));
        // 桩是单例 bean,用例间必须清空记录,否则断言会吃到上一个用例的写入
        recordingStorage.storedKeys.clear();
        recordingStorage.storedContentTypes.clear();
        recordingStorage.deletedKeys.clear();
    }
    @AfterEach
    void tearDown() {
        UserContext.clear();
    }
    /** 构造 256 字节假 JPEG 数据(仅前 3 字节魔数,探测只看头部) */
    private MockMultipartFile fakeJpg() {
        return new MockMultipartFile("file", "cover.jpg", "image/jpeg", fakeJpgBytes());
    }
    private byte[] fakeJpgBytes() {
        byte[] bytes = new byte[256];
        bytes[0] = (byte) 0xFF;
        bytes[1] = (byte) 0xD8;
        bytes[2] = (byte) 0xFF;
        return bytes;
    }
    /** 按对象键查元数据行(上传与测试共用同一 key 才能对上行) */
    private FileMetaDO rowByKey(String key) {
        return fileMetaMapper.selectOne(new LambdaQueryWrapper<FileMetaDO>().eq(FileMetaDO::getStorageKey, key));
    }
    @Test
    void uploadStoresObjectWithPublicPrefixAndPersistsRow() {
        FileUploadRespDTO resp = fileService.upload(fakeJpg(), "recipe_cover", "public");
        assertEquals(1, recordingStorage.storedKeys.size(), "公开上传应写入恰好一个对象");
        String key = recordingStorage.storedKeys.get(0);
        assertTrue(key.startsWith("public/"), "公开上传对象键应以 public/ 为前缀: " + key);
        assertEquals("image/jpeg", recordingStorage.storedContentTypes.get(0), "存储收到的 contentType 应为魔数判定值");
        FileMetaDO row = rowByKey(key);
        assertNotNull(row, "按对象键应能在库中查到元数据行");
        assertEquals(1, row.getVisibility(), "公开上传落库 visibility 应为 1");
        assertEquals(1, row.getStorageType(), "本地存储落库 storage_type 应为 1");
        assertEquals("recipe_cover", row.getBizType(), "业务用途应原样落库");
        assertEquals(9L, row.getCreateBy(), "create_by 应取当前登录用户 id");
        assertEquals(row.getId(), resp.fileId(), "响应 id 应为落库主键");
        assertEquals(PUBLIC_BASE_URL + "/" + key, resp.url(), "响应 url 应为存储实现拼接的直链");
        assertEquals("public", resp.visibility(), "响应 visibility 应为策略字符串");
        assertEquals("image/jpeg", resp.contentType(), "响应 contentType 应为魔数判定值");
        assertEquals(256L, resp.size(), "响应 size 应为文件字节数");
    }
    @Test
    void uploadPrivateUsesPrivatePrefix() {
        FileUploadRespDTO resp = fileService.upload(fakeJpg(), "user_avatar", "private");
        assertEquals(1, recordingStorage.storedKeys.size(), "私有上传应写入恰好一个对象");
        String key = recordingStorage.storedKeys.get(0);
        assertTrue(key.startsWith("private/"), "私有上传对象键应以 private/ 为前缀: " + key);
        FileMetaDO row = rowByKey(key);
        assertNotNull(row, "按对象键应能在库中查到元数据行");
        assertEquals(2, row.getVisibility(), "私有上传落库 visibility 应为 2");
        assertNull(resp.url(), "私有文件上传响应的 url 应为 null,直链仅公开文件提供");
        assertEquals(resp.fileId(), row.getId(), "响应 id 应为落库主键");
    }
    @Test
    void uploadEmptyFileThrows80001() {
        MockMultipartFile empty = new MockMultipartFile("file", "empty.jpg", "image/jpeg", new byte[0]);
        BusinessException ex = assertThrows(BusinessException.class, () -> fileService.upload(empty, "recipe_cover", "public"),
                "空文件应抛 FILE_EMPTY");
        assertEquals(80001, ex.getCode(), "空文件错误码应为 80001");
        assertTrue(recordingStorage.storedKeys.isEmpty(), "空文件不应触发任何存储写入");
    }
    @Test
    void uploadUnknownMagicThrows80003() {
        MockMultipartFile unknown = new MockMultipartFile("file", "doc.bin", "application/octet-stream", new byte[64]);
        BusinessException ex = assertThrows(BusinessException.class, () -> fileService.upload(unknown, "recipe_cover", "public"),
                "魔数不命中白名单应抛 FILE_TYPE_UNSUPPORTED");
        assertEquals(80003, ex.getCode(), "类型不支持错误码应为 80003");
        assertTrue(recordingStorage.storedKeys.isEmpty(), "类型不命中不应触发任何存储写入");
    }
    @Test
    void uploadOversizeThrows80002() {
        // 超限数据不带任何合法魔数,可同时证明大小校验先于内容探测
        byte[] oversized = new byte[(int) (MAX_SIZE.toBytes() + 1)];
        MockMultipartFile big = new MockMultipartFile("file", "big.jpg", "image/jpeg", oversized);
        BusinessException ex = assertThrows(BusinessException.class, () -> fileService.upload(big, "recipe_cover", "public"),
                "超过大小上限应抛 FILE_TOO_LARGE");
        assertEquals(80002, ex.getCode(), "超限错误码应为 80002");
        assertTrue(recordingStorage.storedKeys.isEmpty(), "超限文件不应触发任何存储写入");
    }
    @Test
    void uploadInvalidBizTypeThrows80005() {
        BusinessException ex = assertThrows(BusinessException.class, () -> fileService.upload(fakeJpg(), "unknown_biz", "public"),
                "未知业务用途应抛 BIZ_TYPE_INVALID");
        assertEquals(80005, ex.getCode(), "业务用途不合法错误码应为 80005");
        assertTrue(recordingStorage.storedKeys.isEmpty(), "参数不合法不应触发任何存储写入");
    }
    @Test
    void uploadInvalidVisibilityThrows80006() {
        BusinessException ex = assertThrows(BusinessException.class, () -> fileService.upload(fakeJpg(), "recipe_cover", "secret"),
                "未知访问策略应抛 VISIBILITY_INVALID");
        assertEquals(80006, ex.getCode(), "访问策略不合法错误码应为 80006");
        assertTrue(recordingStorage.storedKeys.isEmpty(), "参数不合法不应触发任何存储写入");
    }
    @Test
    void uploadSanitizesOriginalName() {
        fileService.upload(new MockMultipartFile("file", "../../a b<>.jpg", "image/jpeg", fakeJpgBytes()),
                "recipe_cover", "public");
        String key = recordingStorage.storedKeys.get(0);
        FileMetaDO row = rowByKey(key);
        assertNotNull(row, "按对象键应能在库中查到元数据行");
        String storedName = row.getOriginalName();
        assertNotNull(storedName, "常规文件名不应被清空");
        assertFalse(storedName.contains("/") || storedName.contains("\\"),
                "落库原始文件名不应含路径分隔符: " + storedName);
        assertTrue(storedName.length() <= 255, "落库原始文件名不得超过 255 字符");
        assertEquals("....a b<>.jpg", storedName, "落库原始文件名应只剔除路径分隔符与控制字符,句点保留");
    }
    /**
     * 落库失败补偿用例:把服务内 mapper 边界临时替换为抛 DuplicateKeyException 的 Mockito 替身,
     * 验证已写对象被补偿删除且对外转 80007,结束后立即还原真实 mapper 不影响其他用例。
     * (不直接用 @MockitoBean:该注解按类级整体替换 bean,无法只作用于单个用例且保留其余用例的真实 H2 mapper。)
     */
    @Test
    void insertFailureCompensatesStoredObject() {
        FileMetaMapper failureMapper = mock(FileMetaMapper.class);
        willThrow(new DuplicateKeyException("模拟唯一键冲突")).given(failureMapper).insert(any(FileMetaDO.class));
        FileMetaMapper realMapper = (FileMetaMapper) ReflectionTestUtils.getField(fileService, "mapper");
        ReflectionTestUtils.setField(fileService, "mapper", failureMapper);
        try {
            BusinessException ex = assertThrows(BusinessException.class,
                    () -> fileService.upload(fakeJpg(), "recipe_cover", "public"),
                    "落库失败应转 STORAGE_WRITE_FAILED");
            assertEquals(80007, ex.getCode(), "落库失败错误码应为 80007");
        } finally {
            ReflectionTestUtils.setField(fileService, "mapper", realMapper);
        }
        assertEquals(1, recordingStorage.deletedKeys.size(), "补偿应恰好删除一个已写对象");
        assertEquals(recordingStorage.storedKeys.get(0), recordingStorage.deletedKeys.get(0),
                "补偿删除的对象键应与已写入对象键一致");
    }
    @Test
    void publicUrlReturnsNullForPrivateAndMissing() {
        FileUploadRespDTO resp = fileService.upload(fakeJpg(), "user_avatar", "private");
        assertNull(fileService.publicUrl(resp.fileId()), "私有文件直链应为 null");
        assertNull(fileService.publicUrl(999_999L), "不存在文件的直链应为 null");
    }
    @Test
    void publicUrlsMapsEveryRequestedId() {
        Long publicId = fileService.upload(fakeJpg(), "recipe_cover", "public").fileId();
        Long privateId = fileService.upload(fakeJpg(), "user_avatar", "private").fileId();
        Long missingId = 999_999L;
        Map<Long, String> urls = fileService.publicUrls(List.of(publicId, privateId, missingId));
        assertEquals(List.of(publicId, privateId, missingId), List.copyOf(urls.keySet()),
                "每个入参 id 都应有条目且保持入参顺序");
        assertEquals(PUBLIC_BASE_URL + "/" + recordingStorage.storedKeys.get(0), urls.get(publicId),
                "公开文件应给出直链");
        assertNull(urls.get(privateId), "私有文件条目值应为 null");
        assertNull(urls.get(missingId), "不存在文件条目值应为 null");
    }
    @Test
    void downloadPublicReturnsPublicUrlDecision() {
        FileUploadRespDTO resp = fileService.upload(fakeJpg(), "recipe_cover", "public");
        FileDownloadDecisionDTO decision = fileService.download(resp.fileId());
        assertEquals("image/jpeg", decision.contentType(), "下载决策应携带魔数判定内容类型");
        assertEquals("cover.jpg", decision.originalName(), "下载决策应携带落库原始文件名");
        assertEquals(PUBLIC_BASE_URL + "/" + recordingStorage.storedKeys.get(0), decision.target().value(),
                "公开文件决策应给出直链");
        assertEquals(DownloadTargetTypeEnums.REDIRECT, decision.target().type(),
                "公开文件应表达为 302 直链下载目标");
    }
    @Test
    void downloadPrivateByOwnerReturnsProtectedTarget() {
        FileUploadRespDTO resp = fileService.upload(fakeJpg(), "user_avatar", "private");
        FileDownloadDecisionDTO decision = fileService.download(resp.fileId());
        assertNotNull(decision.target(), "上传人取私有文件应拿到受保护下载目标");
        assertEquals(DownloadTargetTypeEnums.X_ACCEL_REDIRECT, decision.target().type(),
                "本地存储私有文件应走 X-Accel-Redirect");
        assertEquals("/_protected/" + recordingStorage.storedKeys.get(0), decision.target().value(),
                "内部跳转路径应为 /_protected/ + 对象键");
    }
    @Test
    void downloadPrivateByOtherThrows80008() {
        FileUploadRespDTO resp = fileService.upload(fakeJpg(), "user_avatar", "private");
        UserContext.set(new LoginUser(8L, null));
        BusinessException ex = assertThrows(BusinessException.class, () -> fileService.download(resp.fileId()),
                "非上传人取私有文件应抛 FILE_ACCESS_DENIED");
        assertEquals(80008, ex.getCode(), "无权访问错误码应为 80008");
    }
    @Test
    void downloadMissingThrows80009() {
        BusinessException ex = assertThrows(BusinessException.class, () -> fileService.download(999_999L),
                "文件不存在应抛 FILE_NOT_FOUND");
        assertEquals(80009, ex.getCode(), "文件不存在错误码应为 80009");
    }
    @Test
    void downloadLogicalDeletedThrows80009() {
        FileUploadRespDTO resp = fileService.upload(fakeJpg(), "recipe_cover", "public");
        fileMetaMapper.deleteById(resp.fileId());
        BusinessException ex = assertThrows(BusinessException.class, () -> fileService.download(resp.fileId()),
                "已逻辑删除文件应抛 FILE_NOT_FOUND");
        assertEquals(80009, ex.getCode(), "逻辑删除后错误码应为 80009");
    }
    @Test
    void downloadDirtyStorageTypeRowIgnoredByCurrentStorage() {
        Long dirtyId = insertDirtyStorageTypeRow();
        FileDownloadDecisionDTO decision = fileService.download(dirtyId);
        assertEquals(PUBLIC_BASE_URL + "/public/dirty/00/dirty.jpg", decision.target().value(),
                "storage_type 列不参与运行时路由,脏行按当前存储实现出直链");
        assertEquals(DownloadTargetTypeEnums.REDIRECT, decision.target().type(),
                "公开脏行同样表达为 302 直链下载目标");
    }
    @Test
    void publicUrlsIgnoreStorageTypeColumn() {
        Long dirtyId = insertDirtyStorageTypeRow();
        Long goodId = fileService.upload(fakeJpg(), "recipe_cover", "public").fileId();
        Map<Long, String> urls = fileService.publicUrls(List.of(dirtyId, goodId));
        assertEquals(PUBLIC_BASE_URL + "/public/dirty/00/dirty.jpg", urls.get(dirtyId),
                "storage_type 列不参与直链解析,脏行也按当前存储实现出 URL");
        assertEquals(PUBLIC_BASE_URL + "/" + recordingStorage.storedKeys.get(0), urls.get(goodId),
                "正常行直链不受脏行影响");
    }
    /** 直接落一行 storage_type 为未知值(99)的脏数据,模拟历史脏行;该列仅留档,不影响路由 */
    private Long insertDirtyStorageTypeRow() {
        FileMetaDO dirty = new FileMetaDO();
        dirty.setStorageType(99);
        dirty.setStorageKey("public/dirty/00/dirty.jpg");
        dirty.setVisibility(1);
        dirty.setContentType("image/jpeg");
        dirty.setFileSize(10L);
        dirty.setBizType("recipe_cover");
        dirty.setCreateBy(9L);
        fileMetaMapper.insert(dirty);
        return dirty.getId();
    }
    /** 桩存储配置:@Primary 顶替条件装配的本地实现,服务直注的 FileStorage 即此桩 */
    @TestConfiguration
    static class StorageStubConfig {
        @Bean
        @Primary
        RecordingStorage recordingStorage() {
            return new RecordingStorage();
        }
    }
    /** 测试桩:LOCAL 类型的记录式实现,只记录 store / delete 调用,URL 与下载目标按本地实现语义拼接 */
    private static final class RecordingStorage implements FileStorage {
        final List<String> storedKeys = new ArrayList<>();
        final List<String> storedContentTypes = new ArrayList<>();
        final List<String> deletedKeys = new ArrayList<>();
        @Override
        public StorageTypeEnums type() {
            return StorageTypeEnums.LOCAL;
        }
        @Override
        public void store(String key, InputStream in, long size, String contentType) {
            storedKeys.add(key);
            storedContentTypes.add(contentType);
        }
        @Override
        public void delete(String key) {
            deletedKeys.add(key);
        }
        @Override
        public String publicUrl(String key) {
            return PUBLIC_BASE_URL + "/" + key;
        }
        @Override
        public DownloadTargetDTO protectedDownload(String key) {
            return new DownloadTargetDTO(DownloadTargetTypeEnums.X_ACCEL_REDIRECT, "/_protected/" + key);
        }
    }
}
