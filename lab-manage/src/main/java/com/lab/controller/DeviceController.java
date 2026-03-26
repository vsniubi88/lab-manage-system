package com.lab.controller;

import com.lab.common.Result;
import com.lab.entity.Device;
import com.lab.service.DeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    @Autowired
    private DeviceService deviceService;

    @GetMapping
    public Result<List<Device>> findAll() {
        return Result.success(deviceService.findAll());
    }

    @GetMapping("/{id}")
    public Result<Device> findById(@PathVariable Long id) {
        return deviceService.findById(id)
                .map(Result::success)
                .orElse(Result.error("设备不存在"));
    }

    @GetMapping("/status/{status}")
    public Result<List<Device>> findByStatus(@PathVariable String status) {
        return Result.success(deviceService.findByStatus(status));
    }

    @GetMapping("/lab/{labId}")
    public Result<List<Device>> findByLabId(@PathVariable Long labId) {
        return Result.success(deviceService.findByLabId(labId));
    }

    @GetMapping("/type/{typeId}")
    public Result<List<Device>> findByTypeId(@PathVariable Long typeId) {
        return Result.success(deviceService.findByTypeId(typeId));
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
}