package com.lab.service;

import com.lab.entity.DeviceType;
import java.util.List;
import java.util.Optional;

public interface DeviceTypeService {
    DeviceType save(DeviceType deviceType);
    Optional<DeviceType> findById(Long id);
    List<DeviceType> findAll();
    void deleteById(Long id);
}