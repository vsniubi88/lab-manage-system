package com.lab.service;

import com.lab.entity.Apply;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface ApplyService {
  Apply save(Apply apply);

  Optional<Apply> findById(Long id);

  List<Apply> findAll();

  Page<Apply> findAll(Pageable pageable);

  List<Apply> findByUserId(Long userId);

  Page<Apply> findByUserId(Long userId, Pageable pageable);

  Page<Apply> findByUserIdAndStatus(Long userId, String status, Pageable pageable);

  List<Apply> findByUserIdAndStatus(Long userId, String status);

  List<Apply> findByStatus(String status);

  Page<Apply> findByStatus(String status, Pageable pageable);

  List<Apply> findByDeviceId(Long deviceId);

  void deleteById(Long id);

  Map<String, Object> getStatistics();

  // 检查是否存在重复的待审核申请
  boolean existsPendingApply(Long userId, Long deviceId, java.time.LocalDateTime startTime, java.time.LocalDateTime endTime);
}