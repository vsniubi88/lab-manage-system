package com.lab.controller.mini;

import com.lab.common.Result;
import com.lab.entity.Apply;
import com.lab.entity.User;
import com.lab.service.ApplyService;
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
@RequestMapping("/api/mini/applies")
@PreAuthorize("hasAnyAuthority('ROLE_用户', 'ROLE_USER')")
public class MiniApplyController {

  @Autowired
  private ApplyService applyService;

  @Autowired
  private UserService userService;

  @GetMapping("/my")
  public Result<List<Apply>> findMyApplies() {
    Long userId = getCurrentUserId();
    return Result.success(applyService.findByUserId(userId));
  }

  @GetMapping("/my/paged")
  public Result<Page<Apply>> findMyAppliesPaged(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(required = false) String status) {
    Long userId = getCurrentUserId();
    Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "applyId"));
    
    // 映射小程序端的状态到数据库状态
    String dbStatus = status;
    if ("PENDING".equals(status)) dbStatus = "待审核";
    else if ("APPROVED".equals(status)) dbStatus = "已通过";
    else if ("REJECTED".equals(status)) dbStatus = "已驳回";
    else if ("PICKED_UP".equals(status)) dbStatus = "已领用";
    else if ("RETURNED".equals(status)) dbStatus = "已归还";

    if (dbStatus != null && !dbStatus.isEmpty()) {
      return Result.success(applyService.findByUserIdAndStatus(userId, dbStatus, pageable));
    }
    return Result.success(applyService.findByUserId(userId, pageable));
  }

  @GetMapping("/my/status/{status}")
  public Result<List<Apply>> findMyAppliesByStatus(@PathVariable String status) {
    Long userId = getCurrentUserId();
    return Result.success(applyService.findByUserIdAndStatus(userId, status));
  }

  @PostMapping
  public Result<Apply> submitApply(@RequestBody Apply apply) {
    Long userId = getCurrentUserId();
    User user = userService.findById(userId)
        .orElseThrow(() -> new RuntimeException("用户不存在"));

    // 检查是否存在重复的待审核申请
    if (apply.getDevice() != null && apply.getDevice().getDeviceId() != null && 
        apply.getStartTime() != null && apply.getEndTime() != null) {
      boolean exists = applyService.existsPendingApply(
          userId, 
          apply.getDevice().getDeviceId(), 
          apply.getStartTime(), 
          apply.getEndTime()
      );
      if (exists) {
        return Result.error("已存在相同的待审核申请，请勿重复提交");
      }
    }

    apply.setUser(user);
    apply.setStatus("待审核");

    return Result.success(applyService.save(apply));
  }

  @GetMapping("/{id}")
  public Result<Apply> findById(@PathVariable Long id) {
    Long userId = getCurrentUserId();
    Apply apply = applyService.findById(id)
        .orElseThrow(() -> new RuntimeException("申请不存在"));

    if (!apply.getUser().getUserId().equals(userId)) {
      return Result.error("无权查看此申请");
    }

    return Result.success(apply);
  }

  @DeleteMapping("/{id}")
  public Result<Void> cancelApply(@PathVariable Long id) {
    Long userId = getCurrentUserId();
    Apply apply = applyService.findById(id)
        .orElseThrow(() -> new RuntimeException("申请不存在"));

    if (!apply.getUser().getUserId().equals(userId)) {
      return Result.error("无权取消此申请");
    }

    if (!"待审核".equals(apply.getStatus())) {
      return Result.error("只能取消待审核的申请");
    }

    applyService.deleteById(id);
    return Result.success();
  }

  private Long getCurrentUserId() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    String username = auth.getName();
    return userService.findByUsername(username)
        .map(User::getUserId)
        .orElseThrow(() -> new RuntimeException("用户不存在"));
  }
}