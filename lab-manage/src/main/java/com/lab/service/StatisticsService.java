package com.lab.service;

import com.lab.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class StatisticsService {

    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    private ApplyRepository applyRepository;

    @Autowired
    private BorrowRecordRepository borrowRecordRepository;

    @Autowired
    private RepairRepository repairRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LabRepository labRepository;

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalDevices", deviceRepository.count());
        stats.put("totalUsers", userRepository.count());
        stats.put("totalLabs", labRepository.count());
        stats.put("pendingApplies", applyRepository.countByStatus("待审核"));
        stats.put("borrowingCount", borrowRecordRepository.countByStatus("领用中"));
        stats.put("pendingRepairs", repairRepository.countByStatus("待处理"));
        return stats;
    }

    public Map<String, Object> getDeviceStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", deviceRepository.count());
        stats.put("available", deviceRepository.countByStatus("正常"));
        stats.put("inUse", deviceRepository.countByStatus("领用中"));
        stats.put("repairing", deviceRepository.countByStatus("维修中"));
        stats.put("scrapped", deviceRepository.countByStatus("报废"));
        return stats;
    }

    public Map<String, Object> getApplyStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", applyRepository.count());
        stats.put("pending", applyRepository.countByStatus("待审核"));
        stats.put("approved", applyRepository.countByStatus("已通过"));
        stats.put("rejected", applyRepository.countByStatus("已驳回"));
        return stats;
    }

    public Map<String, Object> getBorrowStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", borrowRecordRepository.count());
        stats.put("borrowing", borrowRecordRepository.countByStatus("领用中"));
        stats.put("returned", borrowRecordRepository.countByStatus("已归还"));
        stats.put("overdue", borrowRecordRepository.countByStatus("逾期"));
        return stats;
    }

    public Map<String, Object> getRepairStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", repairRepository.count());
        stats.put("pending", repairRepository.countByStatus("待处理"));
        stats.put("repairing", repairRepository.countByStatus("维修中"));
        stats.put("completed", repairRepository.countByStatus("已修复"));
        stats.put("cannotFix", repairRepository.countByStatus("无法修复"));
        return stats;
    }

    public List<Map<String, Object>> getMonthlyStats(int year) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (int month = 1; month <= 12; month++) {
            Map<String, Object> monthStats = new HashMap<>();
            monthStats.put("month", month);
            monthStats.put("applies", 0);
            monthStats.put("borrows", 0);
            monthStats.put("repairs", 0);
            result.add(monthStats);
        }
        return result;
    }

    public List<Map<String, Object>> getDeviceUsageRanking() {
        return deviceRepository.findUsageRanking();
    }

    public List<Map<String, Object>> getLabUsageStats() {
        return labRepository.findUsageStats();
    }
}