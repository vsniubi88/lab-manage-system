package com.lab.service;

import com.lab.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.text.SimpleDateFormat;
import java.util.Date;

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

    @org.springframework.cache.annotation.Cacheable(value = "dashboardStats", key = "'dashboard'", unless = "#result == null")
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalDevices", deviceRepository.count());
        stats.put("totalUsers", userRepository.count());
        stats.put("totalLabs", labRepository.count());
        // 统计所有待审核的申请（包括待审核、待负责人审核、待管理员审核）
        List<String> pendingStatuses = Arrays.asList("待审核", "待负责人审核", "待管理员审核");
        stats.put("pendingApplies", applyRepository.countByStatusIn(pendingStatuses));
        stats.put("borrowingCount", borrowRecordRepository.countByStatus("领用中"));
        stats.put("pendingRepairs", repairRepository.countByStatus("待处理"));
        // 添加维修中设备数量
        stats.put("repairingDevices", deviceRepository.countByStatus("维修中"));
        // 添加本月借出次数（真实数据）
        stats.put("monthlyBorrows", borrowRecordRepository.countCurrentMonthBorrows());
        
        // 设备状态分布
        List<Map<String, Object>> deviceStatusDist = new ArrayList<>();
        Map<String, Object> normalStatus = new HashMap<>();
        normalStatus.put("name", "正常");
        normalStatus.put("value", deviceRepository.countByStatus("正常"));
        deviceStatusDist.add(normalStatus);
        
        Map<String, Object> usingStatus = new HashMap<>();
        usingStatus.put("name", "借用中");
        usingStatus.put("value", deviceRepository.countByStatus("借用中"));
        deviceStatusDist.add(usingStatus);
        
        Map<String, Object> repairingStatus = new HashMap<>();
        repairingStatus.put("name", "维修中");
        repairingStatus.put("value", deviceRepository.countByStatus("维修中"));
        deviceStatusDist.add(repairingStatus);
        
        Map<String, Object> scrappedStatus = new HashMap<>();
        scrappedStatus.put("name", "报废");
        scrappedStatus.put("value", deviceRepository.countByStatus("报废"));
        deviceStatusDist.add(scrappedStatus);
        stats.put("deviceStatusDist", deviceStatusDist);
        
        // 最近7天借用统计
        Map<String, Object> weeklyBorrows = new HashMap<>();
        List<String> dates = new ArrayList<>();
        List<Integer> counts = new ArrayList<>();
        
        // 生成最近7天的日期
        Calendar calendar = Calendar.getInstance();
        Map<String, Integer> dateCountMap = new HashMap<>();
        
        // 初始化最近7天的日期和计数（默认为0）
        for (int i = 6; i >= 0; i--) {
            calendar.add(Calendar.DAY_OF_MONTH, -i);
            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd");
            String dateStr = sdf.format(calendar.getTime());
            dates.add(dateStr);
            dateCountMap.put(dateStr, 0);
            calendar.add(Calendar.DAY_OF_MONTH, i); // 重置
        }
        
        // 从数据库查询最近7天的借用记录
        List<Map<String, Object>> recentBorrows = borrowRecordRepository.findRecentBorrowsByDate();
        
        // 处理查询结果，更新日期计数
        for (Map<String, Object> borrow : recentBorrows) {
            java.sql.Date borrowDate = (java.sql.Date) borrow.get("borrowDate");
            Long count = (Long) borrow.get("count");
            
            // 格式化日期为 MM/dd 格式
            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd");
            String dateStr = sdf.format(borrowDate);
            
            // 更新对应日期的计数
            if (dateCountMap.containsKey(dateStr)) {
                dateCountMap.put(dateStr, count.intValue());
            }
        }
        
        // 根据日期顺序生成计数列表
        for (String date : dates) {
            counts.add(dateCountMap.get(date));
        }
        
        weeklyBorrows.put("dates", dates);
        weeklyBorrows.put("counts", counts);
        stats.put("weeklyBorrows", weeklyBorrows);
        
        return stats;
    }

    @org.springframework.cache.annotation.Cacheable(value = "deviceStats", key = "'device'", unless = "#result == null")
    public Map<String, Object> getDeviceStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", deviceRepository.count());
        stats.put("available", deviceRepository.countByStatus("正常"));
        stats.put("inUse", deviceRepository.countByStatus("领用中"));
        stats.put("repairing", deviceRepository.countByStatus("维修中"));
        stats.put("scrapped", deviceRepository.countByStatus("报废"));
        
        // 添加设备类型分布统计
        List<Map<String, Object>> typeDist = new ArrayList<>();
        String[] categories = {"fixed", "state", "instrument", "consumables"};
        String[] categoryNames = {"固定设备", "国资设备", "仪器仪表", "易耗品"};
        for (int i = 0; i < categories.length; i++) {
            Map<String, Object> typeItem = new HashMap<>();
            typeItem.put("name", categories[i]);
            typeItem.put("value", deviceRepository.countByDeviceTypeCategory(categories[i]));
            typeDist.add(typeItem);
        }
        stats.put("typeDist", typeDist);
        
        return stats;
    }

    @org.springframework.cache.annotation.Cacheable(value = "applyStats", key = "'apply'", unless = "#result == null")
    public Map<String, Object> getApplyStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", applyRepository.count());
        stats.put("pending", applyRepository.countByStatus("待审核"));
        stats.put("approved", applyRepository.countByStatus("已通过"));
        stats.put("rejected", applyRepository.countByStatus("已驳回"));
        return stats;
    }

    @org.springframework.cache.annotation.Cacheable(value = "borrowStats", key = "'borrow'", unless = "#result == null")
    public Map<String, Object> getBorrowStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", borrowRecordRepository.count());
        stats.put("borrowing", borrowRecordRepository.countByStatus("领用中"));
        stats.put("returned", borrowRecordRepository.countByStatus("已归还"));
        stats.put("overdue", borrowRecordRepository.countByStatus("逾期"));
        
        // 添加借用趋势数据
        Map<String, Object> trend = new HashMap<>();
        List<String> dates = new ArrayList<>();
        List<Integer> counts = new ArrayList<>();
        
        // 生成最近7天的日期
        Calendar calendar = Calendar.getInstance();
        Map<String, Integer> dateCountMap = new HashMap<>();
        
        // 初始化最近7天的日期和计数（默认为0）
        for (int i = 6; i >= 0; i--) {
            calendar.add(Calendar.DAY_OF_MONTH, -i);
            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd");
            String dateStr = sdf.format(calendar.getTime());
            dates.add(dateStr);
            dateCountMap.put(dateStr, 0);
            calendar.add(Calendar.DAY_OF_MONTH, i); // 重置
        }
        
        // 从数据库查询最近7天的借用记录
        List<Map<String, Object>> recentBorrows = borrowRecordRepository.findRecentBorrowsByDate();
        
        // 处理查询结果，更新日期计数
        for (Map<String, Object> borrow : recentBorrows) {
            java.sql.Date borrowDate = (java.sql.Date) borrow.get("borrowDate");
            Long count = (Long) borrow.get("count");
            
            // 格式化日期为 MM/dd 格式
            SimpleDateFormat sdf = new SimpleDateFormat("MM/dd");
            String dateStr = sdf.format(borrowDate);
            
            // 更新对应日期的计数
            if (dateCountMap.containsKey(dateStr)) {
                dateCountMap.put(dateStr, count.intValue());
            }
        }
        
        // 根据日期顺序生成计数列表
        for (String date : dates) {
            counts.add(dateCountMap.get(date));
        }
        
        trend.put("dates", dates);
        trend.put("counts", counts);
        stats.put("trend", trend);
        
        return stats;
    }
    
    // 支持日期范围查询的借用统计方法
    public Map<String, Object> getBorrowStatsByDateRange(String startDate, String endDate) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", borrowRecordRepository.count());
        stats.put("borrowing", borrowRecordRepository.countByStatus("领用中"));
        stats.put("returned", borrowRecordRepository.countByStatus("已归还"));
        stats.put("overdue", borrowRecordRepository.countByStatus("逾期"));
        
        // 添加借用趋势数据
        Map<String, Object> trend = new HashMap<>();
        List<String> dates = new ArrayList<>();
        List<Integer> counts = new ArrayList<>();
        
        // 生成日期范围内的所有日期
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat displaySdf = new SimpleDateFormat("MM/dd");
        Map<String, Integer> dateCountMap = new HashMap<>();
        
        try {
            // 解析开始和结束日期
            Date start = sdf.parse(startDate);
            Date end = sdf.parse(endDate);
            
            // 生成日期范围内的所有日期
            Calendar current = Calendar.getInstance();
            current.setTime(start);
            
            while (!current.getTime().after(end)) {
                String dateStr = displaySdf.format(current.getTime());
                dates.add(dateStr);
                dateCountMap.put(dateStr, 0);
                current.add(Calendar.DAY_OF_MONTH, 1);
            }
            
            // 从数据库查询指定日期范围的借用记录
            List<Map<String, Object>> recentBorrows = borrowRecordRepository.findBorrowsByDateRange(startDate, endDate);
            
            // 处理查询结果，更新日期计数
            for (Map<String, Object> borrow : recentBorrows) {
                java.sql.Date borrowDate = (java.sql.Date) borrow.get("borrowDate");
                Long count = (Long) borrow.get("count");
                
                // 格式化日期为 MM/dd 格式
                String dateStr = displaySdf.format(borrowDate);
                
                // 更新对应日期的计数
                if (dateCountMap.containsKey(dateStr)) {
                    dateCountMap.put(dateStr, count.intValue());
                }
            }
            
            // 根据日期顺序生成计数列表
            for (String date : dates) {
                counts.add(dateCountMap.get(date));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        trend.put("dates", dates);
        trend.put("counts", counts);
        stats.put("trend", trend);
        
        return stats;
    }

    @org.springframework.cache.annotation.Cacheable(value = "repairStats", key = "'repair'", unless = "#result == null")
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

    // 移除缓存注解，确保返回最新的数据
    public Map<String, Object> getLabUsageStats() {
        Map<String, Object> stats = new HashMap<>();
        List<String> names = new ArrayList<>();
        List<Double> repairRates = new ArrayList<>();
        List<Long> deviceCounts = new ArrayList<>();
        
        List<Map<String, Object>> labStats = labRepository.findUsageStats();
        for (Map<String, Object> labStat : labStats) {
            String name = (String) labStat.get("name");
            Long deviceCount = (Long) labStat.get("deviceCount");
            Long normalCount = (Long) labStat.get("normalCount");
            
            names.add(name);
            deviceCounts.add(deviceCount);
            
            // 计算完好率
            double repairRate = 0.0;
            if (deviceCount != null && deviceCount > 0) {
                repairRate = (double) normalCount / deviceCount * 100;
            }
            repairRates.add(repairRate);
        }
        
        stats.put("names", names);
        stats.put("repairRates", repairRates);
        stats.put("deviceCounts", deviceCounts);
        return stats;
    }
}