package com.assistant.cook.service.impl;

import com.assistant.cook.common.constant.CommonStatusConstants;
import com.assistant.cook.common.service.BaseServiceImpl;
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
 *
 * <p>UserDO 经 CreateBaseDO 继承 BaseDO,走 BaseServiceImpl 获得 Mapper 注入。</p>
 */
@Service
public class UserServiceImpl extends BaseServiceImpl<UserMapper, UserDO> implements UserService {

    @Override
    public UserDO findById(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public List<UserDO> findByIds(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return baseMapper.selectList(new LambdaQueryWrapper<UserDO>().in(UserDO::getId, ids));
    }

    @Override
    public UserDO createWechatDefaultUser() {
        UserDO user = new UserDO();
        user.setStatus(CommonStatusConstants.ENABLED);
        baseMapper.insert(user);
        return user;
    }

    @Override
    public void touchLastLoginTime(Long userId) {
        UserDO update = new UserDO();
        update.setId(userId);
        update.setLastLoginTime(LocalDateTime.now());
        baseMapper.updateById(update);
    }
}
