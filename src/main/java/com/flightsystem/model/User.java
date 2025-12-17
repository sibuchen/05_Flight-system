package com.flightsystem.model;

import java.time.LocalDateTime;

public class User {
    private int userId;
    private String email;
    private String password;
    private boolean isAdmin;
    private LocalDateTime createTime;

    public User() {
    }

    public User(int userId, String email, String password, boolean isAdmin, LocalDateTime createTime) {
        this.userId = userId;
        this.email = email;
        this.password = password;
        this.isAdmin = isAdmin;
        this.createTime = createTime;
    }

    // Getters and Setters
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isAdmin() {
        return isAdmin;
    }

    public void setAdmin(boolean admin) {
        isAdmin = admin;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", email='" + email + '\'' +
                ", isAdmin=" + isAdmin +
                ", createTime=" + createTime +
                '}';
    }

    // 添加 getUsername 方法 - 使用 email 作为用户名
    public String getUsername() {
        return email;
    }
    
    // 添加 getRole 方法
    public String getRole() {
        return isAdmin ? "admin" : "user";
    }
    
    // 添加 getId 方法
    public int getId() {
        return userId;
    }
}