package com.lab.controller.admin;

import com.lab.common.Result;
import com.lab.entity.Repair;
import com.lab.service.RepairService;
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
@RequestMapping("/api/admin/repairs")
@PreAuthorize("hasAnyAuthority('ROLE_负责人', 'ROLE_管理员', 'ROLE_ADMIN', 'ROLE_MANAGER')")
public class AdminRepairController {

    @Autowired
    private RepairService repairService;

    @GetMapping
    public Result<Page<Repair>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "repairId"));
        return Result.success(repairService.findAll(pageable));
    }

    @GetMapping("/{id}")
    public Result<Repair> findById(@PathVariable Long id) {
        return repairService.findById(id)
                .map(Result::success)
                .orElse(Result.error("报修记录不存在"));
    }

    @GetMapping("/status/{status}")
    public Result<List<Repair>> findByStatus(@PathVariable String status) {
        return Result.success(repairService.findByStatus(status));
    }

    @GetMapping("/pending")
    public Result<List<Repair>> findPending() {
        return Result.success(repairService.findByStatus("待处理"));
    }

    @PostMapping("/{id}/handle")
    public Result<Repair> handleRepair(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        
        Repair repair = repairService.findById(id)
                .orElseThrow(() -> new RuntimeException("报修记录不存在"));
        
        repair.setStatus("维修中");
        
        return Result.success(repairService.save(repair));
    }

    @PostMapping("/{id}/complete")
    public Result<Repair> completeRepair(@PathVariable Long id) {
        Repair repair = repairService.findById(id)
                .orElseThrow(() -> new RuntimeException("报修记录不存在"));
        
        repair.setStatus("已修复");
        repair.setFinishTime(LocalDateTime.now());
        
        if (repair.getDevice() != null) {
            repair.getDevice().setStatus("正常");
        }
        
        return Result.success(repairService.save(repair));
    }

    @PostMapping("/{id}/cannot-fix")
    public Result<Repair> cannotFix(@PathVariable Long id) {
        Repair repair = repairService.findById(id)
                .orElseThrow(() -> new RuntimeException("报修记录不存在"));
        
        repair.setStatus("无法修复");
        repair.setFinishTime(LocalDateTime.now());
        
        if (repair.getDevice() != null) {
            repair.getDevice().setStatus("报废");
        }
        
        return Result.success(repairService.save(repair));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteById(@PathVariable Long id) {
        repairService.deleteById(id);
        return Result.success();
    }

    @GetMapping("/statistics")
    public Result<java.util.Map<String, Object>> getStatistics() {
        return Result.success(repairService.getStatistics());
    }
}