package com.flightsystem;

import com.flightsystem.model.User;
import com.flightsystem.service.UserService;
import com.flightsystem.view.LoginFrame;

import javax.swing.*;
import java.time.LocalDateTime;

public class FlightSystemApp {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // 初始化管理员账户
        initAdminAccount();
        
        // 启动应用程序
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LoginFrame().setVisible(true);
            }
        });
    }
    
    // 在应用程序启动时初始化管理员账户
    private static void initAdminAccount() {
        UserService userService = new UserService();
        User admin = userService.findByEmail("006@qq.com");
        if (admin == null) {
            User newAdmin = new User();
            newAdmin.setEmail("006@qq.com");
            newAdmin.setPassword("006");
            newAdmin.setAdmin(true);
            newAdmin.setCreateTime(LocalDateTime.now());
            userService.addUser(newAdmin);
            System.out.println("管理员账户已初始化");
        }
    }
}