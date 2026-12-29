package com.campus.trade.dto;

import lombok.Data;

/**
 * 管理端用户查询条件
 */
@Data
public class UserQueryDTO {

    private Integer pageNum = 1;

    private Integer pageSize = 10;

    /** 账号或昵称 */
    private String keyword;

    /** USER / ADMIN */
    private String role;

    /** 1 正常 / 0 禁用 */
    private Integer status;
}
