package com.lab.controller.mini;

import com.lab.common.Result;
import com.lab.entity.Device;
import com.lab.entity.Lab;
import com.lab.service.DeviceService;
import com.lab.service.LabService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mini/devices")
@PreAuthorize("hasAnyAuthority('ROLE_用户', 'ROLE_USER')")
public class MiniDeviceController {

  @Autowired
  private DeviceService deviceService;

  @Autowired
  private LabService labService;

  @GetMapping
  public Result<Page<Device>> findAll(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(required = false) Long typeId,
      @RequestParam(required = false) String deviceName,
      @RequestParam(required = false) String deviceTypeCategory,
      @RequestParam(required = false) Long labId) {
    Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "deviceId"));
    // 使用更健壮的 Specification 查询方法
    return Result.success(deviceService.searchWithTypeCategory(deviceName, typeId, null, deviceTypeCategory, labId, pageable));
  }

  @GetMapping("/{id}")
  public Result<Device> findById(@PathVariable Long id) {
    return deviceService.findById(id)
        .map(Result::success)
        .orElse(Result.error("设备不存在"));
  }

  @GetMapping("/available")
  public Result<List<Device>> findAvailable() {
    return Result.success(deviceService.findByStatus("正常"));
  }

  @GetMapping("/search")
  public Result<List<Device>> search(@RequestParam String keyword) {
    return Result.success(deviceService.searchByKeyword(keyword));
  }

  @GetMapping("/by-lab/{labId}")
  public Result<List<Device>> findByLabId(@PathVariable Long labId) {
    return Result.success(deviceService.findByLabId(labId));
  }

  @GetMapping("/by-type/{typeId}")
  public Result<List<Device>> findByTypeId(@PathVariable Long typeId) {
    return Result.success(deviceService.findByTypeId(typeId));
  }

  @GetMapping("/labs")
  public Result<List<Lab>> findAllLabs() {
    return Result.success(labService.findAll());
  }
}