package com.lab.repository;

import com.lab.entity.BorrowRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {
    List<BorrowRecord> findByUserUserId(Long userId);
    Page<BorrowRecord> findByUserUserId(Long userId, Pageable pageable);
    List<BorrowRecord> findByUserUserIdAndStatus(Long userId, String status);
    List<BorrowRecord> findByDeviceDeviceId(Long deviceId);
    List<BorrowRecord> findByStatus(String status);
    long countByStatus(String status);
}