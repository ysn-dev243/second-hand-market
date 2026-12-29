package com.campus.trade.service;

import com.campus.trade.common.PageResult;
import com.campus.trade.dto.UserQueryDTO;
import com.campus.trade.entity.User;

public interface AdminService {

    /** 用户分页查询 */
    PageResult<User> userPage(UserQueryDTO query);

    /** 启用 / 禁用用户 */
    void updateUserStatus(Long userId, Integer status);
}
