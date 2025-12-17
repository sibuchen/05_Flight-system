package com.flightsystem.service;

import com.flightsystem.dao.UserDAO;
import com.flightsystem.model.User;

import java.time.LocalDateTime;
import java.util.List;

public class UserService {
    private UserDAO userDAO;
    
    public UserService() {
        this.userDAO = new UserDAO();
    }
    
    // 用户注册
    public boolean register(String username, String password, String email, String phone) {
        // 检查用户名是否已被注册
        if (userDAO.findByEmail(username) != null) {
            return false;
        }
        
        // 创建新用户
        User user = new User();
        user.setEmail(username);
        user.setPassword(password);
        user.setAdmin(false); // 默认为普通用户
        user.setCreateTime(LocalDateTime.now());
        
        return userDAO.addUser(user);
    }
    
    // 用户登录
    public User login(String email, String password) {
        return userDAO.validateUser(email, password);
    }
    
    // 验证登录（包含验证码）
    public User login(String email, String password, String inputCaptcha, String correctCaptcha) {
        // 验证验证码
        if (inputCaptcha == null || !inputCaptcha.equalsIgnoreCase(correctCaptcha)) {
            return null;
        }
        
        return login(email, password);
    }
    
    // 添加用户（管理员功能）
    public boolean addUser(User user) {
        // 验证邮箱格式
        // if (!ValidationUtil.isValidEmail(user.getEmail())) {
        //     return false;
        // }
        
        return userDAO.addUser(user);
    }
    
    // 更新用户信息
    public boolean updateUser(User user) {
        return userDAO.updateUser(user);
    }
    
    // 删除用户
    public boolean deleteUser(int userId) {
        return userDAO.deleteUser(userId);
    }
    
    // 根据邮箱查找用户
    public User findByEmail(String email) {
        return userDAO.findByEmail(email);
    }
    
    // 获取所有用户
    public List<User> getAllUsers() {
        return userDAO.getAllUsers();
    }
    
    // 新增：通过userId查找email
    public String findEmailById(int userId) {
        User user = userDAO.findById(userId);
        return user != null ? user.getEmail() : "未知用户";
    }
}