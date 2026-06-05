package com.lab;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Map;

@SpringBootTest
public class JdbcTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    public void testQueryTables() {
        // 查询数据库表结构
        System.out.println("=== 数据库表结构 ===");
        List<Map<String, Object>> tables = jdbcTemplate.queryForList(
            "SHOW TABLES"
        );
        for (Map<String, Object> table : tables) {
            System.out.println("表名: " + table.values().iterator().next());
        }
    }

    @Test
    public void testQueryDeviceLab() {
        // 查询设备信息
        System.out.println("=== 设备信息 ===");
        List<Map<String, Object>> devices = jdbcTemplate.queryForList("SELECT device_id, device_name, lab_id FROM device");
        for (Map<String, Object> device : devices) {
            System.out.println("设备ID: " + device.get("device_id") + ", 设备名称: " + device.get("device_name") + ", 实验室ID: " + device.get("lab_id"));
        }

        // 查询实验室信息
        System.out.println("\n=== 实验室信息 ===");
        List<Map<String, Object>> labs = jdbcTemplate.queryForList("SELECT lab_id, lab_name FROM lab");
        for (Map<String, Object> lab : labs) {
            System.out.println("实验室ID: " + lab.get("lab_id") + ", 实验室名称: " + lab.get("lab_name"));
        }

        // 查询用户信息
        System.out.println("\n=== 用户信息 ===");
        List<Map<String, Object>> users = jdbcTemplate.queryForList("SELECT user_id, username, real_name FROM user");
        for (Map<String, Object> user : users) {
            System.out.println("用户ID: " + user.get("user_id") + ", 用户名: " + user.get("username") + ", 真实姓名: " + user.get("real_name"));
        }

        // 查询实验室管理员关联
        System.out.println("\n=== 实验室管理员关联 ===");
        List<Map<String, Object>> labManagers = jdbcTemplate.queryForList("SELECT lab_id, user_id FROM lab_manager");
        for (Map<String, Object> lm : labManagers) {
            System.out.println("实验室ID: " + lm.get("lab_id") + ", 用户ID: " + lm.get("user_id"));
        }
    }
}