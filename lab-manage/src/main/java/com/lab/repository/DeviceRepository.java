package com.lab.repository;

import com.lab.entity.Device;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface DeviceRepository extends JpaRepository<Device, Long>, JpaSpecificationExecutor<Device> {
  @EntityGraph(attributePaths = {"manager", "lab"})
  @Override
  Optional<Device> findById(Long id);
  
  List<Device> findByStatus(String status);

  List<Device> findByLabLabId(Long labId);

  List<Device> findByDeviceTypeTypeId(Long typeId);

  Page<Device> findByDeviceTypeTypeId(Long typeId, Pageable pageable);

  Page<Device> findByDeviceNameContaining(String deviceName, Pageable pageable);

  Page<Device> findByDeviceNameContainingAndDeviceTypeTypeId(String deviceName, Long typeId, Pageable pageable);

  long countByStatus(String status);

  long countByDeviceTypeCategory(String deviceTypeCategory);

  @Query("SELECT d.deviceName as name, COUNT(br) as count FROM Device d LEFT JOIN BorrowRecord br ON d.deviceId = br.device.deviceId GROUP BY d.deviceId ORDER BY count DESC")
  List<Map<String, Object>> findUsageRanking();

  boolean existsByDeviceCode(String deviceCode);

  boolean existsByDeviceCodeAndDeviceIdNot(String deviceCode, Long deviceId);

  @Query("UPDATE Device d SET d.deleted = true, d.updateTime = CURRENT_TIMESTAMP WHERE d.deviceId = :id")
  void softDeleteById(@Param("id") Long id);
}