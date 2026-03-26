package com.lab.repository;

import com.lab.entity.Apply;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApplyRepository extends JpaRepository<Apply, Long> {
  List<Apply> findByUserUserId(Long userId);

  Page<Apply> findByUserUserId(Long userId, Pageable pageable);

  List<Apply> findByUserUserIdAndStatus(Long userId, String status);

  Page<Apply> findByUserUserIdAndStatus(Long userId, String status, Pageable pageable);

  List<Apply> findByStatus(String status);

  Page<Apply> findByStatus(String status, Pageable pageable);

  List<Apply> findByDeviceDeviceId(Long deviceId);

  long countByStatus(String status);

  long countByUserUserId(Long userId);
}