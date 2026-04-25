package com.juchuanghui.controller;

import com.juchuanghui.common.Result;
import com.juchuanghui.entity.UserEntity;
import com.juchuanghui.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户端Controller
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 发送验证码
     */
    @PostMapping("/sendCode")
    public Result<Void> sendCode(@RequestParam String phone) {
        userService.sendCode(phone);
        return Result.success();
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestParam String phone, @RequestParam String code) {
        String token = userService.login(phone, code);
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        return Result.success(result);
    }

    /**
     * 获取用户信息
     */
    @GetMapping("/info")
    public Result<UserEntity> getUserInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        UserEntity user = userService.getUserInfo(userId);
        return Result.success(user);
    }
}
