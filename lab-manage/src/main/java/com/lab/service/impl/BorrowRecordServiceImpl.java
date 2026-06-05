package com.lab.service.impl;

import com.lab.entity.BorrowRecord;
import com.lab.repository.BorrowRecordRepository;
import com.lab.service.BorrowRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class BorrowRecordServiceImpl implements BorrowRecordService {

    @Autowired
    private BorrowRecordRepository borrowRecordRepository;

    @Override
    public BorrowRecord save(BorrowRecord borrowRecord) {
        return borrowRecordRepository.save(borrowRecord);
    }

    @Override
    public Optional<BorrowRecord> findById(Long id) {
        return borrowRecordRepository.findById(id);
    }

    @Override
    public List<BorrowRecord> findAll() {
        return borrowRecordRepository.findAll();
    }

    @Override
    public Page<BorrowRecord> findAll(Pageable pageable) {
        return borrowRecordRepository.findAll(pageable);
    }

    @Override
    public List<BorrowRecord> findByUserId(Long userId) {
        return borrowRecordRepository.findByUserUserId(userId);
    }

    @Override
    public Page<BorrowRecord> findByUserId(Long userId, Pageable pageable) {
        return borrowRecordRepository.findByUserUserId(userId, pageable);
    }

    @Override
    public List<BorrowRecord> findByUserIdAndStatus(Long userId, String status) {
        return borrowRecordRepository.findByUserUserIdAndStatus(userId, status);
    }

    @Override
    public List<BorrowRecord> findByStatus(String status) {
        return borrowRecordRepository.findByStatus(status);
    }

    @Override
    public List<BorrowRecord> findByDeviceId(Long deviceId) {
        return borrowRecordRepository.findByDeviceDeviceId(deviceId);
    }

    @Override
    public List<BorrowRecord> findByDeviceIdAndStatus(Long deviceId, String status) {
        return borrowRecordRepository.findByDeviceDeviceIdAndStatus(deviceId, status);
    }

    @Override
    public void deleteById(Long id) {
        borrowRecordRepository.softDeleteById(id);
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("total", borrowRecordRepository.count());
        stats.put("borrowing", borrowRecordRepository.countByStatus("领用中"));
        stats.put("returned", borrowRecordRepository.countByStatus("已归还"));
        stats.put("overdue", borrowRecordRepository.countByStatus("逾期"));
        return stats;
    }
}