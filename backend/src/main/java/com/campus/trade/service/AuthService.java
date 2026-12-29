package com.campus.trade.service;

import com.campus.trade.dto.LoginDTO;
import com.campus.trade.dto.RegisterDTO;
import com.campus.trade.entity.User;
import com.campus.trade.vo.LoginVO;

public interface AuthService {

    /** 注册普通用户 */
    void register(RegisterDTO dto);

    /** 登录，返回 token 与用户信息 */
    LoginVO login(LoginDTO dto);

    /** 退出登录，销毁 token */
    void logout(String token);

    /** 查询当前登录人信息 */
    User currentUser();
}
