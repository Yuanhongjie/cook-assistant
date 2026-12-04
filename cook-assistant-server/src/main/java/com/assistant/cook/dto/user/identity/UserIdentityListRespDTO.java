package com.assistant.cook.dto.user.identity;

import java.util.List;

/**
 * 身份列表响应:切换身份前按需拉取(GET /user/identities,后端从 token 解析用户与激活身份)。
 *
 * <p>与 /user/info 的分工:用户信息接口只回当前身份与权限点,本接口专门服务"切换身份"场景;
 * 切换动作接口后续提供,切换成功 = 后端重签 token。</p>
 *
 * @param activeIdentityId token 中的当前激活身份 id(供切换页高亮/禁选当前身份)
 * @param identities       可切换身份列表(仅启用状态,按创建先后排序,首个即默认身份)
 */
public record UserIdentityListRespDTO(
        Long activeIdentityId,
        List<UserIdentityViewDTO> identities) {
}
