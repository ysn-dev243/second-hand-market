package com.campus.trade.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.campus.trade.common.BusinessException;
import com.campus.trade.dto.LoginDTO;
import com.campus.trade.dto.RegisterDTO;
import com.campus.trade.entity.User;
import com.campus.trade.mapper.UserMapper;
import com.campus.trade.security.TokenStore;
import com.campus.trade.security.UserContext;
import com.campus.trade.service.AuthService;
import com.campus.trade.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final TokenStore tokenStore;

    @Override
    public void register(RegisterDTO dto) {
        // BR-09：账号唯一性在 Service 层校验（课程约定不建数据库唯一索引）
        Long count = userMapper.selectCount(Wrappers.<User>lambdaQuery().eq(User::getUsername, dto.getUsername()));
        if (count != null && count > 0) {
            throw new BusinessException("该账号已被注册，请换一个");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(encode(dto.getPassword()));
        user.setNickname(dto.getNickname());
        user.setStudentNo(dto.getStudentNo());
        user.setPhone(dto.getPhone());
        user.setCollege(dto.getCollege());
        user.setRole("USER");
        user.setStatus(1);
        userMapper.insert(user);
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        User user = userMapper.selectOne(Wrappers.<User>lambdaQuery().eq(User::getUsername, dto.getUsername()));
        if (user == null || !encode(dto.getPassword()).equals(user.getPassword())) {
            throw new BusinessException("账号或密码不正确");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException("账号已被禁用，请联系管理员");
        }
        String token = tokenStore.create(user.getId());
        return new LoginVO(token, user);
    }

    @Override
    public void logout(String token) {
        tokenStore.remove(token);
    }

    @Override
    public User currentUser() {
        User user = userMapper.selectById(UserContext.require().getId());
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return user;
    }

    /** 密码 MD5 摘要（课程项目量级，生产环境应使用 BCrypt 加盐） */
    private String encode(String raw) {
        if (!StringUtils.hasText(raw)) {
            return "";
        }
        return DigestUtils.md5DigestAsHex(raw.getBytes(StandardCharsets.UTF_8));
    }
}
