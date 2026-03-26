package com.lab.controller.mini;

import com.lab.common.Result;
import com.lab.entity.DeviceType;
import com.lab.service.DeviceTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/mini/device-types")
@PreAuthorize("hasAnyAuthority('ROLE_用户', 'ROLE_USER')")
public class MiniDeviceTypeController {

    @Autowired
    private DeviceTypeService deviceTypeService;

    @GetMapping
    public Result<List<DeviceType>> findAll() {
        return Result.success(deviceTypeService.findAll());
    }
}
