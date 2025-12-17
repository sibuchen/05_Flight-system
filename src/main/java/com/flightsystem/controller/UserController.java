package com.flightsystem.controller;

import com.flightsystem.model.User;
import com.flightsystem.service.UserService;
import java.util.List;

public class UserController {
    private UserService userService;
    
    public UserController() {
        this.userService = new UserService();
    }
    
    // 用户注册
    public boolean register(String username, String password, String email, String phone) {
        return userService.register(username, password, email, phone);
    }
    
    // 用户登录
    public User login(String email, String password) {
        return userService.login(email, password);
    }
    
    // 带验证码的用户登录
    public User login(String email, String password, String inputCaptcha, String correctCaptcha) {
        return userService.login(email, password, inputCaptcha, correctCaptcha);
    }
    
    // 更新用户信息
    public boolean updateUser(User user) {
        return userService.updateUser(user);
    }
    
    // 删除用户
    public boolean deleteUser(int userId) {
        return userService.deleteUser(userId);
    }
    
    // 根据邮箱查找用户
    public User findByEmail(String email) {
        return userService.findByEmail(email);
    }
    
    // 获取所有用户
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }
}