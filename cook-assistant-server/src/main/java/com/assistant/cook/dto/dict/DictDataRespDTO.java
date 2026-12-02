package com.assistant.cook.dto.dict;

import com.assistant.cook.entity.DictDataDO;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;
import java.util.List;

/**
 * 字典数据项出参,树形结构:children 嵌套、叶子为空列表,parentId=0 为根;code 类型内全树唯一。
 */
public record DictDataRespDTO(Long dictDataId, String code, String name,
                         @Schema(description = "父级 id,0 表示根节点") Long parentId,
                         Integer sort, String remark,
                         @Schema(description = "子级列表,叶子为空列表") List<DictDataRespDTO> children) {

    /**
     * @description 由实体构建树节点,children 初始化为可变空列表,供装配挂载子级
     * @return 字典项树节点
     */
    public static DictDataRespDTO from(DictDataDO entity) {
        return new DictDataRespDTO(entity.getId(), entity.getCode(), entity.getName(),
                entity.getParentId(), entity.getSort(), entity.getRemark(), new ArrayList<>());
    }
}
