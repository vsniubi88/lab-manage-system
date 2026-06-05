package com.lab.service.impl;

import com.lab.entity.Repair;
import com.lab.repository.RepairRepository;
import com.lab.service.RepairService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class RepairServiceImpl implements RepairService {

    @Autowired
    private RepairRepository repairRepository;

    @Override
    public Repair save(Repair repair) {
        return repairRepository.save(repair);
    }

    @Override
    public Optional<Repair> findById(Long id) {
        return repairRepository.findById(id);
    }

    @Override
    public List<Repair> findAll() {
        return repairRepository.findAll();
    }

    @Override
    public Page<Repair> findAll(Pageable pageable) {
        return repairRepository.findAll(pageable);
    }

    @Override
    public List<Repair> findByUserId(Long userId) {
        return repairRepository.findByUserUserId(userId);
    }

    @Override
    public Page<Repair> findByUserId(Long userId, Pageable pageable) {
        return repairRepository.findByUserUserId(userId, pageable);
    }

    @Override
    public List<Repair> findByStatus(String status) {
        return repairRepository.findByStatus(status);
    }

    @Override
    public List<Repair> findByDeviceId(Long deviceId) {
        return repairRepository.findByDeviceDeviceId(deviceId);
    }

    @Override
    public void deleteById(Long id) {
        repairRepository.softDeleteById(id);
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", repairRepository.count());
        stats.put("pending", repairRepository.countByStatus("待处理"));
        stats.put("repairing", repairRepository.countByStatus("维修中"));
        stats.put("completed", repairRepository.countByStatus("已修复"));
        stats.put("cannotFix", repairRepository.countByStatus("无法修复"));
        return stats;
    }
}