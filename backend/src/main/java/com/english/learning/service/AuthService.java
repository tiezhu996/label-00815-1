package com.english.learning.service;

import com.english.learning.common.BusinessException;
import com.english.learning.common.JwtTokenUtil;
import com.english.learning.dto.LoginRequest;
import com.english.learning.dto.LoginResponse;
import com.english.learning.dto.RegisterRequest;
import com.english.learning.entity.User;
import com.english.learning.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenUtil jwtTokenUtil;

    public AuthService(UserMapper userMapper, PasswordEncoder passwordEncoder, JwtTokenUtil jwtTokenUtil) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenUtil = jwtTokenUtil;
    }

    public LoginResponse login(LoginRequest request) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()));

        if (user == null) {
            log.warn("登录失败: 用户 {} 不存在", request.getUsername());
            throw new BusinessException("用户名或密码错误");
        }

        if (user.getStatus() != 1) {
            throw new BusinessException("账号已被禁用，请联系管理员");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            log.warn("登录失败: 用户 {} 密码错误", request.getUsername());
            throw new BusinessException("用户名或密码错误");
        }

        String token = jwtTokenUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        log.info("用户 {} 登录成功, 角色: {}", user.getUsername(), user.getRole());

        return new LoginResponse(token, user.getId(), user.getUsername(),
                user.getNickname(), user.getRole(), user.getAvatar());
    }

    public void register(RegisterRequest request) {
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setRole("STUDENT");
        user.setVocabularyLevel(request.getVocabularyLevel() != null ? request.getVocabularyLevel() : "MIDDLE_SCHOOL");
        user.setStatus(1);

        userMapper.insert(user);
        log.info("新用户注册成功: {}", request.getUsername());
    }
}
