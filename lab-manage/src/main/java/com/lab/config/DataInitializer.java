package com.lab.config;

import com.lab.entity.User;
import com.lab.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private PasswordEncoder passwordEncoder;

  @Override
  public void run(String... args) throws Exception {
    // 检查并创建初始账号
    createIfNotExists("admin", "123456", "系统负责人", "负责人");
    createIfNotExists("manager", "123456", "普通管理员", "管理员");
    createIfNotExists("user", "user123", "示例学生", "用户");
  }

  private void createIfNotExists(String username, String password, String realName, String role) {
    if (!userRepository.existsByUsername(username)) {
      User user = new User();
      user.setUsername(username);
      user.setPassword(passwordEncoder.encode(password));
      user.setRealName(realName);
      user.setRole(role);
      user.setStatus(1);
      userRepository.save(user);
      System.out.println(">>> 已初始化账号: " + username + "/" + password + " (" + role + ")");
    }
  }
}
