package com.lab.service;

import com.lab.entity.BorrowRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface BorrowRecordService {
    BorrowRecord save(BorrowRecord borrowRecord);
    Optional<BorrowRecord> findById(Long id);
    List<BorrowRecord> findAll();
    Page<BorrowRecord> findAll(Pageable pageable);
    List<BorrowRecord> findByUserId(Long userId);
    Page<BorrowRecord> findByUserId(Long userId, Pageable pageable);
    List<BorrowRecord> findByUserIdAndStatus(Long userId, String status);
    List<BorrowRecord> findByStatus(String status);
    List<BorrowRecord> findByDeviceId(Long deviceId);
    List<BorrowRecord> findByDeviceIdAndStatus(Long deviceId, String status);
    void deleteById(Long id);
    Map<String, Object> getStatistics();
}