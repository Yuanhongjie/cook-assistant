package com.assistant.cook.service.impl;

import com.assistant.cook.common.service.BaseService;
import com.assistant.cook.common.constant.CommonStatus;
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
 * 字典数据服务实现:启用项加载与树形装配逻辑下沉于此,
 * 类型解析委托 {@link DictTypeServiceImpl}。
 *
 * <p>装配规则(docs/字典模块设计.md 第 7 节):按类型整树加载启用项后两趟挂载——
 * 先为全部启用项建节点,再按序把各节点挂入父节点 children;
 * 父级停用或缺失的子树整体剔除(不提升为根);成环脏数据互相挂载但不可达根链,
 * 装配为单遍挂载、无循环遍历,结构上不会死循环。</p>
 */
@Service
public class DictDataServiceImpl extends BaseService<DictDataMapper, DictDataDO> implements DictDataService {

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
            // 批量容错语义:未知/停用类型返回空列表
            DictTypeDO type = dictTypeService.findEnabledByCode(code);
            result.put(code, type == null ? List.of() : assembleTree(loadEnabledItems(type.getId())));
        }
        return result;
    }

    /** 加载某类型的启用项,返回序即同层序:sort 升序、id 升序 */
    private List<DictDataDO> loadEnabledItems(Long typeId) {
        return mapper.selectList(new LambdaQueryWrapper<DictDataDO>()
                .eq(DictDataDO::getDictTypeId, typeId)
                .eq(DictDataDO::getStatus, CommonStatus.ENABLED)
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

    /** 编码归一化:去空格、跳过空段、去重且保持顺序(委托 {@link CodeUtils}) */
    private List<String> normalize(Collection<String> typeCodes) {
        return CodeUtils.normalize(typeCodes);
    }
}
