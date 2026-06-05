package com.lab.service;

import com.lab.entity.Device;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface DeviceService {
  Device save(Device device);

  Optional<Device> findById(Long id);

  List<Device> findAll();

  Page<Device> findAll(Pageable pageable);

  Page<Device> search(String deviceName, Long typeId, String status, Pageable pageable);

  Page<Device> search(String deviceName, Long typeId, Pageable pageable);

  List<Device> findByStatus(String status);

  List<Device> findByLabId(Long labId);

  List<Device> findByTypeId(Long typeId);

  List<Device> search(String deviceName, String model, String status, Long labId, Long typeId);

  List<Device> searchByKeyword(String keyword);

  void deleteById(Long id);

  void deleteRelatedRecords(Long deviceId);

  List<Map<String, Object>> findUsageRanking();

  List<Device> findByDeviceTypeCategory(String deviceTypeCategory);

  Page<Device> searchWithTypeCategory(String deviceName, Long typeId, String status, String deviceTypeCategory, Long labId, Pageable pageable);

  boolean isFixedDevice(Long deviceId);

  boolean isConsumableDevice(Long deviceId);

  boolean isStateDevice(Long deviceId);

  boolean isInstrumentDevice(Long deviceId);

  void reduceStock(Long deviceId, int quantity);

  void increaseStock(Long deviceId, int quantity);

  boolean existsByDeviceCode(String deviceCode);

  boolean existsByDeviceCodeAndDeviceIdNot(String deviceCode, Long deviceId);
}