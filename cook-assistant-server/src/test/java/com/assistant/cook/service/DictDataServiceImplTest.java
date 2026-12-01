package com.assistant.cook.service;

import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.entity.DictDataDO;
import com.assistant.cook.entity.DictTypeDO;
import com.assistant.cook.mapper.DictDataMapper;
import com.assistant.cook.mapper.DictTypeMapper;
import com.assistant.cook.dto.dict.DictDataRespDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 字典数据服务测试(H2 内存库):
 * 覆盖同层排序、单查严格与批量容错语义、停用子树隐藏、停用项过滤、
 * 成环脏数据剔除与批量入参归一化。
 */
@SpringBootTest
class DictDataServiceImplTest {

    @Autowired
    private DictTypeMapper dictTypeMapper;

    @Autowired
    private DictDataMapper dictDataMapper;

    @Autowired
    private DictDataService dictDataService;

    /** 插入一个字典类型,返回其 id */
    private Long insertType(String code, int status) {
        DictTypeDO type = new DictTypeDO();
        type.setCode(code);
        type.setName("测试类型-" + code);
        type.setStatus(status);
        dictTypeMapper.insert(type);
        return type.getId();
    }

    /** 插入一个字典数据项,返回其 id */
    private Long insertData(Long typeId, long parentId, String code, String name, int sort, int status) {
        DictDataDO item = new DictDataDO();
        item.setDictTypeId(typeId);
        item.setParentId(parentId);
        item.setCode(code);
        item.setName(name);
        item.setSort(sort);
        item.setStatus(status);
        dictDataMapper.insert(item);
        return item.getId();
    }

    @Test
    void listByTypeCodeShouldAssembleTreeInSiblingOrder() {
        Long typeId = insertType("svc_order", 1);
        Long rootA = insertData(typeId, 0, "root_a", "根A", 2, 1);
        Long childA1 = insertData(typeId, rootA, "root_a_c1", "根A子1", 1, 1);
        Long childA2 = insertData(typeId, rootA, "root_a_c2", "根A子2", 1, 1);
        insertData(typeId, 0, "root_b", "根B", 1, 1);

        List<DictDataRespDTO> tree = dictDataService.listByTypeCode("svc_order");

        // 根同层:sort 升序,根B(sort=1)在根A(sort=2)前
        assertEquals(2, tree.size());
        assertEquals("root_b", tree.get(0).code());
        assertEquals("root_a", tree.get(1).code());
        // 根A 的子级同 sort=1,按 id 升序:c1 插入早于 c2,故 c1 在前
        List<DictDataRespDTO> children = tree.get(1).children();
        assertEquals(2, children.size());
        assertEquals("root_a_c1", children.get(0).code());
        assertEquals("root_a_c2", children.get(1).code());
        // 叶子节点 children 为空列表,前端免判 null
        assertTrue(children.get(0).children().isEmpty());
    }

    @Test
    void listByTypeCodeShouldThrow70001WhenTypeMissing() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> dictDataService.listByTypeCode("svc_missing"));
        assertEquals(70001, ex.getCode());
    }

    @Test
    void listByTypeCodeShouldThrow70001WhenTypeDisabled() {
        insertType("svc_disabled_type", 0);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> dictDataService.listByTypeCode("svc_disabled_type"));
        assertEquals(70001, ex.getCode());
    }

    @Test
    void listByTypeCodeShouldHideSubtreeOfDisabledParent() {
        Long typeId = insertType("svc_hide", 1);
        insertData(typeId, 0, "live_root", "存活根", 1, 1);
        Long deadRoot = insertData(typeId, 0, "dead_root", "停用根", 2, 0);
        // 父停用、子启用:整棵子树不可见,子项不得提升为根
        insertData(typeId, deadRoot, "dead_child", "停用根的启用子项", 1, 1);

        List<DictDataRespDTO> tree = dictDataService.listByTypeCode("svc_hide");

        assertEquals(1, tree.size());
        assertEquals("live_root", tree.get(0).code());
        assertTrue(tree.stream().noneMatch(vo -> "dead_child".equals(vo.code())));
    }

    @Test
    void listByTypeCodeShouldFilterDisabledItems() {
        Long typeId = insertType("svc_filter", 1);
        insertData(typeId, 0, "on", "启用", 1, 1);
        insertData(typeId, 0, "off", "停用", 0, 0);

        List<DictDataRespDTO> tree = dictDataService.listByTypeCode("svc_filter");

        assertEquals(1, tree.size());
        assertEquals("on", tree.get(0).code());
    }

    @Test
    void listByTypeCodeShouldDropCycleDataWithoutHang() {
        Long typeId = insertType("svc_cycle", 1);
        Long a = insertData(typeId, 0, "cycle_a", "环A", 1, 1);
        Long b = insertData(typeId, 0, "cycle_b", "环B", 2, 1);
        // 构造成环脏数据:A.parent=B、B.parent=A,两节点均失去根链
        DictDataDO aRow = dictDataMapper.selectById(a);
        aRow.setParentId(b);
        dictDataMapper.updateById(aRow);
        DictDataDO bRow = dictDataMapper.selectById(b);
        bRow.setParentId(a);
        dictDataMapper.updateById(bRow);

        List<DictDataRespDTO> tree = dictDataService.listByTypeCode("svc_cycle");

        assertTrue(tree.isEmpty());
    }

    @Test
    void listByTypeCodesShouldNormalizeInputAndTolerateUnknownType() {
        Long typeId = insertType("svc_batch", 1);
        insertData(typeId, 0, "batch_root", "批量根", 1, 1);

        // 空段跳过、空格去除、重复编码去重;未知类型容错返回空列表而非抛错
        Map<String, List<DictDataRespDTO>> result = dictDataService.listByTypeCodes(
                Arrays.asList(" svc_batch ", "", "svc_none", "svc_batch"));

        assertEquals(2, result.size());
        assertEquals("batch_root", result.get("svc_batch").get(0).code());
        assertTrue(result.get("svc_none").isEmpty());
        assertTrue(result instanceof LinkedHashMap);
    }
}
