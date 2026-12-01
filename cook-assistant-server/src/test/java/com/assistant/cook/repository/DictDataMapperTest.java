package com.assistant.cook.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.assistant.cook.entity.DictData;
import com.assistant.cook.entity.DictType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * 字典实体与 Mapper 基础行为测试(H2 内存库):
 * 覆盖按类型查询排序与逻辑删除生效。
 */
@SpringBootTest
class DictDataMapperTest {

    @Autowired
    private DictTypeMapper dictTypeMapper;

    @Autowired
    private DictDataMapper dictDataMapper;

    @Test
    void insertAndQueryByTypeShouldReturnItemsInSortOrder() {
        DictType type = new DictType();
        type.setCode("it_unit_test");
        type.setName("食材单位-测试");
        type.setStatus(1);
        dictTypeMapper.insert(type);

        DictData spoon = new DictData();
        spoon.setDictTypeId(type.getId());
        spoon.setParentId(0L);
        spoon.setCode("spoon");
        spoon.setName("勺");
        spoon.setSort(2);
        spoon.setStatus(1);
        dictDataMapper.insert(spoon);

        DictData gram = new DictData();
        gram.setDictTypeId(type.getId());
        gram.setParentId(0L);
        gram.setCode("g");
        gram.setName("克");
        gram.setSort(1);
        gram.setStatus(1);
        dictDataMapper.insert(gram);

        List<DictData> items = dictDataMapper.selectList(new LambdaQueryWrapper<DictData>()
                .eq(DictData::getDictTypeId, type.getId())
                .eq(DictData::getStatus, 1)
                .orderByAsc(DictData::getSort)
                .orderByAsc(DictData::getId));

        assertEquals(2, items.size());
        assertEquals("g", items.get(0).getCode());
        assertEquals("spoon", items.get(1).getCode());
    }

    @Test
    void logicDeleteShouldHideRow() {
        DictType type = new DictType();
        type.setCode("it_ld_test");
        type.setName("逻辑删除-测试");
        type.setStatus(1);
        dictTypeMapper.insert(type);

        DictData item = new DictData();
        item.setDictTypeId(type.getId());
        item.setParentId(0L);
        item.setCode("pc");
        item.setName("个");
        item.setSort(1);
        item.setStatus(1);
        dictDataMapper.insert(item);

        dictDataMapper.deleteById(item.getId());

        assertNull(dictDataMapper.selectById(item.getId()));
    }
}
