package com.assistant.cook.dto.user.identity;

/**
 * 身份视图:身份列表接口中的身份条目。
 *
 * <p>头像沿用项目文件约定只回传文件 id,前端按 id 走下载端点加载,空则用默认头像。</p>
 *
 * @param identityId   身份 id
 * @param nickname     身份对外昵称
 * @param avatarFileId 身份头像文件 id(关联 file_meta.id,空则用默认头像)
 */
public record UserIdentityViewDTO(Long identityId, String nickname, Long avatarFileId) {
}
