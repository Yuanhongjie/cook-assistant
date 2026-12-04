package com.assistant.cook.service.impl;

import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.common.service.BaseServiceImpl;
import com.assistant.cook.entity.UserWechatDO;
import com.assistant.cook.errorcode.UserErrorCode;
import com.assistant.cook.mapper.UserWechatMapper;
import com.assistant.cook.service.UserWechatService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

/**
 * 微信绑定服务实现。
 */
@Slf4j
@Service
public class UserWechatServiceImpl extends BaseServiceImpl<UserWechatMapper, UserWechatDO> implements UserWechatService {

    @Override
    public UserWechatDO findBinding(String appid, String openid) {
        return baseMapper.selectOne(Wrappers.<UserWechatDO>lambdaQuery()
                .eq(UserWechatDO::getAppid, appid)
                .eq(UserWechatDO::getOpenid, openid));
    }

    @Override
    public UserWechatDO createBinding(Long userId, String appid, String openid, String unionid) {
        UserWechatDO binding = new UserWechatDO();
        binding.setUserId(userId);
        binding.setAppid(appid);
        binding.setOpenid(openid);
        binding.setUnionid(unionid);
        try {
            baseMapper.insert(binding);
            return binding;
        } catch (DuplicateKeyException e) {
            // 并发首登同一 openid 撞 (appid, openid) 唯一键:放弃本次插入,改用并发方创建的绑定
            log.warn("微信绑定并发注册冲突,回查已有绑定: openid={}", openid);
            UserWechatDO exist = findBinding(appid, openid);
            if (exist == null) {
                throw new BusinessException(UserErrorCode.WECHAT_API_ERROR);
            }
            return exist;
        }
    }
}
