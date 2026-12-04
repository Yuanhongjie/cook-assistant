package com.assistant.cook.service;

import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.dto.user.info.UserInfoRespDTO;
import com.assistant.cook.entity.UserDO;

import java.util.Collection;
import java.util.List;

/**
 * 用户服务:user 单表基础读写,收敛对 UserMapper 的直接访问;
 * 用户信息聚合(身份 + 权限)亦由本域编排,跨域只注入对应领域 Service。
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

    /**
     * @description 聚合当前登录用户信息:激活身份(昵称、头像文件 id)、可切换身份列表、激活身份的权限点全量
     * @param userId 当前登录用户 id,来自 token 解析
     * @param activeIdentityId token 中的激活身份 id;须仍处于启用状态,失效视同登录态失效
     * @return 用户信息
     * @throws BusinessException 激活身份为 null、不存在或已被禁用(401),登录态失效,前端单飞重登后重签 token;
     * 用户无任何启用身份(10006),属数据异常,重登无法恢复
     */
    UserInfoRespDTO getUserInfo(long userId, Long activeIdentityId);
}
