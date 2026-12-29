package com.campus.trade.security;

import com.campus.trade.common.BusinessException;
import com.campus.trade.common.Result;

/**
 * 用 ThreadLocal 保存本次请求的登录人，避免每个方法都传 userId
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

    /** 取当前登录人，未登录直接抛 401 */
    public static LoginUser require() {
        LoginUser user = HOLDER.get();
        if (user == null) {
            throw new BusinessException(Result.UNAUTHORIZED, "请先登录");
        }
        return user;
    }

    public static Long userId() {
        return require().getId();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
