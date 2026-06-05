package com.lab.service;

import com.lab.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface UserService {
    User save(User user);
    Optional<User> findById(Long id);
    Optional<User> findByUsername(String username);
    List<User> findAll();
    Page<User> findAll(Pageable pageable);
    List<User> findByRole(String role);
    void deleteById(Long id);
    boolean existsByUsername(String username);
    Page<User> findByUsernameContaining(String username, Pageable pageable);
}