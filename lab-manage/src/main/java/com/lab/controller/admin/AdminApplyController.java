package com.lab.controller.admin;

import com.lab.common.Result;
import com.lab.entity.Apply;
import com.lab.entity.BorrowRecord;
import com.lab.entity.Device;
import com.lab.entity.Lab;
import com.lab.entity.User;
import com.lab.service.ApplyService;
import com.lab.service.BorrowRecordService;
import com.lab.service.DeviceService;
import com.lab.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/admin/applies")
@PreAuthorize("hasAnyAuthority('ROLE_负责人', 'ROLE_管理员', 'ROLE_ADMIN', 'ROLE_MANAGER')")
public class AdminApplyController {

  @Autowired
  private ApplyService applyService;

  @Autowired
  private BorrowRecordService borrowRecordService;

  @Autowired
  private UserService userService;

  @Autowired
  private DeviceService deviceService;

  @GetMapping
  public Result<Page<Apply>> findAll(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(required = false) String status) {
    Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "applyId"));
    if (status != null && !status.isEmpty()) {
      // 当状态为"待审核"时，同时返回状态为"待审核"和"待二级审核"的申请
      if ("待审核".equals(status)) {
        // 这里需要修改 ApplyService 来支持查询多个状态
        // 暂时返回所有申请，让前端过滤
        return Result.success(applyService.findAll(pageable));
      }
      return Result.success(applyService.findByStatus(status, pageable));
    }
    return Result.success(applyService.findAll(pageable));
  }

  @GetMapping("/{id}")
  public Result<Apply> findById(@PathVariable Long id) {
    return applyService.findById(id)
        .map(Result::success)
        .orElse(Result.error("申请不存在"));
  }

  @GetMapping("/status/{status}")
  public Result<List<Apply>> findByStatus(@PathVariable String status) {
    return Result.success(applyService.findByStatus(status));
  }

  @GetMapping("/pending")
  public Result<List<Apply>> findPending() {
    return Result.success(applyService.findByStatus("待审核"));
  }

  @PostMapping("/{id}/approve")
  public Result<Apply> approve(@PathVariable Long id, @RequestParam(required = false) String remark) {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    String username = auth.getName();
    User currentUser = userService.findByUsername(username)
        .orElseThrow(() -> new RuntimeException("用户不存在"));

    Apply apply = applyService.findById(id)
        .orElseThrow(() -> new RuntimeException("申请不存在"));

    // 实现两级审核逻辑
    if ("TWO".equals(apply.getApproveLevel())) {
      // 国资设备，需要两级审核（负责人和设备管理员都审核，无顺序限制）
      Device device = deviceService.findById(apply.getDevice().getDeviceId())
          .orElseThrow(() -> new RuntimeException("设备不存在"));
      Lab lab = device.getLab();
      if (lab == null) {
        return Result.error("设备未分配实验室");
      }
      
      // 检查当前用户角色
      List<User> labSupervisors = lab.getSupervisors();
      boolean isLabSupervisor = false;
      if (labSupervisors != null) {
        isLabSupervisor = labSupervisors.stream()
            .anyMatch(supervisor -> supervisor.getUserId().equals(currentUser.getUserId()));
      }
      
      User deviceManager = device.getManager();
      boolean isDeviceManager = deviceManager != null && 
          deviceManager.getUserId().equals(currentUser.getUserId());
      
      if (!isLabSupervisor && !isDeviceManager) {
        return Result.error("只有设备所在实验室的负责人或设备管理员才能进行审核");
      }

      // 检查是否已经审核过
      if (isLabSupervisor && apply.getFirstApproveUser() != null && 
          apply.getFirstApproveUser().getUserId().equals(currentUser.getUserId())) {
        return Result.error("您已完成审核，不能重复审核");
      }
      if (isDeviceManager && apply.getSecondApproveUser() != null && 
          apply.getSecondApproveUser().getUserId().equals(currentUser.getUserId())) {
        return Result.error("您已完成审核，不能重复审核");
      }

      // 根据角色记录审核信息
      // 优先检查设备管理员角色
      if (isDeviceManager && apply.getSecondApproveUser() == null) {
        // 设备管理员审核
        apply.setSecondApproveUser(currentUser);
        apply.setSecondApproveRemark(remark);
        apply.setSecondApproveTime(LocalDateTime.now());
      } else if (isLabSupervisor && apply.getFirstApproveUser() == null) {
        // 实验室负责人审核
        apply.setFirstApproveUser(currentUser);
        apply.setFirstApproveRemark(remark);
        apply.setFirstApproveTime(LocalDateTime.now());
      }

      // 检查是否两个审核都完成了
      if (apply.getFirstApproveUser() != null && apply.getSecondApproveUser() != null) {
        apply.setStatus("已通过");
      } else if (apply.getFirstApproveUser() != null) {
        // 负责人已审核，等待设备管理员审核
        apply.setStatus("待管理员审核");
      } else if (apply.getSecondApproveUser() != null) {
        // 设备管理员已审核，等待负责人审核
        apply.setStatus("待负责人审核");
      } else {
        // 保持待审核状态，等待任一角色审核
        apply.setStatus("待审核");
      }
    } else {
      // 一级审核设备：设备所在的实验室负责人或设备管理员
      Device device = deviceService.findById(apply.getDevice().getDeviceId())
          .orElseThrow(() -> new RuntimeException("设备不存在"));
      
      // 检查当前用户是否是实验室负责人或设备管理员
      boolean hasPermission = false;
      
      // 检查是否是实验室负责人
      Lab lab = device.getLab();
      if (lab != null) {
        List<User> labSupervisors = lab.getSupervisors();
        if (labSupervisors != null) {
          hasPermission = labSupervisors.stream()
              .anyMatch(supervisor -> supervisor.getUserId().equals(currentUser.getUserId()));
        }
      }
      
      // 检查是否是设备管理员
      User deviceManager = device.getManager();
      if (!hasPermission && deviceManager != null) {
        hasPermission = deviceManager.getUserId().equals(currentUser.getUserId());
      }
      
      if (!hasPermission) {
        return Result.error("只有设备所在实验室的负责人或设备管理员才能进行审核");
      }

      // 一级审核通过
      apply.setStatus("已通过");
      apply.setFirstApproveUser(currentUser);
      apply.setFirstApproveRemark(remark);
      apply.setFirstApproveTime(LocalDateTime.now());
    }

    return Result.success(applyService.save(apply));
  }

  @PostMapping("/{id}/reject")
  public Result<Apply> reject(@PathVariable Long id, @RequestParam String remark) {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    String username = auth.getName();
    User currentUser = userService.findByUsername(username)
        .orElseThrow(() -> new RuntimeException("用户不存在"));

    Apply apply = applyService.findById(id)
        .orElseThrow(() -> new RuntimeException("申请不存在"));

    // 检查权限
    Device device = deviceService.findById(apply.getDevice().getDeviceId())
        .orElseThrow(() -> new RuntimeException("设备不存在"));
    
    boolean hasPermission = false;
    
    // 检查是否是实验室负责人
    Lab lab = device.getLab();
    if (lab != null) {
      List<User> labSupervisors = lab.getSupervisors();
      if (labSupervisors != null) {
        hasPermission = labSupervisors.stream()
            .anyMatch(supervisor -> supervisor.getUserId().equals(currentUser.getUserId()));
      }
    }
    
    // 检查是否是设备管理员
    User deviceManager = device.getManager();
    if (!hasPermission && deviceManager != null) {
      hasPermission = deviceManager.getUserId().equals(currentUser.getUserId());
    }
    
    if (!hasPermission) {
      return Result.error("只有设备所在实验室的负责人或设备管理员才能进行审核");
    }

    // 无论处于什么审核阶段，都直接驳回
    apply.setStatus("已驳回");
    if ("待审核".equals(apply.getStatus())) {
      apply.setFirstApproveUser(currentUser);
      apply.setFirstApproveRemark(remark);
      apply.setFirstApproveTime(LocalDateTime.now());
    } else if ("待二级审核".equals(apply.getStatus())) {
      apply.setSecondApproveUser(currentUser);
      apply.setSecondApproveRemark(remark);
      apply.setSecondApproveTime(LocalDateTime.now());
    }

    return Result.success(applyService.save(apply));
  }

  @PostMapping("/{id}/pickup")
  public Result<Apply> pickup(@PathVariable Long id) {
    Apply apply = applyService.findById(id)
            .orElseThrow(() -> new RuntimeException("申请不存在"));

    apply.setStatus("已领用");

    // 更新设备状态为借用中 - 使用deviceId直接获取设备
    if (apply.getDeviceId() != null) {
      deviceService.findById(apply.getDeviceId()).ifPresent(device -> {
        device.setStatus("借用中");
        deviceService.save(device);
        
        // 创建borrow_record记录
        BorrowRecord borrowRecord = new BorrowRecord();
        borrowRecord.setApply(apply);
        borrowRecord.setDevice(device);
        borrowRecord.setUser(apply.getUser());
        borrowRecord.setBorrowTime(LocalDateTime.now());
        borrowRecord.setStatus("领用中");
        borrowRecordService.save(borrowRecord);
      });
    }

    return Result.success(applyService.save(apply));
  }

  @PostMapping("/{id}/return")
  public Result<Apply> returnDevice(@PathVariable Long id) {
    Apply apply = applyService.findById(id)
            .orElseThrow(() -> new RuntimeException("申请不存在"));

    apply.setStatus("已归还");

    // 更新设备状态为正常 - 使用deviceId直接获取设备
    if (apply.getDeviceId() != null) {
      deviceService.findById(apply.getDeviceId()).ifPresent(device -> {
        device.setStatus("正常");
        deviceService.save(device);
        
        // 更新borrow_record记录状态
        List<BorrowRecord> records = borrowRecordService.findByDeviceIdAndStatus(device.getDeviceId(), "领用中");
        if (!records.isEmpty()) {
          BorrowRecord record = records.get(0);
          record.setStatus("已归还");
          record.setReturnTime(LocalDateTime.now());
          borrowRecordService.save(record);
        }
      });
    }

    return Result.success(applyService.save(apply));
  }

  @GetMapping("/statistics")
  public Result<java.util.Map<String, Object>> getStatistics() {
    return Result.success(applyService.getStatistics());
  }
}