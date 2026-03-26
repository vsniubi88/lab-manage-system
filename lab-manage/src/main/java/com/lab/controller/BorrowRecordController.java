package com.lab.controller;

import com.lab.common.Result;
import com.lab.entity.BorrowRecord;
import com.lab.service.BorrowRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/borrow-records")
public class BorrowRecordController {

    @Autowired
    private BorrowRecordService borrowRecordService;

    @GetMapping
    public Result<List<BorrowRecord>> findAll() {
        return Result.success(borrowRecordService.findAll());
    }

    @GetMapping("/{id}")
    public Result<BorrowRecord> findById(@PathVariable Long id) {
        return borrowRecordService.findById(id)
                .map(Result::success)
                .orElse(Result.error("借还记录不存在"));
    }

    @GetMapping("/user/{userId}")
    public Result<List<BorrowRecord>> findByUserId(@PathVariable Long userId) {
        return Result.success(borrowRecordService.findByUserId(userId));
    }

    @GetMapping("/device/{deviceId}")
    public Result<List<BorrowRecord>> findByDeviceId(@PathVariable Long deviceId) {
        return Result.success(borrowRecordService.findByDeviceId(deviceId));
    }

    @GetMapping("/status/{status}")
    public Result<List<BorrowRecord>> findByStatus(@PathVariable String status) {
        return Result.success(borrowRecordService.findByStatus(status));
    }

    @PostMapping
    public Result<BorrowRecord> save(@RequestBody BorrowRecord borrowRecord) {
        return Result.success(borrowRecordService.save(borrowRecord));
    }

    @PutMapping("/{id}")
    public Result<BorrowRecord> update(@PathVariable Long id, @RequestBody BorrowRecord borrowRecord) {
        borrowRecord.setRecordId(id);
        return Result.success(borrowRecordService.save(borrowRecord));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteById(@PathVariable Long id) {
        borrowRecordService.deleteById(id);
        return Result.success();
    }
}