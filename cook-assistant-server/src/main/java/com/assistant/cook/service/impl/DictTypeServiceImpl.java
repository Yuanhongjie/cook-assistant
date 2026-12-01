package com.assistant.cook.service.impl;

import com.assistant.cook.common.service.BaseService;
import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.common.constant.CommonStatus;
import com.assistant.cook.common.result.DictErrorCode;
import com.assistant.cook.entity.DictTypeDO;
import com.assistant.cook.mapper.DictTypeMapper;
import com.assistant.cook.service.DictTypeService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;

/**
 * 字典类型服务实现:类型解析逻辑下沉于此。
 * 继承 BaseService 获得按 id 单查等通用能力,类型编码查询为本模块特有逻辑。
 */
@Service
public class DictTypeServiceImpl extends BaseService<DictTypeMapper, DictTypeDO> implements DictTypeService {

    @Override
    public DictTypeDO findEnabledByCode(String typeCode) {
        if (typeCode == null || typeCode.isBlank()) {
            return null;
        }
        DictTypeDO type = mapper.selectOne(new LambdaQueryWrapper<DictTypeDO>()
                .eq(DictTypeDO::getCode, typeCode));
        return type == null || type.getStatus() == null || type.getStatus() != CommonStatus.ENABLED ? null : type;
    }

    @Override
    public DictTypeDO requireEnabledByCode(String typeCode) {
        DictTypeDO type = findEnabledByCode(typeCode);
        if (type == null) {
            throw new BusinessException(DictErrorCode.DICT_TYPE_NOT_FOUND);
        }
        return type;
    }
}
