package com.assistant.cook.common.auth;

import com.assistant.cook.common.dto.LoginUser;

/**
 * 登录用户上下文:由 {@link LoginInterceptor} 在请求开始时写入,
 * afterCompletion 中清理,防止 Tomcat 线程复用导致串号。
 */
public final class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    /**
     * @description 取当前登录用户 id;无上下文抛异常,视作编程错误而非业务错误
     * @return 当前登录用户 id
     * @throws IllegalStateException 当前线程无登录上下文
     */
    public static long requireUserId() {
        LoginUser user = HOLDER.get();
        if (user == null) {
            throw new IllegalStateException("当前线程无登录用户上下文");
        }
        return user.userId();
    }

    /**
     * @description 取当前激活身份 id
     * @return 激活身份 id;未分配身份或无上下文时为 null
     */
    public static Long currentActiveIdentityId() {
        LoginUser user = HOLDER.get();
        return user == null ? null : user.activeIdentityId();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
