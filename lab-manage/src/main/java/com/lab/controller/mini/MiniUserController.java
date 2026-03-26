package com.lab.controller.mini;

import com.lab.common.Result;
import com.lab.entity.User;
import com.lab.repository.ApplyRepository;
import com.lab.repository.RepairRepository;
import com.lab.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/mini/user")
@PreAuthorize("hasAnyAuthority('ROLE_用户', 'ROLE_USER')")
public class MiniUserController {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ApplyRepository applyRepository;

    @Autowired
    private RepairRepository repairRepository;

    @GetMapping("/profile")
    public Result<User> getProfile() {
        Long userId = getCurrentUserId();
        return userService.findById(userId)
                .map(Result::success)
                .orElse(Result.error("用户不存在"));
    }

    @GetMapping("/stats")
    public Result<Map<String, Long>> getStats() {
        Long userId = getCurrentUserId();
        long borrowCount = applyRepository.countByUserUserId(userId);
        long repairCount = repairRepository.countByUserUserId(userId);

        Map<String, Long> stats = new HashMap<>();
        stats.put("borrowCount", borrowCount);
        stats.put("repairCount", repairCount);

        return Result.success(stats);
    }

    @PutMapping("/profile")
    public Result<User> updateProfile(@RequestBody User user) {
        Long userId = getCurrentUserId();
        User existingUser = userService.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        existingUser.setRealName(user.getRealName());
        existingUser.setPhone(user.getPhone());
        existingUser.setEmail(user.getEmail());

        return Result.success(userService.save(existingUser));
    }

    @PutMapping("/password")
    public Result<String> changePassword(@RequestParam String oldPassword, @RequestParam String newPassword) {
        Long userId = getCurrentUserId();
        User user = userService.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return Result.error("原密码错误");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userService.save(user);
        return Result.success("密码修改成功", null);
    }

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        return userService.findByUsername(username)
                .map(User::getUserId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
    }
}