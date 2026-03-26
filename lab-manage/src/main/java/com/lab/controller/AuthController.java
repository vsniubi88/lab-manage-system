package com.lab.controller;

import com.lab.common.Result;
import com.lab.entity.User;
import com.lab.repository.UserRepository;
import com.lab.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        User user = userRepository.findByUsername(request.getUsername())
            .orElseThrow(() -> new RuntimeException("用户不存在"));

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getUserId());
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());
        result.put("role", user.getRole());

        return Result.success("登录成功", result);
    }

    @PostMapping("/register")
    public Result<User> register(@RequestBody User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            return Result.error("用户名已存在");
        }
        
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setStatus(1);
        User savedUser = userRepository.save(user);
        savedUser.setPassword(null);
        return Result.success("注册成功", savedUser);
    }

    @PostMapping("/logout")
    public Result<String> logout() {
        return Result.success("退出成功", null);
    }

    @PostMapping("/wx-login")
    public Result<Map<String, Object>> wxLogin(@RequestBody Map<String, Object> request) {
        String code = (String) request.get("code");
        // 在实际生产环境中，这里应该调用微信 API 换取 openid
        // 为了演示和毕设顺利运行，我们这里模拟一个成功的登录
        // 默认登录为示例学生账号
        User user = userRepository.findByUsername("user")
            .orElseGet(() -> {
                User newUser = new User();
                newUser.setUsername("user");
                newUser.setPassword(passwordEncoder.encode("user123"));
                newUser.setRealName("微信用户");
                newUser.setRole("用户");
                newUser.setStatus(1);
                return userRepository.save(newUser);
            });

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", user);
        user.setPassword(null); // 隐藏密码

        return Result.success("登录成功", result);
    }

    public static class LoginRequest {
        private String username;
        private String password;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}