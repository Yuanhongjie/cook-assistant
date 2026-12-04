package com.assistant.cook.service.impl;

import com.assistant.cook.common.service.BaseServiceImpl;
import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.common.constant.CommonStatusConstants;
import com.assistant.cook.errorcode.DictErrorCode;
import com.assistant.cook.entity.DictTypeDO;
import com.assistant.cook.mapper.DictTypeMapper;
import com.assistant.cook.service.DictTypeService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;

/**
 * 字典类型服务实现。
 */
@Service
public class DictTypeServiceImpl extends BaseServiceImpl<DictTypeMapper, DictTypeDO> implements DictTypeService {

    @Override
    public DictTypeDO findEnabledByCode(String typeCode) {
        if (typeCode == null || typeCode.isBlank()) {
            return null;
        }
        DictTypeDO type = baseMapper.selectOne(new LambdaQueryWrapper<DictTypeDO>()
                .eq(DictTypeDO::getCode, typeCode));
        return type == null || type.getStatus() == null || type.getStatus() != CommonStatusConstants.ENABLED ? null : type;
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
