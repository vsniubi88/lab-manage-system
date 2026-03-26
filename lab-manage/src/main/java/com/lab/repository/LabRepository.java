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
    
    @Query("SELECT l.labName as name, COUNT(d) as deviceCount FROM Lab l LEFT JOIN Device d ON l.labId = d.lab.labId GROUP BY l.labId")
    List<Map<String, Object>> findUsageStats();
}