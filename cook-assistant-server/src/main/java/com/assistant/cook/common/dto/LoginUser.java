package com.assistant.cook.common.dto;

/**
 * 当前登录用户(请求级上下文载体,由 LoginInterceptor 写入 UserContext)。
 *
 * @param userId           用户 id
 * @param activeIdentityId 当前激活身份 id,可为 null(未分配身份)
 */
public record LoginUser(long userId, Long activeIdentityId) {
}
