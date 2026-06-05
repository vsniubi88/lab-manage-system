package com.lab.service;

import com.lab.entity.Lab;
import java.util.List;
import java.util.Optional;

public interface LabService {
    Lab save(Lab lab);
    Optional<Lab> findById(Long id);
    List<Lab> findAll();
    List<Lab> findAllWithManagers();
    List<Lab> findByStatus(Integer status);
    void deleteById(Long id);
}