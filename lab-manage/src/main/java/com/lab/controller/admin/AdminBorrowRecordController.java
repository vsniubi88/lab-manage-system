package com.lab.controller.admin;

import com.lab.common.Result;
import com.lab.entity.BorrowRecord;
import com.lab.service.BorrowRecordService;
import com.lab.service.DeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/admin/borrow-records")
@PreAuthorize("hasAnyAuthority('ROLE_负责人', 'ROLE_管理员', 'ROLE_ADMIN', 'ROLE_MANAGER')")
public class AdminBorrowRecordController {

    @Autowired
    private BorrowRecordService borrowRecordService;
    
    @Autowired
    private DeviceService deviceService;

    @GetMapping
    public Result<Page<BorrowRecord>> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "recordId"));
        return Result.success(borrowRecordService.findAll(pageable));
    }

    @GetMapping("/{id}")
    public Result<BorrowRecord> findById(@PathVariable Long id) {
        return borrowRecordService.findById(id)
                .map(Result::success)
                .orElse(Result.error("记录不存在"));
    }

    @GetMapping("/status/{status}")
    public Result<List<BorrowRecord>> findByStatus(@PathVariable String status) {
        return Result.success(borrowRecordService.findByStatus(status));
    }

    @GetMapping("/borrowing")
    public Result<List<BorrowRecord>> findBorrowing() {
        return Result.success(borrowRecordService.findByStatus("领用中"));
    }

    @GetMapping("/overdue")
    public Result<List<BorrowRecord>> findOverdue() {
        return Result.success(borrowRecordService.findByStatus("逾期"));
    }

    @PostMapping
    public Result<BorrowRecord> save(@RequestBody BorrowRecord borrowRecord) {
        // 保存借用记录
        BorrowRecord savedRecord = borrowRecordService.save(borrowRecord);
        
        // 更新设备状态为借用中
        if (savedRecord.getDevice() != null) {
            deviceService.findById(savedRecord.getDevice().getDeviceId()).ifPresent(device -> {
                device.setStatus("借用中");
                deviceService.save(device);
            });
        }
        
        return Result.success(savedRecord);
    }

    @PutMapping("/{id}/return")
    public Result<BorrowRecord> returnDevice(@PathVariable Long id) {
        BorrowRecord record = borrowRecordService.findById(id)
                .orElseThrow(() -> new RuntimeException("记录不存在"));
        
        record.setStatus("已归还");
        record.setReturnTime(LocalDateTime.now());
        
        // 保存借用记录
        BorrowRecord savedRecord = borrowRecordService.save(record);
        
        // 更新设备状态为正常
        if (savedRecord.getDevice() != null) {
            deviceService.findById(savedRecord.getDevice().getDeviceId()).ifPresent(device -> {
                device.setStatus("正常");
                deviceService.save(device);
            });
        }
        
        return Result.success(savedRecord);
    }

    @PutMapping("/{id}/mark-overdue")
    public Result<BorrowRecord> markOverdue(@PathVariable Long id) {
        BorrowRecord record = borrowRecordService.findById(id)
                .orElseThrow(() -> new RuntimeException("记录不存在"));
        
        record.setStatus("逾期");
        
        return Result.success(borrowRecordService.save(record));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteById(@PathVariable Long id) {
        borrowRecordService.deleteById(id);
        return Result.success();
    }

    @GetMapping("/statistics")
    public Result<java.util.Map<String, Object>> getStatistics() {
        return Result.success(borrowRecordService.getStatistics());
    }
}