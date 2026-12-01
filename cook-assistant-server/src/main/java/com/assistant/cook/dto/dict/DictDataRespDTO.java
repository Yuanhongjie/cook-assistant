package com.assistant.cook.dto.dict;

import com.assistant.cook.entity.DictDataDO;

import java.util.ArrayList;
import java.util.List;

/**
 * 字典数据项视图对象:接口出参,树形结构(children 嵌套,叶子节点为空列表)。
 *
 * @param id       字典项 id(业务表引用此 id)
 * @param code     项编码,类型内全树唯一
 * @param name     项名称
 * @param parentId 父级字典项 id,0=根节点
 * @param sort     排序值,同层内小者在前
 * @param remark   备注
 * @param children 子节点列表,叶子节点为空列表
 */
public record DictDataRespDTO(Long id, String code, String name, Long parentId,
                         Integer sort, String remark, List<DictDataRespDTO> children) {

    /** 由实体构建节点,children 初始化为可变空列表,供树装配挂载子级 */
    public static DictDataRespDTO from(DictDataDO entity) {
        return new DictDataRespDTO(entity.getId(), entity.getCode(), entity.getName(),
                entity.getParentId(), entity.getSort(), entity.getRemark(), new ArrayList<>());
    }
}
