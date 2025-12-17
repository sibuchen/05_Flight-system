package com.flightsystem.controller;

import com.flightsystem.model.Order;
import com.flightsystem.service.OrderService;

import java.util.List;

public class OrderController {
    private OrderService orderService;
    
    public OrderController() {
        this.orderService = new OrderService();
    }
    
    // 创建订单
    public boolean createOrder(int userId, int flightId, int seatId) {
        return orderService.createOrder(userId, flightId, seatId);
    }
    
    // 取消订单
    public boolean cancelOrder(int orderId) {
        return orderService.cancelOrder(orderId);
    }
    
    // 获取用户的所有订单
    public List<Order> getOrdersByUserId(int userId) {
        return orderService.getOrdersByUserId(userId);
    }
    
    // 获取订单详情
    public Order getOrderById(int orderId) {
        return orderService.getOrderById(orderId);
    }
    
    // 获取航班的所有订单
    public List<Order> getOrdersByFlightId(int flightId) {
        return orderService.getOrdersByFlightId(flightId);
    }
}