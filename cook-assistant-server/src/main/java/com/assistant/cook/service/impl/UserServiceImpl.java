package com.assistant.cook.service.impl;

import com.assistant.cook.common.constant.CommonStatusConstants;
import com.assistant.cook.common.service.BaseService;
import com.assistant.cook.entity.UserDO;
import com.assistant.cook.mapper.UserMapper;
import com.assistant.cook.service.UserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * 用户服务实现。
 */
@Service
public class UserServiceImpl extends BaseService<UserMapper, UserDO> implements UserService {

    /** 微信注册用户的默认昵称,后续用户可在"我的"页自行修改 */
    private static final String DEFAULT_WECHAT_NICKNAME = "微信用户";

    @Override
    public UserDO findById(Long id) {
        return mapper.selectById(id);
    }

    @Override
    public List<UserDO> findByIds(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return mapper.selectList(new LambdaQueryWrapper<UserDO>().in(UserDO::getId, ids));
    }

    @Override
    public UserDO createWechatDefaultUser() {
        UserDO user = new UserDO();
        user.setNickname(DEFAULT_WECHAT_NICKNAME);
        user.setStatus(CommonStatusConstants.ENABLED);
        mapper.insert(user);
        return user;
    }

    @Override
    public void touchLastLoginTime(Long userId) {
        UserDO update = new UserDO();
        update.setId(userId);
        update.setLastLoginTime(LocalDateTime.now());
        mapper.updateById(update);
    }
}
