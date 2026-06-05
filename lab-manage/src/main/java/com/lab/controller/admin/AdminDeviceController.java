package com.lab.controller.admin;

import com.lab.common.Result;
import com.lab.entity.Device;
import com.lab.service.DeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/admin/devices")
@PreAuthorize("hasAnyAuthority('ROLE_负责人', 'ROLE_管理员', 'ROLE_ADMIN', 'ROLE_MANAGER')")
public class AdminDeviceController {

  @Autowired
  private DeviceService deviceService;

  @GetMapping
  public Result<Page<Device>> findAll(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size,
      @RequestParam(required = false) String deviceName,
      @RequestParam(required = false) Long typeId,
      @RequestParam(required = false) String deviceTypeCategory,
      @RequestParam(required = false) String status,
      @RequestParam(defaultValue = "deviceId") String sortBy,
      @RequestParam(defaultValue = "desc") String direction) {
    Sort sort = Sort.by(direction.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC, sortBy);
    Pageable pageable = PageRequest.of(page, size, sort);

    if ((deviceName != null && !deviceName.isEmpty()) || typeId != null || (status != null && !status.isEmpty()) || (deviceTypeCategory != null && !deviceTypeCategory.isEmpty())) {
      return Result.success(deviceService.searchWithTypeCategory(deviceName, typeId, status, deviceTypeCategory, null, pageable));
    }
    return Result.success(deviceService.findAll(pageable));
  }

  @GetMapping("/{id}")
  public Result<Device> findById(@PathVariable Long id) {
    return deviceService.findById(id)
        .map(Result::success)
        .orElse(Result.error("设备不存在"));
  }

  @PostMapping
  public Result<Device> save(@RequestBody Device device) {
    return Result.success(deviceService.save(device));
  }

  @PutMapping("/{id}")
  public Result<Device> update(@PathVariable Long id, @RequestBody Device device) {
    device.setDeviceId(id);
    return Result.success(deviceService.save(device));
  }

  @DeleteMapping("/{id}")
  public Result<Void> deleteById(@PathVariable Long id) {
    deviceService.deleteById(id);
    return Result.success();
  }

  @GetMapping("/search")
  public Result<List<Device>> search(
      @RequestParam(required = false) String deviceName,
      @RequestParam(required = false) String model,
      @RequestParam(required = false) String status,
      @RequestParam(required = false) Long labId,
      @RequestParam(required = false) Long typeId) {
    return Result.success(deviceService.search(deviceName, model, status, labId, typeId));
  }

  @GetMapping("/by-status/{status}")
  public Result<List<Device>> findByStatus(@PathVariable String status) {
    return Result.success(deviceService.findByStatus(status));
  }

  @GetMapping("/by-lab/{labId}")
  public Result<List<Device>> findByLabId(@PathVariable Long labId) {
    return Result.success(deviceService.findByLabId(labId));
  }

  @GetMapping("/by-type/{typeId}")
  public Result<List<Device>> findByTypeId(@PathVariable Long typeId) {
    return Result.success(deviceService.findByTypeId(typeId));
  }

  @PutMapping("/{id}/status")
  public Result<Device> updateStatus(@PathVariable Long id, @RequestParam String status) {
    Device device = deviceService.findById(id)
        .orElseThrow(() -> new RuntimeException("设备不存在"));
    device.setStatus(status);
    return Result.success(deviceService.save(device));
  }

  @GetMapping("/check-device-code")
  public Result<Boolean> checkDeviceCode(@RequestParam String deviceCode, @RequestParam(required = false) Long deviceId) {
    boolean exists;
    if (deviceId != null) {
      exists = deviceService.existsByDeviceCodeAndDeviceIdNot(deviceCode, deviceId);
    } else {
      exists = deviceService.existsByDeviceCode(deviceCode);
    }
    return Result.success(exists);
  }

  @PutMapping("/{id}/stock")
  public Result<Device> updateStock(@PathVariable Long id, @RequestParam Integer stock) {
    Device device = deviceService.findById(id)
        .orElseThrow(() -> new RuntimeException("设备不存在"));
    device.setStock(stock);
    return Result.success(deviceService.save(device));
  }
}