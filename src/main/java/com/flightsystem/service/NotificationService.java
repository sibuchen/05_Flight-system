package com.flightsystem.service;

import com.flightsystem.dao.NotificationDAO;
import com.flightsystem.model.Notification;

import java.time.LocalDateTime;
import java.util.List;

public class NotificationService {
    private static final NotificationDAO dao = new NotificationDAO();

    // 推送消息
    public static void addMessage(int userId, String email, String msg) {
        Notification n = new Notification();
        n.setUserId(userId);
        n.setEmail(email);
        n.setContent(msg);
        n.setCreateTime(LocalDateTime.now());
        dao.addNotification(n);
    }

    // 获取某用户消息
    public static List<Notification> getMessagesByUserId(int userId) {
        return dao.getNotificationsByUserId(userId);
    }

    // 管理员获取所有流水
    public static List<Notification> getAllMessages() {
        return dao.getAllNotifications();
    }
} 