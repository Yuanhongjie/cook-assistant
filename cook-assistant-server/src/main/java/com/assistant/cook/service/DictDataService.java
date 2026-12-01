package com.assistant.cook.service;

import com.assistant.cook.dto.dict.DictDataRespDTO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 字典数据服务:按类型查询启用项整树;父级停用或缺失的子树整体剔除,不提升为根,成环脏数据不可达根链。
 */
public interface DictDataService {

    /**
     * @description 单类型整树(严格语义)
     * @return 根节点列表,children 嵌套;同层按 sort、id 升序
     * @throws BusinessException 类型不存在或已停用(70001)
     */
    List<DictDataRespDTO> listByTypeCode(String typeCode);

    /**
     * @description 批量整树(容错语义):未知 / 停用类型返回空列表;编码先归一化
     * @return key=类型编码(保持去重后顺序),value=该类型整树
     */
    Map<String, List<DictDataRespDTO>> listByTypeCodes(Collection<String> typeCodes);
}
