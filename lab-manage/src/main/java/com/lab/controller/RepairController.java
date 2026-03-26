package com.lab.controller;

import com.lab.common.Result;
import com.lab.entity.Repair;
import com.lab.service.RepairService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/repairs")
public class RepairController {

    @Autowired
    private RepairService repairService;

    @GetMapping
    public Result<List<Repair>> findAll() {
        return Result.success(repairService.findAll());
    }

    @GetMapping("/{id}")
    public Result<Repair> findById(@PathVariable Long id) {
        return repairService.findById(id)
                .map(Result::success)
                .orElse(Result.error("报修记录不存在"));
    }

    @GetMapping("/device/{deviceId}")
    public Result<List<Repair>> findByDeviceId(@PathVariable Long deviceId) {
        return Result.success(repairService.findByDeviceId(deviceId));
    }

    @GetMapping("/status/{status}")
    public Result<List<Repair>> findByStatus(@PathVariable String status) {
        return Result.success(repairService.findByStatus(status));
    }

    @GetMapping("/user/{userId}")
    public Result<List<Repair>> findByUserId(@PathVariable Long userId) {
        return Result.success(repairService.findByUserId(userId));
    }

    @PostMapping
    public Result<Repair> save(@RequestBody Repair repair) {
        return Result.success(repairService.save(repair));
    }

    @PutMapping("/{id}")
    public Result<Repair> update(@PathVariable Long id, @RequestBody Repair repair) {
        repair.setRepairId(id);
        return Result.success(repairService.save(repair));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteById(@PathVariable Long id) {
        repairService.deleteById(id);
        return Result.success();
    }
}