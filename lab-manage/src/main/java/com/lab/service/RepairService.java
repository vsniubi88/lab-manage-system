package com.lab.service;

import com.lab.entity.Repair;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface RepairService {
    Repair save(Repair repair);
    Optional<Repair> findById(Long id);
    List<Repair> findAll();
    Page<Repair> findAll(Pageable pageable);
    List<Repair> findByUserId(Long userId);
    Page<Repair> findByUserId(Long userId, Pageable pageable);
    List<Repair> findByStatus(String status);
    List<Repair> findByDeviceId(Long deviceId);
    void deleteById(Long id);
    Map<String, Object> getStatistics();
}