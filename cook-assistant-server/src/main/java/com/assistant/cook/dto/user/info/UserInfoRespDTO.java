package com.assistant.cook.dto.user.info;

import java.util.List;
import java.util.Set;

/**
 * 用户信息响应:登录后前端按需拉取(GET /user/info,后端从 token 解析用户与激活身份)。
 *
 * <p>登录接口只签发 token,昵称头像、身份列表、权限点统一由本接口按需提供。</p>
 *
 * @param userId         当前登录用户 id
 * @param activeIdentity 当前激活身份(token 中 activeIdentityId 对应的身份;已失效时回退默认身份)
 * @param identities     可切换身份列表(仅启用状态,按创建先后排序,首个即默认身份)
 * @param permissions    激活身份的权限点 code 全量(前端显隐依据,如 button:recipe:publish)
 */
public record UserInfoRespDTO(
        long userId,
        IdentityView activeIdentity,
        List<IdentityView> identities,
        Set<String> permissions) {

    /**
     * 身份视图:头像沿用项目文件约定只回传文件 id,前端按 id 走下载端点加载,空则用默认头像
     */
    public record IdentityView(Long identityId, String nickname, Long avatarFileId) {
    }
}
