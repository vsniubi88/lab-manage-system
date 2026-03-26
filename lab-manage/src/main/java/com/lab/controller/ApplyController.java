package com.lab.controller;

import com.lab.common.Result;
import com.lab.entity.Apply;
import com.lab.service.ApplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applies")
public class ApplyController {

    @Autowired
    private ApplyService applyService;

    @GetMapping
    public Result<List<Apply>> findAll() {
        return Result.success(applyService.findAll());
    }

    @GetMapping("/{id}")
    public Result<Apply> findById(@PathVariable Long id) {
        return applyService.findById(id)
                .map(Result::success)
                .orElse(Result.error("申请不存在"));
    }

    @GetMapping("/user/{userId}")
    public Result<List<Apply>> findByUserId(@PathVariable Long userId) {
        return Result.success(applyService.findByUserId(userId));
    }

    @GetMapping("/status/{status}")
    public Result<List<Apply>> findByStatus(@PathVariable String status) {
        return Result.success(applyService.findByStatus(status));
    }

    @GetMapping("/device/{deviceId}")
    public Result<List<Apply>> findByDeviceId(@PathVariable Long deviceId) {
        return Result.success(applyService.findByDeviceId(deviceId));
    }

    @PostMapping
    public Result<Apply> save(@RequestBody Apply apply) {
        return Result.success(applyService.save(apply));
    }

    @PutMapping("/{id}")
    public Result<Apply> update(@PathVariable Long id, @RequestBody Apply apply) {
        apply.setApplyId(id);
        return Result.success(applyService.save(apply));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteById(@PathVariable Long id) {
        applyService.deleteById(id);
        return Result.success();
    }
}