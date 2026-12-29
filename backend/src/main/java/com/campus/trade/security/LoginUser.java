package com.campus.trade.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 当前登录人信息（放在 ThreadLocal 中，一次请求内随处可取）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginUser {

    private Long id;

    private String username;

    private String nickname;

    private String role;

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }
}
