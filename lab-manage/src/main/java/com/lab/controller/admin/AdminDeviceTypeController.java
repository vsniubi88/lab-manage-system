package com.lab.controller.admin;

import com.lab.common.Result;
import com.lab.entity.DeviceType;
import com.lab.service.DeviceTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/device-types")
@PreAuthorize("hasAnyAuthority('ROLE_负责人', 'ROLE_管理员', 'ROLE_ADMIN', 'ROLE_MANAGER')")
public class AdminDeviceTypeController {

    @Autowired
    private DeviceTypeService deviceTypeService;

    @GetMapping
    public Result<List<DeviceType>> findAll() {
        return Result.success(deviceTypeService.findAll());
    }

    @GetMapping("/{id}")
    public Result<DeviceType> findById(@PathVariable Long id) {
        return deviceTypeService.findById(id)
                .map(Result::success)
                .orElse(Result.error("设备类型不存在"));
    }

    @PostMapping
    public Result<DeviceType> save(@RequestBody DeviceType deviceType) {
        return Result.success(deviceTypeService.save(deviceType));
    }

    @PutMapping("/{id}")
    public Result<DeviceType> update(@PathVariable Long id, @RequestBody DeviceType deviceType) {
        deviceType.setTypeId(id);
        return Result.success(deviceTypeService.save(deviceType));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteById(@PathVariable Long id) {
        deviceTypeService.deleteById(id);
        return Result.success();
    }
}
