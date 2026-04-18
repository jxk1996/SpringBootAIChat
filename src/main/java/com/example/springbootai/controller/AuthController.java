package com.example.springbootai.controller;

import com.example.springbootai.common.Result;
import com.example.springbootai.dto.LoginRequest;
import com.example.springbootai.dto.LoginResponse;
import com.example.springbootai.dto.RegisterRequest;
import com.example.springbootai.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<String> register(@RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }

    /**
     * 验证 Token
     */
    @GetMapping("/validate")
    public Result<Long> validateToken(@RequestHeader("Authorization") String authorization) {
        // 从 "Bearer xxx" 中提取 token
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return Result.error("无效的 Authorization 头");
        }
        String token = authorization.substring(7); // 去掉 "Bearer " 前缀
        return authService.validateToken(token);
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    public Result<String> logout(@RequestHeader("Authorization") String authorization) {
        // 从 "Bearer xxx" 中提取 token
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return Result.error("无效的 Authorization 头");
        }
        String token = authorization.substring(7); // 去掉 "Bearer " 前缀
        return authService.logout(token);
    }
}
