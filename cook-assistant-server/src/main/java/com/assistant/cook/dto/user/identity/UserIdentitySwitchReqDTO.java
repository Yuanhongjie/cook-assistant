package com.assistant.cook.dto.user.identity;

import jakarta.validation.constraints.NotNull;

/**
 * 切换身份请求:目标身份 id。
 *
 * <p>归属与启用校验在后端(校验 user_identity.user_id + status),防越权不能依赖前端。</p>
 *
 * @param targetIdentityId 目标身份 id
 */
public record UserIdentitySwitchReqDTO(@NotNull Long targetIdentityId) {
}
