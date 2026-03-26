package com.lab.controller.admin;

import com.lab.common.Result;
import com.lab.entity.Lab;
import com.lab.service.LabService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/labs")
@PreAuthorize("hasAnyAuthority('ROLE_负责人', 'ROLE_管理员', 'ROLE_ADMIN', 'ROLE_MANAGER')")
public class AdminLabController {

    @Autowired
    private LabService labService;

    @GetMapping
    public Result<List<Lab>> findAll() {
        return Result.success(labService.findAll());
    }

    @GetMapping("/{id}")
    public Result<Lab> findById(@PathVariable Long id) {
        return labService.findById(id)
                .map(Result::success)
                .orElse(Result.error("实验室不存在"));
    }

    @GetMapping("/status/{status}")
    public Result<List<Lab>> findByStatus(@PathVariable Integer status) {
        return Result.success(labService.findByStatus(status));
    }

    @PostMapping
    public Result<Lab> save(@RequestBody Lab lab) {
        return Result.success(labService.save(lab));
    }

    @PutMapping("/{id}")
    public Result<Lab> update(@PathVariable Long id, @RequestBody Lab lab) {
        lab.setLabId(id);
        return Result.success(labService.save(lab));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteById(@PathVariable Long id) {
        labService.deleteById(id);
        return Result.success();
    }
}
