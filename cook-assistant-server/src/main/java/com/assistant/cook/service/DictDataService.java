package com.assistant.cook.service;

import com.assistant.cook.dto.dict.DictDataRespDTO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 字典数据服务:按字典类型查询启用项整树。
 * 类型解析委托 {@link DictTypeService},装配与边界语义见 docs/字典模块设计.md 第 7 节。
 */
public interface DictDataService {

    /**
     * 查询单个字典类型的启用项整树(严格语义)。
     *
     * @param typeCode 字典类型编码
     * @return 根节点列表,children 嵌套;同层按 sort 升序、id 升序
     * @throws com.assistant.cook.common.exception.BusinessException 类型不存在或已停用时抛 70001
     */
    List<DictDataRespDTO> listByTypeCode(String typeCode);

    /**
     * 批量查询多个字典类型的启用项整树(容错语义)。
     * 编码归一化:去空格、跳过空段、去重且保持顺序;
     * 类型不存在或停用时返回空列表,不抛异常。
     *
     * @param typeCodes 字典类型编码集合
     * @return key=类型编码(保持去重后顺序),value=该类型整树
     */
    Map<String, List<DictDataRespDTO>> listByTypeCodes(Collection<String> typeCodes);
}
