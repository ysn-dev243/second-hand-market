package com.campus.trade.security;

import com.campus.trade.common.Result;
import com.campus.trade.entity.User;
import com.campus.trade.mapper.UserMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 登录与权限拦截器：
 * 1. 白名单接口（登录、注册、分类、商品浏览、平台概览）匿名可访问；
 * 2. 其余接口必须携带 Authorization: <token>；
 * 3. /api/admin/** 只允许 ADMIN 角色访问。
 */
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private static final Set<String> PUBLIC_PATHS = Set.of(
            "/api/auth/login",
            "/api/auth/register",
            "/api/category/list",
            "/api/item/page",
            "/api/stats/overview"
    );

    /** 商品详情 /api/item/123 允许匿名查看 */
    private static final Pattern ITEM_DETAIL = Pattern.compile("^/api/item/\\d+$");

    private final TokenStore tokenStore;
    private final UserMapper userMapper;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();

        if ("OPTIONS".equalsIgnoreCase(request.getMethod()) || isPublic(request.getMethod(), uri)) {
            return true;
        }

        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        Long userId = tokenStore.getUserId(token);
        if (userId == null) {
            writeJson(response, Result.UNAUTHORIZED, "登录已失效，请重新登录");
            return false;
        }

        User user = userMapper.selectById(userId);
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            writeJson(response, Result.UNAUTHORIZED, "账号不可用，请联系管理员");
            return false;
        }

        LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(), user.getNickname(), user.getRole());
        UserContext.set(loginUser);

        if (uri.startsWith("/api/admin") && !loginUser.isAdmin()) {
            writeJson(response, Result.FORBIDDEN, "没有管理员权限");
            return false;
        }
        return true;
    }

    private boolean isPublic(String method, String uri) {
        if (PUBLIC_PATHS.contains(uri)) {
            return true;
        }
        return "GET".equalsIgnoreCase(method) && ITEM_DETAIL.matcher(uri).matches();
    }

    private void writeJson(HttpServletResponse response, int code, String msg) throws Exception {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(Result.fail(code, msg)));
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 线程复用，必须清理，否则会串号
        UserContext.clear();
    }
}
