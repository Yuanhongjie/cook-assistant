package com.assistant.cook.service;

import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.dto.user.identity.UserIdentityInfoRespDTO;
import com.assistant.cook.dto.user.identity.UserIdentityListRespDTO;
import com.assistant.cook.entity.UserIdentityDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 用户身份服务:user_identity 单表读写与身份-角色授予,收敛对相关 Mapper 的直接访问;
 * 当前身份信息聚合(身份 + 权限)亦由本域编排,跨域只注入对应领域 Service。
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

    /**
     * @description 聚合当前激活身份的信息(昵称、头像文件 id)、权限点全量、userId 与多身份标志,供 GET /user/info;
     * 身份列表不在本方法返回,切换身份时另行提供
     * @param userId 当前登录用户 id,来自 token 解析
     * @param activeIdentityId token 中的激活身份 id;须仍处于启用状态,失效视同登录态失效
     * @return 当前身份信息与权限点
     * @throws BusinessException 激活身份为 null、不存在或已被禁用(401),登录态失效,前端单飞重登后重签 token;
     * 用户无任何启用身份(10006),属数据异常,重登无法恢复
     */
    UserIdentityInfoRespDTO getActiveIdentityInfo(long userId, Long activeIdentityId);

    /**
     * @description 聚合可切换身份列表与 token 中的当前激活身份 id,供切换身份页按需拉取(GET /user/identities);
     * 切换动作接口后续提供,切换成功 = 后端重签 token
     * @param userId 当前登录用户 id,来自 token 解析
     * @param activeIdentityId token 中的激活身份 id;须仍处于启用状态,失效视同登录态失效
     * @return 当前激活身份 id + 启用身份列表
     * @throws BusinessException 激活身份为 null、不存在或已被禁用(401),登录态失效,前端单飞重登后重签 token;
     * 用户无任何启用身份(10006),属数据异常,重登无法恢复
     */
    UserIdentityListRespDTO listUserIdentities(long userId, Long activeIdentityId);
}
