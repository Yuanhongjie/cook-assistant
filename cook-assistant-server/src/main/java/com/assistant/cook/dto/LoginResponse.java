package com.assistant.cook.dto;

import java.util.List;

/**
 * 微信登录响应体。
 *
 * @param token        JWT,后续请求放 Authorization: Bearer &lt;token&gt;
 * @param userId       用户 id
 * @param nickname     昵称
 * @param avatarUrl    头像 URL,可为 null
 * @param activeRoleId 当前激活角色 id,可为 null(无角色)
 * @param roles        拥有的全部角色,供前端做身份切换
 */
public record LoginResponse(String token, Long userId, String nickname, String avatarUrl,
                            Long activeRoleId, List<RoleView> roles) {

    /**
     * 角色简要视图。
     *
     * @param id   角色 id
     * @param code 角色编码,如 user、admin
     * @param name 角色名
     */
    public record RoleView(Long id, String code, String name) {
    }
}
