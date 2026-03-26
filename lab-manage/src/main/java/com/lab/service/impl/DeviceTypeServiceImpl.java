package com.lab.service.impl;

import com.lab.entity.DeviceType;
import com.lab.repository.DeviceTypeRepository;
import com.lab.service.DeviceTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DeviceTypeServiceImpl implements DeviceTypeService {

    @Autowired
    private DeviceTypeRepository deviceTypeRepository;

    @Override
    public DeviceType save(DeviceType deviceType) {
        return deviceTypeRepository.save(deviceType);
    }

    @Override
    public Optional<DeviceType> findById(Long id) {
        return deviceTypeRepository.findById(id);
    }

    @Override
    public List<DeviceType> findAll() {
        return deviceTypeRepository.findAll();
    }

    @Override
    public void deleteById(Long id) {
        deviceTypeRepository.deleteById(id);
    }
}