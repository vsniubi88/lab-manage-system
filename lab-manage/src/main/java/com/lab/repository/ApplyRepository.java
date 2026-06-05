package com.lab.repository;

import com.lab.entity.Apply;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApplyRepository extends JpaRepository<Apply, Long> {
  @EntityGraph(attributePaths = {"user", "device"})
  List<Apply> findByUserUserId(Long userId);

  @EntityGraph(attributePaths = {"user", "device"})
  Page<Apply> findByUserUserId(Long userId, Pageable pageable);

  @EntityGraph(attributePaths = {"user", "device"})
  List<Apply> findByUserUserIdAndStatus(Long userId, String status);

  @EntityGraph(attributePaths = {"user", "device"})
  Page<Apply> findByUserUserIdAndStatus(Long userId, String status, Pageable pageable);

  @EntityGraph(attributePaths = {"user", "device"})
  List<Apply> findByStatus(String status);

  @EntityGraph(attributePaths = {"user", "device"})
  Page<Apply> findByStatus(String status, Pageable pageable);

  @EntityGraph(attributePaths = {"user", "device"})
  List<Apply> findByDeviceDeviceId(Long deviceId);

  @EntityGraph(attributePaths = {"user", "device"})
  Page<Apply> findAll(Pageable pageable);

  @EntityGraph(attributePaths = {"user", "device"})
  List<Apply> findAll();

  @EntityGraph(attributePaths = {"user", "device"})
  Apply findByApplyId(Long applyId);

  long countByStatus(String status);

  long countByUserUserId(Long userId);

  // 检查是否存在重复的待审核申请
  long countByUserUserIdAndDeviceDeviceIdAndStartTimeAndEndTimeAndStatus(
      Long userId, Long deviceId, java.time.LocalDateTime startTime, java.time.LocalDateTime endTime, String status);

  // 统计所有待审核的申请（包括待审核、待负责人审核、待管理员审核）
  long countByStatusIn(List<String> statuses);

  @Query("UPDATE Apply a SET a.deleted = true, a.updateTime = CURRENT_TIMESTAMP WHERE a.applyId = :id")
  void softDeleteById(@Param("id") Long id);
}