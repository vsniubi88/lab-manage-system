package com.lab.service.impl;

import com.lab.entity.Lab;
import com.lab.repository.LabRepository;
import com.lab.service.LabService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LabServiceImpl implements LabService {

    @Autowired
    private LabRepository labRepository;

    @Override
    public Lab save(Lab lab) {
        return labRepository.save(lab);
    }

    @Override
    public Optional<Lab> findById(Long id) {
        return labRepository.findById(id);
    }

    @Override
    public List<Lab> findAll() {
        return labRepository.findAllWithManagers();
    }

    @Override
    public List<Lab> findAllWithManagers() {
        return labRepository.findAllWithManagers();
    }

    @Override
    public List<Lab> findByStatus(Integer status) {
        return labRepository.findByStatus(status);
    }

    @Override
    public void deleteById(Long id) {
        labRepository.deleteById(id);
    }
}