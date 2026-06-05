package com.lab.repository;

import com.lab.entity.Repair;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RepairRepository extends JpaRepository<Repair, Long> {
    List<Repair> findByDeviceDeviceId(Long deviceId);
    List<Repair> findByStatus(String status);
    List<Repair> findByUserUserId(Long userId);
    Page<Repair> findByUserUserId(Long userId, Pageable pageable);
    long countByStatus(String status);
    long countByUserUserId(Long userId);

    @Query("UPDATE Repair r SET r.deleted = true, r.updateTime = CURRENT_TIMESTAMP WHERE r.repairId = :id")
    void softDeleteById(@Param("id") Long id);
}