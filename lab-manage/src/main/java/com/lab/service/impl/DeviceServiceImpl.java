package com.lab.service.impl;

import com.lab.entity.BorrowRecord;
import com.lab.entity.Device;
import com.lab.entity.Repair;
import com.lab.entity.Apply;
import com.lab.entity.User;
import com.lab.repository.ApplyRepository;
import com.lab.repository.BorrowRecordRepository;
import com.lab.repository.DeviceRepository;
import com.lab.repository.RepairRepository;
import com.lab.service.DeviceService;
import jakarta.persistence.criteria.Predicate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DeviceServiceImpl implements DeviceService {

  @Autowired
  private DeviceRepository deviceRepository;
  
  @Autowired
  private ApplyRepository applyRepository;
  
  @Autowired
  private BorrowRecordRepository borrowRecordRepository;
  
  @Autowired
  private RepairRepository repairRepository;

  @Override
  public Device save(Device device) {
    // 验证设备管理员是否是实验室管理员中的某一个
    if (device.getLab() != null && device.getManager() != null) {
      List<User> labManagers = device.getLab().getManagers();
      if (labManagers != null) {
        boolean isLabManager = labManagers.stream()
            .anyMatch(manager -> manager.getUserId().equals(device.getManager().getUserId()));
        if (!isLabManager) {
          throw new RuntimeException("设备管理员必须是实验室管理员中的某一个");
        }
      }
    }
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
  @Transactional
  public void deleteById(Long id) {
    deviceRepository.softDeleteById(id);
    softDeleteRelatedRecords(id);
  }

  @Override
  @Transactional
  public void deleteRelatedRecords(Long deviceId) {
    softDeleteRelatedRecords(deviceId);
  }

  private void softDeleteRelatedRecords(Long deviceId) {
    List<BorrowRecord> borrowRecords = borrowRecordRepository.findByDeviceDeviceId(deviceId);
    borrowRecords.forEach(record -> {
      record.setDeleted(true);
      borrowRecordRepository.save(record);
    });

    List<Apply> applies = applyRepository.findByDeviceDeviceId(deviceId);
    applies.forEach(apply -> {
      apply.setDeleted(true);
      applyRepository.save(apply);
    });

    List<Repair> repairs = repairRepository.findByDeviceDeviceId(deviceId);
    repairs.forEach(repair -> {
      repair.setDeleted(true);
      repairRepository.save(repair);
    });
  }

  @Override
  public List<Map<String, Object>> findUsageRanking() {
    return new ArrayList<>();
  }

  @Override
  public List<Device> findByDeviceTypeCategory(String deviceTypeCategory) {
    return deviceRepository.findAll().stream()
        .filter(d -> d.getDeviceTypeCategory() != null && d.getDeviceTypeCategory().equals(deviceTypeCategory))
        .collect(Collectors.toList());
  }

  @Override
  public Page<Device> searchWithTypeCategory(String deviceName, Long typeId, String status, String deviceTypeCategory, Long labId, Pageable pageable) {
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
      if (deviceTypeCategory != null && !deviceTypeCategory.isEmpty()) {
        predicates.add(criteriaBuilder.equal(root.get("deviceTypeCategory"), deviceTypeCategory));
      }
      if (labId != null) {
        predicates.add(criteriaBuilder.equal(root.get("lab").get("labId"), labId));
      }
      return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
    };
    return deviceRepository.findAll(spec, pageable);
  }

  @Override
  public boolean isFixedDevice(Long deviceId) {
    Optional<Device> device = deviceRepository.findById(deviceId);
    return device.map(d -> "fixed".equals(d.getDeviceTypeCategory())).orElse(false);
  }

  @Override
  public boolean isConsumableDevice(Long deviceId) {
    Optional<Device> device = deviceRepository.findById(deviceId);
    return device.map(d -> "consumables".equals(d.getDeviceTypeCategory())).orElse(false);
  }

  @Override
  public boolean isStateDevice(Long deviceId) {
    Optional<Device> device = deviceRepository.findById(deviceId);
    return device.map(d -> "state".equals(d.getDeviceTypeCategory())).orElse(false);
  }

  @Override
  public boolean isInstrumentDevice(Long deviceId) {
    Optional<Device> device = deviceRepository.findById(deviceId);
    return device.map(d -> "instrument".equals(d.getDeviceTypeCategory())).orElse(false);
  }

  @Override
  public void reduceStock(Long deviceId, int quantity) {
    Optional<Device> deviceOptional = deviceRepository.findById(deviceId);
    if (deviceOptional.isPresent()) {
      Device device = deviceOptional.get();
      if (device.getStock() != null && device.getStock() >= quantity) {
        device.setStock(device.getStock() - quantity);
        deviceRepository.save(device);
      } else {
        throw new RuntimeException("库存不足");
      }
    } else {
      throw new RuntimeException("设备不存在");
    }
  }

  @Override
  public void increaseStock(Long deviceId, int quantity) {
    Optional<Device> deviceOptional = deviceRepository.findById(deviceId);
    if (deviceOptional.isPresent()) {
      Device device = deviceOptional.get();
      device.setStock(device.getStock() != null ? device.getStock() + quantity : quantity);
      deviceRepository.save(device);
    } else {
      throw new RuntimeException("设备不存在");
    }
  }

  @Override
  public boolean existsByDeviceCode(String deviceCode) {
    return deviceRepository.existsByDeviceCode(deviceCode);
  }

  @Override
  public boolean existsByDeviceCodeAndDeviceIdNot(String deviceCode, Long deviceId) {
    return deviceRepository.existsByDeviceCodeAndDeviceIdNot(deviceCode, deviceId);
  }
}