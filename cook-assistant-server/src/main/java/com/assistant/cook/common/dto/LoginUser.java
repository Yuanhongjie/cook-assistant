package com.assistant.cook.common.dto;

/**
 * 当前登录用户(请求级上下文载体,由 LoginInterceptor 写入 UserContext)。
 *
 * @param userId       用户 id
 * @param activeRoleId 当前激活角色 id,可为 null(未分配角色)
 */
public record LoginUser(long userId, Long activeRoleId) {
}
