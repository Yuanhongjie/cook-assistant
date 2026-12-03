package com.assistant.cook.dto.user.login;

import java.util.List;
import java.util.Set;

/**
 * 微信登录响应。
 *
 * @param token          签名后的 JWT
 * @param userId         用户 id
 * @param activeIdentity 当前激活身份(默认身份,列表首个)
 * @param identities     可切换身份列表(启用中,按创建先后);禁用身份不返回
 * @param permissions    激活身份的权限点 code 全量(页面级+按钮级)
 */
public record LoginRespDTO(String token, Long userId, IdentityView activeIdentity,
                           List<IdentityView> identities, Set<String> permissions) {

    /**
     * 身份视图:昵称为该身份对外展示昵称;头像只回传文件 id,前端图片组件按 id 走下载端点加载,无头像为 null
     */
    public record IdentityView(Long identityId, String nickname, Long avatarFileId) {
    }
}
