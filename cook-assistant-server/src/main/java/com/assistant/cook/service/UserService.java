package com.assistant.cook.service;

import com.assistant.cook.entity.UserDO;

import java.util.Collection;
import java.util.List;

/**
 * 用户服务:user 单表的基础读写,收敛对 UserMapper 的直接访问。
 */
public interface UserService {

    /**
     * @description 按 id 查用户,不做兜底断言
     * @return 用户;不存在时为 null(user 表无逻辑删除)
     */
    UserDO findById(Long id);

    /**
     * @description 按 id 集合批量查用户
     * @return 命中的用户列表;入参为空时返回空列表
     */
    List<UserDO> findByIds(Collection<Long> ids);

    /**
     * @description 创建微信注册的默认用户:状态正常(展示昵称头像由注册模板生成的默认身份承载)
     * @return 已回填主键的用户
     */
    UserDO createWechatDefaultUser();

    /**
     * @description 更新最近登录时间为当前时间
     */
    void touchLastLoginTime(Long userId);
}
