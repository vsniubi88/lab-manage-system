package com.lab.controller.admin;

import com.lab.common.Result;
import com.lab.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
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

    @Autowired
    private CacheManager cacheManager;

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
    
    @GetMapping("/borrows/by-date-range")
    public Result<Map<String, Object>> getBorrowStatsByDateRange(@RequestParam String startDate, @RequestParam String endDate) {
        return Result.success(statisticsService.getBorrowStatsByDateRange(startDate, endDate));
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
    public Result<Map<String, Object>> getLabUsageStats() {
        return Result.success(statisticsService.getLabUsageStats());
    }

    @PostMapping("/clear-cache")
    public Result<String> clearCache() {
        cacheManager.getCacheNames().forEach(cacheName -> {
            cacheManager.getCache(cacheName).clear();
        });
        return Result.success("缓存已清空");
    }
}