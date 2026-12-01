package com.assistant.cook.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.common.result.DictErrorCode;
import com.assistant.cook.entity.DictDataDO;
import com.assistant.cook.entity.DictTypeDO;
import com.assistant.cook.mapper.DictDataMapper;
import com.assistant.cook.mapper.DictTypeMapper;
import com.assistant.cook.service.DictService;
import com.assistant.cook.dto.dict.DictDataRespDTO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 字典只读查询服务实现。
 *
 * <p>装配规则(docs/字典模块设计.md 第 7 节):按类型整树加载启用项后两趟挂载——
 * 先为全部启用项建节点,再按序把各节点挂入父节点 children;
 * 父级停用或缺失的子树整体剔除(不提升为根);成环脏数据互相挂载但不可达根链,
 * 装配为单遍挂载、无循环遍历,结构上不会死循环。</p>
 */
@Service
public class DictServiceImpl implements DictService {

    /** parent_id 为该值表示根节点 */
    private static final long ROOT_PARENT_ID = 0L;

    /** 状态:启用 */
    private static final int STATUS_ENABLED = 1;

    private final DictTypeMapper dictTypeMapper;

    private final DictDataMapper dictDataMapper;

    public DictServiceImpl(DictTypeMapper dictTypeMapper, DictDataMapper dictDataMapper) {
        this.dictTypeMapper = dictTypeMapper;
        this.dictDataMapper = dictDataMapper;
    }

    @Override
    public List<DictDataRespDTO> listByTypeCode(String typeCode) {
        DictTypeDO type = requireEnabledType(typeCode);
        return assembleTree(loadEnabledItems(type.getId()));
    }

    @Override
    public Map<String, List<DictDataRespDTO>> listByTypeCodes(Collection<String> typeCodes) {
        Map<String, List<DictDataRespDTO>> result = new LinkedHashMap<>();
        for (String code : normalize(typeCodes)) {
            // 批量容错语义:未知/停用类型返回空列表
            DictTypeDO type = findEnabledType(code);
            result.put(code, type == null ? List.of() : assembleTree(loadEnabledItems(type.getId())));
        }
        return result;
    }

    /** 查启用类型:不存在或停用返回 null(批量容错路径使用) */
    private DictTypeDO findEnabledType(String typeCode) {
        if (typeCode == null || typeCode.isBlank()) {
            return null;
        }
        DictTypeDO type = dictTypeMapper.selectOne(new LambdaQueryWrapper<DictTypeDO>()
                .eq(DictTypeDO::getCode, typeCode));
        return type == null || type.getStatus() == null || type.getStatus() != STATUS_ENABLED ? null : type;
    }

    /** 查启用类型:不存在或停用抛 70001(单查严格路径使用) */
    private DictTypeDO requireEnabledType(String typeCode) {
        DictTypeDO type = findEnabledType(typeCode);
        if (type == null) {
            throw new BusinessException(DictErrorCode.DICT_TYPE_NOT_FOUND);
        }
        return type;
    }

    /** 加载某类型的启用项,返回序即同层序:sort 升序、id 升序 */
    private List<DictDataDO> loadEnabledItems(Long typeId) {
        return dictDataMapper.selectList(new LambdaQueryWrapper<DictDataDO>()
                .eq(DictDataDO::getDictTypeId, typeId)
                .eq(DictDataDO::getStatus, STATUS_ENABLED)
                .orderByAsc(DictDataDO::getSort)
                .orderByAsc(DictDataDO::getId));
    }

    /**
     * 两趟挂载式装配:第一趟为全部启用项建节点入表,第二趟按序挂载。
     * parentId=0 为根;父不在启用集合(停用/缺失/他类型脏数据)时整树剔除;
     * 成环节点不可达根链,自然不出现在结果中。
     */
    private List<DictDataRespDTO> assembleTree(List<DictDataDO> items) {
        Map<Long, DictDataRespDTO> nodeById = new LinkedHashMap<>();
        for (DictDataDO item : items) {
            nodeById.put(item.getId(), DictDataRespDTO.from(item));
        }
        List<DictDataRespDTO> roots = new ArrayList<>();
        for (DictDataDO item : items) {
            DictDataRespDTO node = nodeById.get(item.getId());
            Long parentId = item.getParentId();
            if (parentId == null || parentId == ROOT_PARENT_ID) {
                roots.add(node);
                continue;
            }
            DictDataRespDTO parent = nodeById.get(parentId);
            if (parent != null) {
                parent.children().add(node);
            }
        }
        return roots;
    }

    /** 编码归一化:去空格、跳过空段、去重且保持顺序 */
    private List<String> normalize(Collection<String> typeCodes) {
        if (typeCodes == null) {
            return List.of();
        }
        return typeCodes.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(code -> !code.isEmpty())
                .distinct()
                .toList();
    }
}
