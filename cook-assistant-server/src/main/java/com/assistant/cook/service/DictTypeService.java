package com.assistant.cook.service;

import com.assistant.cook.entity.DictTypeDO;

/**
 * 字典类型服务:按编码解析字典类型。
 */
public interface DictTypeService {

    /**
     * 查启用类型(容错语义):不存在、编码为空或已停用返回 null,不抛异常。
     *
     * @param typeCode 字典类型编码
     * @return 启用中的类型,未命中返回 null
     */
    DictTypeDO findEnabledByCode(String typeCode);

    /**
     * 查启用类型(严格语义):不存在或已停用抛 70001。
     *
     * @param typeCode 字典类型编码
     * @return 启用中的类型
     * @throws com.assistant.cook.common.exception.BusinessException 类型不存在或已停用时抛 70001
     */
    DictTypeDO requireEnabledByCode(String typeCode);
}
