package com.lab.service.impl;

import com.lab.entity.Apply;
import com.lab.repository.ApplyRepository;
import com.lab.service.ApplyService;
import com.lab.service.DeviceService;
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

  @Autowired
  private DeviceService deviceService;

  @Override
  public Apply save(Apply apply) {
    // 检查是否是新申请（applyId为null表示新申请）
    boolean isNewApply = apply.getApplyId() == null;
    
    // 只有新申请时才根据设备类型设置初始状态
    if (isNewApply) {
      // 检查设备类型，实现差异化流程
      Long deviceId = apply.getDevice().getDeviceId();
      
      // 1. 固定设备：禁止申请借用
      if (deviceService.isFixedDevice(deviceId)) {
        throw new RuntimeException("固定设备不可外借");
      }
      
      // 2. 易耗品：无需审核，直接领用，扣减库存
      if (deviceService.isConsumableDevice(deviceId)) {
        apply.setStatus("已通过");
        apply.setApproveLevel("ONE");
        apply.setNeedReturn(false);
        // 扣减库存
        deviceService.reduceStock(deviceId, 1);
      }
      
      // 3. 国资设备：两级审核，必须归还
      else if (deviceService.isStateDevice(deviceId)) {
        apply.setStatus("待审核");
        apply.setApproveLevel("TWO");
        apply.setNeedReturn(true);
      }
      
      // 4. 仪器仪表：一级审核，需要归还
      else if (deviceService.isInstrumentDevice(deviceId)) {
        apply.setStatus("待审核");
        apply.setApproveLevel("ONE");
        apply.setNeedReturn(true);
      }
    } else {
      // 对于已有申请（更新操作），处理审核时间和意见
      // 获取原始申请记录
      Apply originalApply = applyRepository.findByApplyId(apply.getApplyId());
      
      // 检查状态是否发生变化
      if (originalApply != null && !originalApply.getStatus().equals(apply.getStatus())) {
        // 如果状态变为已通过或已驳回，设置审核时间
        if ("已通过".equals(apply.getStatus()) || "已驳回".equals(apply.getStatus())) {
          apply.setApproveTime(java.time.LocalDateTime.now());
        }
        
        // 验证审核人角色
        if ("TWO".equals(apply.getApproveLevel())) {
          // 两级审核验证
          if ("待二级审核".equals(apply.getStatus()) && apply.getFirstApproveUser() != null) {
            // 确保一级审核人已设置
            if (apply.getFirstApproveUser().getUserId() == null) {
              throw new RuntimeException("一级审核人未设置");
            }
          } else if ("已通过".equals(apply.getStatus()) && apply.getSecondApproveUser() != null) {
            // 确保二级审核人已设置
            if (apply.getSecondApproveUser().getUserId() == null) {
              throw new RuntimeException("二级审核人未设置");
            }
            // 确保一级审核人已设置
            if (apply.getFirstApproveUser() == null || apply.getFirstApproveUser().getUserId() == null) {
              throw new RuntimeException("一级审核人未设置");
            }
            // 确保一级和二级审核人不是同一个人
            if (apply.getFirstApproveUser().getUserId().equals(apply.getSecondApproveUser().getUserId())) {
              throw new RuntimeException("同一人不能连续完成一级和二级审核");
            }
          }
        } else {
          // 一级审核验证
          if ("已通过".equals(apply.getStatus()) || "已驳回".equals(apply.getStatus())) {
            // 确保审核人已设置
            if (apply.getFirstApproveUser() == null || apply.getFirstApproveUser().getUserId() == null) {
              throw new RuntimeException("审核人未设置");
            }
          }
        }
      }
    }
    
    return applyRepository.save(apply);
  }

  @Override
  public Optional<Apply> findById(Long id) {
    Apply apply = applyRepository.findByApplyId(id);
    return Optional.ofNullable(apply);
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
    applyRepository.softDeleteById(id);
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

  @Override
  public boolean existsPendingApply(Long userId, Long deviceId, java.time.LocalDateTime startTime, java.time.LocalDateTime endTime) {
    long count = applyRepository.countByUserUserIdAndDeviceDeviceIdAndStartTimeAndEndTimeAndStatus(
        userId, deviceId, startTime, endTime, "待审核");
    return count > 0;
  }
}