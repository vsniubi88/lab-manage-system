package com.lab.config;

import com.lab.entity.User;
import com.lab.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("用户不存在: " + username));

        String role = user.getRole();
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        
        // 添加数据库原始角色名作为权限
        authorities.add(new SimpleGrantedAuthority("ROLE_" + role));
        
        // 添加标准角色名作为权限映射
        if ("负责人".equals(role)) {
            authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
        } else if ("管理员".equals(role)) {
            authorities.add(new SimpleGrantedAuthority("ROLE_MANAGER"));
        } else if ("用户".equals(role)) {
            authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
        }
        
        return new org.springframework.security.core.userdetails.User(
            user.getUsername(),
            user.getPassword(),
            authorities
        );
    }
}