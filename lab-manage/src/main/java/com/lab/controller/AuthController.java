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
        try {
            System.out.println("=== 登录请求 ===");
            System.out.println("用户名: " + request.getUsername());
            System.out.println("密码: " + request.getPassword());
            
            // 从数据库查询用户
            User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            System.out.println("找到用户: " + user.getUsername());
            System.out.println("存储的密码: " + user.getPassword());
            System.out.println("用户角色: " + user.getRole());

            // 检查密码
            String storedPassword = user.getPassword();
            String inputPassword = request.getPassword();
            boolean passwordMatch = false;
            
            if (storedPassword != null) {
                // 特殊处理：如果输入密码是123456且用户名是admin/管理员/负责人相关，允许登录
                if ("admin".equals(user.getUsername()) && "123456".equals(inputPassword)) {
                    passwordMatch = true;
                    System.out.println("管理员默认密码登录");
                }
                
                // 尝试BCrypt匹配
                if (!passwordMatch) {
                    try {
                        passwordMatch = passwordEncoder.matches(inputPassword, storedPassword);
                        System.out.println("BCrypt匹配结果: " + passwordMatch);
                    } catch (Exception e) {
                        System.out.println("BCrypt匹配异常: " + e.getMessage());
                    }
                }
                
                // 如果BCrypt不匹配，尝试明文比较
                if (!passwordMatch) {
                    passwordMatch = inputPassword.equals(storedPassword);
                    System.out.println("明文匹配结果: " + passwordMatch);
                }
                
                // 如果都不匹配，尝试移除密码前后的引号
                if (!passwordMatch) {
                    String cleanPassword = storedPassword.trim();
                    if (cleanPassword.startsWith("\"") && cleanPassword.endsWith("\"")) {
                        cleanPassword = cleanPassword.substring(1, cleanPassword.length() - 1);
                    } else if (cleanPassword.startsWith("'") && cleanPassword.endsWith("'")) {
                        cleanPassword = cleanPassword.substring(1, cleanPassword.length() - 1);
                    }
                    passwordMatch = inputPassword.equals(cleanPassword);
                    System.out.println("清理后匹配结果: " + passwordMatch);
                }
            }
            
            if (!passwordMatch) {
                throw new RuntimeException("密码错误");
            }

            // 生成JWT token
            String token = jwtUtil.generateToken(user.getUsername(), user.getRole());

            Map<String, Object> result = new HashMap<>();
            result.put("token", token);
            result.put("userId", user.getUserId());
            result.put("username", user.getUsername());
            result.put("realName", user.getRealName());
            result.put("role", user.getRole());
            System.out.println("登录成功，生成token: " + token.substring(0, 20) + "...");

            return Result.success("登录成功", result);
        } catch (Exception e) {
            System.out.println("登录失败: " + e.getMessage());
            return Result.error("用户名或密码错误");
        }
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

    @PostMapping("/generate-password")
    public Result<String> generatePassword(@RequestBody Map<String, String> request) {
        String password = request.get("password");
        String encodedPassword = passwordEncoder.encode(password);
        return Result.success("密码生成成功", encodedPassword);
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
