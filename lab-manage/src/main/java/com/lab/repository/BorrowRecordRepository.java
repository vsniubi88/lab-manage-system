package com.lab.repository;

import com.lab.entity.BorrowRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {
    List<BorrowRecord> findByUserUserId(Long userId);
    Page<BorrowRecord> findByUserUserId(Long userId, Pageable pageable);
    List<BorrowRecord> findByUserUserIdAndStatus(Long userId, String status);
    List<BorrowRecord> findByDeviceDeviceId(Long deviceId);
    List<BorrowRecord> findByDeviceDeviceIdAndStatus(Long deviceId, String status);
    List<BorrowRecord> findByStatus(String status);
    long countByStatus(String status);
    void deleteByDeviceDeviceId(Long deviceId);
    // 查询最近7天的借用记录，按日期分组统计
    @Query(value = "SELECT DATE(borrow_time) as borrowDate, COUNT(*) as count FROM borrow_record WHERE borrow_time >= DATE_SUB(CURDATE(), INTERVAL 7 DAY) GROUP BY DATE(borrow_time) ORDER BY borrowDate", nativeQuery = true)
    List<Map<String, Object>> findRecentBorrowsByDate();
    
    // 查询指定日期范围的借用记录
    @Query(value = "SELECT DATE(borrow_time) as borrowDate, COUNT(*) as count FROM borrow_record WHERE DATE(borrow_time) BETWEEN :startDate AND :endDate GROUP BY DATE(borrow_time) ORDER BY borrowDate", nativeQuery = true)
    List<Map<String, Object>> findBorrowsByDateRange(@Param("startDate") String startDate, @Param("endDate") String endDate);
    
    // 查询本月的借用记录数量
    @Query(value = "SELECT COUNT(*) FROM borrow_record WHERE YEAR(borrow_time) = YEAR(CURDATE()) AND MONTH(borrow_time) = MONTH(CURDATE())", nativeQuery = true)
    long countCurrentMonthBorrows();

    @Query("UPDATE BorrowRecord b SET b.deleted = true, b.updateTime = CURRENT_TIMESTAMP WHERE b.recordId = :id")
    void softDeleteById(@Param("id") Long id);
}