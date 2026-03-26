package com.lab.controller.mini;

import com.lab.common.Result;
import com.lab.entity.Repair;
import com.lab.entity.User;
import com.lab.service.RepairService;
import com.lab.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mini/repairs")
@PreAuthorize("hasAnyAuthority('ROLE_用户', 'ROLE_USER')")
public class MiniRepairController {

    @Autowired
    private RepairService repairService;

    @Autowired
    private UserService userService;

    @GetMapping("/my")
    public Result<List<Repair>> findMyRepairs() {
        Long userId = getCurrentUserId();
        return Result.success(repairService.findByUserId(userId));
    }

    @GetMapping("/my/paged")
    public Result<Page<Repair>> findMyRepairsPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = getCurrentUserId();
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "repairId"));
        return Result.success(repairService.findByUserId(userId, pageable));
    }

    @PostMapping
    public Result<Repair> submitRepair(@RequestBody Repair repair) {
        Long userId = getCurrentUserId();
        User user = userService.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        repair.setUser(user);
        repair.setStatus("待处理");

        return Result.success(repairService.save(repair));
    }

    @GetMapping("/{id}")
    public Result<Repair> findById(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        Repair repair = repairService.findById(id)
                .orElseThrow(() -> new RuntimeException("报修记录不存在"));

        if (!repair.getUser().getUserId().equals(userId)) {
            return Result.error("无权查看此报修记录");
        }

        return Result.success(repair);
    }

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        return userService.findByUsername(username)
                .map(User::getUserId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
    }
}