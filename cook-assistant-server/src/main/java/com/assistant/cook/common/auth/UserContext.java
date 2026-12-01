package com.assistant.cook.common.auth;

/**
 * 登录用户上下文:由 {@link LoginInterceptor} 在请求开始时写入,
 * afterCompletion 中清理,防止 Tomcat 线程复用导致串号。
 */
public final class UserContext {

    /**
     * 当前登录用户。
     *
     * @param userId       用户 id
     * @param activeRoleId 当前激活角色 id,可为 null(未分配角色)
     */
    public record LoginUser(long userId, Long activeRoleId) {
    }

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
     * 取当前登录用户 id;无上下文时抛异常,视作编程错误而非业务错误。
     */
    public static long requireUserId() {
        LoginUser user = HOLDER.get();
        if (user == null) {
            throw new IllegalStateException("当前线程无登录用户上下文");
        }
        return user.userId();
    }

    /** 取当前激活角色 id,可能为 null */
    public static Long currentActiveRoleId() {
        LoginUser user = HOLDER.get();
        return user == null ? null : user.activeRoleId();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
