package com.lab.repository;

import com.lab.entity.Lab;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface LabRepository extends JpaRepository<Lab, Long> {
    List<Lab> findByStatus(Integer status);
    
    @Query("SELECT l FROM Lab l LEFT JOIN FETCH l.managers")
    List<Lab> findAllWithManagers();
    
    @Query("SELECT l.labName as name, COUNT(d) as deviceCount, SUM(CASE WHEN d.status = '正常' THEN 1 ELSE 0 END) as normalCount FROM Lab l LEFT JOIN Device d ON l.labId = d.lab.labId GROUP BY l.labId")
    List<Map<String, Object>> findUsageStats();
}