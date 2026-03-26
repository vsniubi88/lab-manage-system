package com.lab.service.impl;

import com.lab.entity.Device;
import com.lab.repository.DeviceRepository;
import com.lab.service.DeviceService;
import jakarta.persistence.criteria.Predicate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DeviceServiceImpl implements DeviceService {

  @Autowired
  private DeviceRepository deviceRepository;

  @Override
  public Device save(Device device) {
    return deviceRepository.save(device);
  }

  @Override
  public Optional<Device> findById(Long id) {
    return deviceRepository.findById(id);
  }

  @Override
  public List<Device> findAll() {
    return deviceRepository.findAll();
  }

  @Override
  public Page<Device> findAll(Pageable pageable) {
    return deviceRepository.findAll(pageable);
  }

  @Override
  public Page<Device> search(String deviceName, Long typeId, String status, Pageable pageable) {
    Specification<Device> spec = (root, query, criteriaBuilder) -> {
      List<Predicate> predicates = new ArrayList<>();
      if (deviceName != null && !deviceName.isEmpty()) {
        predicates.add(criteriaBuilder.like(root.get("deviceName"), "%" + deviceName + "%"));
      }
      if (typeId != null) {
        predicates.add(criteriaBuilder.equal(root.get("deviceType").get("typeId"), typeId));
      }
      if (status != null && !status.isEmpty()) {
        predicates.add(criteriaBuilder.equal(root.get("status"), status));
      }
      return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
    };
    return deviceRepository.findAll(spec, pageable);
  }

  @Override
  public Page<Device> search(String deviceName, Long typeId, Pageable pageable) {
    if ((deviceName == null || deviceName.isEmpty()) && typeId == null) {
      return deviceRepository.findAll(pageable);
    }
    if (typeId != null && (deviceName != null && !deviceName.isEmpty())) {
      return deviceRepository.findByDeviceNameContainingAndDeviceTypeTypeId(deviceName, typeId, pageable);
    } else if (typeId != null) {
      return deviceRepository.findByDeviceTypeTypeId(typeId, pageable);
    } else {
      return deviceRepository.findByDeviceNameContaining(deviceName, pageable);
    }
  }

  @Override
  public List<Device> findByStatus(String status) {
    return deviceRepository.findByStatus(status);
  }

  @Override
  public List<Device> findByLabId(Long labId) {
    return deviceRepository.findByLabLabId(labId);
  }

  @Override
  public List<Device> findByTypeId(Long typeId) {
    return deviceRepository.findByDeviceTypeTypeId(typeId);
  }

  @Override
  public List<Device> search(String deviceName, String model, String status, Long labId, Long typeId) {
    List<Device> devices = deviceRepository.findAll();
    return devices.stream()
        .filter(d -> deviceName == null || d.getDeviceName().contains(deviceName))
        .filter(d -> model == null || (d.getModel() != null && d.getModel().contains(model)))
        .filter(d -> status == null || d.getStatus().equals(status))
        .filter(d -> labId == null || (d.getLab() != null && d.getLab().getLabId().equals(labId)))
        .filter(d -> typeId == null || (d.getDeviceType() != null && d.getDeviceType().getTypeId().equals(typeId)))
        .collect(Collectors.toList());
  }

  @Override
  public List<Device> searchByKeyword(String keyword) {
    List<Device> devices = deviceRepository.findAll();
    return devices.stream()
        .filter(d -> d.getDeviceName().contains(keyword) ||
            (d.getModel() != null && d.getModel().contains(keyword)))
        .collect(Collectors.toList());
  }

  @Override
  public void deleteById(Long id) {
    deviceRepository.deleteById(id);
  }

  @Override
  public List<Map<String, Object>> findUsageRanking() {
    return new ArrayList<>();
  }
}