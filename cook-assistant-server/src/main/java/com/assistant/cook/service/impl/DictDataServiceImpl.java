package com.assistant.cook.service.impl;

import com.assistant.cook.common.service.BaseServiceImpl;
import com.assistant.cook.common.constant.CommonStatusConstants;
import com.assistant.cook.util.CodeUtils;
import com.assistant.cook.dto.dict.DictDataRespDTO;
import com.assistant.cook.entity.DictDataDO;
import com.assistant.cook.entity.DictTypeDO;
import com.assistant.cook.mapper.DictDataMapper;
import com.assistant.cook.service.DictDataService;
import com.assistant.cook.service.DictTypeService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 字典数据服务实现:整树装配用两趟挂载——先为全部启用项建节点,再按序挂入父节点 children;
 * 单遍挂载、无循环遍历,无死循环风险。
 */
@Service
public class DictDataServiceImpl extends BaseServiceImpl<DictDataMapper, DictDataDO> implements DictDataService {

    /** parent_id 为该值表示根节点 */
    private static final long ROOT_PARENT_ID = 0L;

    private final DictTypeService dictTypeService;

    public DictDataServiceImpl(DictTypeService dictTypeService) {
        this.dictTypeService = dictTypeService;
    }

    @Override
    public List<DictDataRespDTO> listByTypeCode(String typeCode) {
        DictTypeDO type = dictTypeService.requireEnabledByCode(typeCode);
        return assembleTree(loadEnabledItems(type.getId()));
    }

    @Override
    public Map<String, List<DictDataRespDTO>> listByTypeCodes(Collection<String> typeCodes) {
        Map<String, List<DictDataRespDTO>> result = new LinkedHashMap<>();
        for (String code : normalize(typeCodes)) {
            DictTypeDO type = dictTypeService.findEnabledByCode(code);
            result.put(code, type == null ? List.of() : assembleTree(loadEnabledItems(type.getId())));
        }
        return result;
    }

    /**
     * @description 加载某类型的启用项
     * @return 启用项列表,按 sort、id 升序(即同层序)
     */
    private List<DictDataDO> loadEnabledItems(Long typeId) {
        return baseMapper.selectList(new LambdaQueryWrapper<DictDataDO>()
                .eq(DictDataDO::getDictTypeId, typeId)
                .eq(DictDataDO::getStatus, CommonStatusConstants.ENABLED)
                .orderByAsc(DictDataDO::getSort)
                .orderByAsc(DictDataDO::getId));
    }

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

    private List<String> normalize(Collection<String> typeCodes) {
        return CodeUtils.normalize(typeCodes);
    }
}
