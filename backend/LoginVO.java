package com.campus.trade.vo;

import com.campus.trade.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 登录返回：token 用于后续请求头 Authorization
 */
@Data
@AllArgsConstructor
public class LoginVO {

    private String token;

    private User user;
}
