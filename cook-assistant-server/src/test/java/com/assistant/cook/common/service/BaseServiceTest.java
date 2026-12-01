package com.assistant.cook.common.service;

import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.common.result.DictErrorCode;
import com.assistant.cook.entity.DictTypeDO;
import com.assistant.cook.mapper.DictTypeMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Service 基类测试(H2 内存库):
 * 借用 DictTypeMapper 验证 requireById 命中/未命中与 findById 未命中返回 null。
 */
@SpringBootTest
@Import(BaseServiceTest.DictTypeBaseService.class)
class BaseServiceTest {

    @Autowired
    private DictTypeMapper dictTypeMapper;

    /** 测试用实现:挂载 DictTypeMapper 与字典模块"类型不存在"错误码 */
    @org.springframework.stereotype.Service
    static class DictTypeBaseService extends BaseService<DictTypeMapper, DictTypeDO> {
    }

    @Autowired
    private DictTypeBaseService service;

    @Test
    void requireByIdShouldReturnRecordWhenPresent() {
        DictTypeDO type = insertType("it_bs_hit");

        DictTypeDO found = service.requireById(type.getId(), DictErrorCode.DICT_TYPE_NOT_FOUND);

        // selectById 重新查库返回新实例,按 id 与 code 断言内容一致
        assertEquals(type.getId(), found.getId());
        assertEquals("it_bs_hit", found.getCode());
    }

    @Test
    void requireByIdShouldThrowWhenAbsent() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.requireById(999999L, DictErrorCode.DICT_TYPE_NOT_FOUND));

        assertEquals(DictErrorCode.DICT_TYPE_NOT_FOUND.getCode(), ex.getCode());
        assertEquals(DictErrorCode.DICT_TYPE_NOT_FOUND.getMessage(), ex.getMessage());
    }

    @Test
    void requireByIdShouldThrowAfterLogicDelete() {
        DictTypeDO type = insertType("it_bs_deleted");
        dictTypeMapper.deleteById(type.getId());

        assertThrows(BusinessException.class,
                () -> service.requireById(type.getId(), DictErrorCode.DICT_TYPE_NOT_FOUND));
    }

    @Test
    void findByIdShouldReturnNullWhenAbsent() {
        assertNull(service.findById(999999L));
    }

    private DictTypeDO insertType(String code) {
        DictTypeDO type = new DictTypeDO();
        type.setCode(code);
        type.setName("BaseService-测试");
        type.setStatus(1);
        dictTypeMapper.insert(type);
        return type;
    }
}
