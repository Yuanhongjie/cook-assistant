package com.assistant.cook.service;

import com.assistant.cook.entity.UserIdentityDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 用户身份服务:user_identity 单表读写与身份-角色授予,收敛对相关 Mapper 的直接访问。
 */
public interface UserIdentityService {

    /**
     * @description 注册模板复制:创建默认身份(昵称取默认值,状态启用)并绑定默认角色(recipe:browse)
     * @param userId 身份归属用户
     * @return 已回填主键的身份
     */
    UserIdentityDO createDefaultIdentity(long userId);

    /**
     * @description 查用户全部启用身份,按创建先后升序(注册模板生成的默认身份在最前)
     * @return 启用中的身份列表;无身份时为空列表
     */
    List<UserIdentityDO> listEnabledByUserId(Long userId);

    /**
     * @description 批量取用户展示昵称:取每个用户最早的启用身份昵称
     * @return userId → 昵称;无启用身份的用户不在 Map 中
     */
    Map<Long, String> mapNicknameByUserIds(Collection<Long> userIds);

    /**
     * @description 取单个用户的展示昵称
     * @return 昵称;无启用身份时为 null
     */
    String nicknameOf(Long userId);
}
