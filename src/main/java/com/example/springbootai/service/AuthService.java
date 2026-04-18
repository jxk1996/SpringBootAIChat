package com.example.springbootai.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.springbootai.common.Result;
import com.example.springbootai.dto.LoginRequest;
import com.example.springbootai.dto.LoginResponse;
import com.example.springbootai.dto.RegisterRequest;
import com.example.springbootai.entity.User;
import com.example.springbootai.entity.UserToken;
import com.example.springbootai.mapper.UserMapper;
import com.example.springbootai.mapper.UserTokenMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserTokenMapper userTokenMapper;

    /**
     * 用户注册
     */
    public Result<String> register(RegisterRequest request) {
        // 检查用户名是否已存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, request.getUsername());
        if (userMapper.selectCount(wrapper) > 0) {
            return Result.error("用户名已存在");
        }

        // 检查邮箱是否已存在
        if (request.getEmail() != null && !request.getEmail().isEmpty()) {
            wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(User::getEmail, request.getEmail());
            if (userMapper.selectCount(wrapper) > 0) {
                return Result.error("邮箱已被注册");
            }
        }

        // 创建用户
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(encryptPassword(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setNickname(request.getNickname() != null ? request.getNickname() : request.getUsername());
        user.setStatus(1);
        user.setGender(0);

        userMapper.insert(user);

        return Result.success("注册成功");
    }

    /**
     * 用户登录
     */
    public Result<LoginResponse> login(LoginRequest request) {
        // 查询用户
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, request.getUsername());
        User user = userMapper.selectOne(wrapper);

        if (user == null) {
            return Result.error("用户名或密码错误");
        }

        // 验证密码
        if (!user.getPassword().equals(encryptPassword(request.getPassword()))) {
            return Result.error("用户名或密码错误");
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            return Result.error("账号已被禁用");
        }

        // 生成 Token
        String token = UUID.randomUUID().toString().replace("-", "");
        LocalDateTime expireTime = LocalDateTime.now().plusDays(7); // 7天过期

        // 删除旧的 Token
        LambdaQueryWrapper<UserToken> tokenWrapper = new LambdaQueryWrapper<>();
        tokenWrapper.eq(UserToken::getUserId, user.getId());
        userTokenMapper.delete(tokenWrapper);

        // 保存新 Token
        UserToken userToken = new UserToken();
        userToken.setUserId(user.getId());
        userToken.setToken(token);
        userToken.setExpireTime(expireTime);
        userTokenMapper.insert(userToken);

        // 更新最后登录时间
        user.setLastLoginTime(LocalDateTime.now());
        userMapper.updateById(user);

        // 构建响应
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());

        return Result.success(response);
    }

    /**
     * 验证 Token
     */
    public Result<Long> validateToken(String token) {
        LambdaQueryWrapper<UserToken> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserToken::getToken, token);
        wrapper.gt(UserToken::getExpireTime, LocalDateTime.now());
        UserToken userToken = userTokenMapper.selectOne(wrapper);

        if (userToken == null) {
            return Result.error("Token 无效或已过期");
        }

        return Result.success(userToken.getUserId());
    }

    /**
     * 退出登录
     */
    public Result<String> logout(String token) {
        LambdaQueryWrapper<UserToken> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserToken::getToken, token);
        userTokenMapper.delete(wrapper);
        return Result.success("退出成功");
    }

    /**
     * 密码加密
     */
    private String encryptPassword(String password) {
        return DigestUtils.md5DigestAsHex(password.getBytes(StandardCharsets.UTF_8));
    }
}
