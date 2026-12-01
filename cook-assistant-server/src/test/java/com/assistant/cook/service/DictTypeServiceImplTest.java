package com.assistant.cook.service;

import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.entity.DictTypeDO;
import com.assistant.cook.mapper.DictTypeMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 字典类型服务测试(H2 内存库):
 * 覆盖按编码解析的容错语义(未命中返回 null)与严格语义(未命中抛 70001)。
 */
@SpringBootTest
class DictTypeServiceImplTest {

    @Autowired
    private DictTypeMapper dictTypeMapper;

    @Autowired
    private DictTypeService dictTypeService;

    private void insertType(String code, int status) {
        DictTypeDO type = new DictTypeDO();
        type.setCode(code);
        type.setName("测试类型-" + code);
        type.setStatus(status);
        dictTypeMapper.insert(type);
    }

    @Test
    void findEnabledByCodeShouldReturnEnabledType() {
        insertType("tsvc_hit", 1);

        DictTypeDO type = dictTypeService.findEnabledByCode("tsvc_hit");

        assertNotNull(type);
        assertEquals("tsvc_hit", type.getCode());
    }

    @Test
    void findEnabledByCodeShouldReturnNullWhenMissingOrDisabledOrBlank() {
        insertType("tsvc_off", 0);

        assertNull(dictTypeService.findEnabledByCode("tsvc_missing"));
        assertNull(dictTypeService.findEnabledByCode("tsvc_off"));
        assertNull(dictTypeService.findEnabledByCode("  "));
        assertNull(dictTypeService.findEnabledByCode(null));
    }

    @Test
    void requireEnabledByCodeShouldThrow70001WhenMissingOrDisabled() {
        insertType("tsvc_req_off", 0);

        BusinessException missing = assertThrows(BusinessException.class,
                () -> dictTypeService.requireEnabledByCode("tsvc_req_missing"));
        assertEquals(70001, missing.getCode());

        BusinessException disabled = assertThrows(BusinessException.class,
                () -> dictTypeService.requireEnabledByCode("tsvc_req_off"));
        assertEquals(70001, disabled.getCode());
    }
}
