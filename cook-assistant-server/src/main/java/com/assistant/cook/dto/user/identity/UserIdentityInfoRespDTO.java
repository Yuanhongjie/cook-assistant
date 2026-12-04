package com.assistant.cook.dto.user.identity;

import java.util.Set;

/**
 * 用户身份信息响应:当前激活身份的基本信息与权限点(GET /user/info,后端从 token 解析用户与激活身份)。
 *
 * <p>登录接口只签发 token,昵称头像与权限点由本接口按需提供;
 * 身份列表不在本接口返回,切换身份时另行获取(isMultiIdentity 供前端决定是否展示切换入口)。</p>
 *
 * @param userId          当前登录用户 id
 * @param identityId      当前激活身份 id
 * @param nickname        身份对外昵称
 * @param avatarFileId    身份头像文件 id(关联 file_meta.id,空则用默认头像;按文件约定只回传文件 id,前端走下载端点加载)
 * @param isMultiIdentity 是否拥有多个启用身份(单个身份时前端无需展示切换入口)
 * @param permissions     激活身份的权限点 code 全量(前端显隐依据,如 button:recipe:publish)
 */
public record UserIdentityInfoRespDTO(
        long userId,
        Long identityId,
        String nickname,
        Long avatarFileId,
        boolean isMultiIdentity,
        Set<String> permissions) {
}
