package com.lab.controller.admin;

import com.lab.common.Result;
import com.lab.entity.Apply;
import com.lab.service.ApplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/admin/applies")
@PreAuthorize("hasAnyAuthority('ROLE_负责人', 'ROLE_管理员', 'ROLE_ADMIN', 'ROLE_MANAGER')")
public class AdminApplyController {

  @Autowired
  private ApplyService applyService;

  @GetMapping
  public Result<Page<Apply>> findAll(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(required = false) String status) {
    Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "applyId"));
    if (status != null && !status.isEmpty()) {
      return Result.success(applyService.findByStatus(status, pageable));
    }
    return Result.success(applyService.findAll(pageable));
  }

  @GetMapping("/{id}")
  public Result<Apply> findById(@PathVariable Long id) {
    return applyService.findById(id)
        .map(Result::success)
        .orElse(Result.error("申请不存在"));
  }

  @GetMapping("/status/{status}")
  public Result<List<Apply>> findByStatus(@PathVariable String status) {
    return Result.success(applyService.findByStatus(status));
  }

  @GetMapping("/pending")
  public Result<List<Apply>> findPending() {
    return Result.success(applyService.findByStatus("待审核"));
  }

  @PostMapping("/{id}/approve")
  public Result<Apply> approve(@PathVariable Long id, @RequestParam(required = false) String remark) {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    String username = auth.getName();

    Apply apply = applyService.findById(id)
        .orElseThrow(() -> new RuntimeException("申请不存在"));

    apply.setStatus("已通过");
    apply.setRemark(remark);
    apply.setApproveTime(LocalDateTime.now());

    return Result.success(applyService.save(apply));
  }

  @PostMapping("/{id}/reject")
  public Result<Apply> reject(@PathVariable Long id, @RequestParam String remark) {
    Apply apply = applyService.findById(id)
        .orElseThrow(() -> new RuntimeException("申请不存在"));

    apply.setStatus("已驳回");
    apply.setRemark(remark);
    apply.setApproveTime(LocalDateTime.now());

    return Result.success(applyService.save(apply));
  }

  @PostMapping("/{id}/pickup")
  public Result<Apply> pickup(@PathVariable Long id) {
    Apply apply = applyService.findById(id)
        .orElseThrow(() -> new RuntimeException("申请不存在"));

    apply.setStatus("已领用");
    return Result.success(applyService.save(apply));
  }

  @PostMapping("/{id}/return")
  public Result<Apply> returnDevice(@PathVariable Long id) {
    Apply apply = applyService.findById(id)
        .orElseThrow(() -> new RuntimeException("申请不存在"));

    apply.setStatus("已归还");
    return Result.success(applyService.save(apply));
  }

  @GetMapping("/statistics")
  public Result<java.util.Map<String, Object>> getStatistics() {
    return Result.success(applyService.getStatistics());
  }
}