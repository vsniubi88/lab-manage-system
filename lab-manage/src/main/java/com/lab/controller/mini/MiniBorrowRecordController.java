package com.lab.controller.mini;

import com.lab.common.Result;
import com.lab.entity.BorrowRecord;
import com.lab.entity.User;
import com.lab.service.BorrowRecordService;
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

import java.util.List;

@RestController
@RequestMapping("/api/mini/borrow-records")
@PreAuthorize("hasRole('USER')")
public class MiniBorrowRecordController {

    @Autowired
    private BorrowRecordService borrowRecordService;

    @Autowired
    private UserService userService;

    @GetMapping("/my")
    public Result<List<BorrowRecord>> findMyRecords() {
        Long userId = getCurrentUserId();
        return Result.success(borrowRecordService.findByUserId(userId));
    }

    @GetMapping("/my/paged")
    public Result<Page<BorrowRecord>> findMyRecordsPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = getCurrentUserId();
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "recordId"));
        return Result.success(borrowRecordService.findByUserId(userId, pageable));
    }

    @GetMapping("/my/status/{status}")
    public Result<List<BorrowRecord>> findMyRecordsByStatus(@PathVariable String status) {
        Long userId = getCurrentUserId();
        return Result.success(borrowRecordService.findByUserIdAndStatus(userId, status));
    }

    @GetMapping("/my/borrowing")
    public Result<List<BorrowRecord>> findMyBorrowing() {
        Long userId = getCurrentUserId();
        return Result.success(borrowRecordService.findByUserIdAndStatus(userId, "领用中"));
    }

    @GetMapping("/{id}")
    public Result<BorrowRecord> findById(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        BorrowRecord record = borrowRecordService.findById(id)
                .orElseThrow(() -> new RuntimeException("记录不存在"));
        
        if (!record.getUser().getUserId().equals(userId)) {
            return Result.error("无权查看此记录");
        }
        
        return Result.success(record);
    }

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        return userService.findByUsername(username)
                .map(User::getUserId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
    }
}