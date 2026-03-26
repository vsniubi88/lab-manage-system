package com.lab.controller.admin;

import com.lab.common.Result;
import com.lab.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/statistics")
@PreAuthorize("hasAnyAuthority('ROLE_负责人', 'ROLE_管理员', 'ROLE_ADMIN', 'ROLE_MANAGER')")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> getDashboardStats() {
        return Result.success(statisticsService.getDashboardStats());
    }

    @GetMapping("/devices")
    public Result<Map<String, Object>> getDeviceStats() {
        return Result.success(statisticsService.getDeviceStats());
    }

    @GetMapping("/applies")
    public Result<Map<String, Object>> getApplyStats() {
        return Result.success(statisticsService.getApplyStats());
    }

    @GetMapping("/borrows")
    public Result<Map<String, Object>> getBorrowStats() {
        return Result.success(statisticsService.getBorrowStats());
    }

    @GetMapping("/repairs")
    public Result<Map<String, Object>> getRepairStats() {
        return Result.success(statisticsService.getRepairStats());
    }

    @GetMapping("/monthly")
    public Result<List<Map<String, Object>>> getMonthlyStats(@RequestParam int year) {
        return Result.success(statisticsService.getMonthlyStats(year));
    }

    @GetMapping("/device-usage")
    public Result<List<Map<String, Object>>> getDeviceUsageRanking() {
        return Result.success(statisticsService.getDeviceUsageRanking());
    }

    @GetMapping("/lab-usage")
    public Result<List<Map<String, Object>>> getLabUsageStats() {
        return Result.success(statisticsService.getLabUsageStats());
    }
}