package com.lab.service.impl;

import com.lab.entity.Apply;
import com.lab.repository.ApplyRepository;
import com.lab.service.ApplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ApplyServiceImpl implements ApplyService {

  @Autowired
  private ApplyRepository applyRepository;

  @Override
  public Apply save(Apply apply) {
    return applyRepository.save(apply);
  }

  @Override
  public Optional<Apply> findById(Long id) {
    return applyRepository.findById(id);
  }

  @Override
  public List<Apply> findAll() {
    return applyRepository.findAll();
  }

  @Override
  public Page<Apply> findAll(Pageable pageable) {
    return applyRepository.findAll(pageable);
  }

  @Override
  public List<Apply> findByUserId(Long userId) {
    return applyRepository.findByUserUserId(userId);
  }

  @Override
  public Page<Apply> findByUserId(Long userId, Pageable pageable) {
    return applyRepository.findByUserUserId(userId, pageable);
  }

  @Override
  public Page<Apply> findByUserIdAndStatus(Long userId, String status, Pageable pageable) {
    return applyRepository.findByUserUserIdAndStatus(userId, status, pageable);
  }

  @Override
  public List<Apply> findByUserIdAndStatus(Long userId, String status) {
    return applyRepository.findByUserUserIdAndStatus(userId, status);
  }

  @Override
  public List<Apply> findByStatus(String status) {
    return applyRepository.findByStatus(status);
  }

  @Override
  public Page<Apply> findByStatus(String status, Pageable pageable) {
    return applyRepository.findByStatus(status, pageable);
  }

  @Override
  public List<Apply> findByDeviceId(Long deviceId) {
    return applyRepository.findByDeviceDeviceId(deviceId);
  }

  @Override
  public void deleteById(Long id) {
    applyRepository.deleteById(id);
  }

  @Override
  public Map<String, Object> getStatistics() {
    Map<String, Object> stats = new HashMap<>();
    stats.put("total", applyRepository.count());
    stats.put("pending", applyRepository.countByStatus("待审核"));
    stats.put("approved", applyRepository.countByStatus("已通过"));
    stats.put("rejected", applyRepository.countByStatus("已驳回"));
    return stats;
  }
}