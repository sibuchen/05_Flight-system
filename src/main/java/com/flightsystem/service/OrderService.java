package com.flightsystem.service;

import com.flightsystem.dao.FlightDAO;
import com.flightsystem.dao.OrderDAO;
import com.flightsystem.dao.SeatDAO;
import com.flightsystem.model.Order;

import java.time.LocalDateTime;
import java.util.List;

public class OrderService {
    private OrderDAO orderDAO;
    private SeatDAO seatDAO;
    private FlightDAO flightDAO;
    
    public OrderService() {
        this.orderDAO = new OrderDAO();
        this.seatDAO = new SeatDAO();
        this.flightDAO = new FlightDAO();
    }
    
    // 创建订单
    public boolean createOrder(int userId, int flightId, int seatId) {
        // 检查座位是否已被预订
        if (orderDAO.isSeatBooked(flightId, seatId)) {
            return false;
        }
        
        // 创建订单
        Order order = new Order();
        order.setUserId(userId);
        order.setFlightId(flightId);
        order.setSeatId(seatId);
        order.setOrderTime(LocalDateTime.now());
        order.setStatus("CONFIRMED");
        
        boolean orderCreated = orderDAO.addOrder(order);
        
        if (orderCreated) {
            // 更新座位状态
            seatDAO.updateSeatStatus(seatId, true);
            
            // 更新航班可用座位数
            int availableSeats = seatDAO.countAvailableSeats(flightId);
            flightDAO.updateAvailableSeats(flightId, availableSeats);
            
            return true;
        }
        
        return false;
    }
    
    // 取消订单
    public boolean cancelOrder(int orderId) {
        Order order = orderDAO.findById(orderId);
        if (order == null || !"CONFIRMED".equals(order.getStatus())) {
            return false;
        }
        
        boolean statusUpdated = orderDAO.updateOrderStatus(orderId, "CANCELLED");
        
        if (statusUpdated) {
            // 更新座位状态
            seatDAO.updateSeatStatus(order.getSeatId(), false);
            
            // 更新航班可用座位数
            int availableSeats = seatDAO.countAvailableSeats(order.getFlightId());
            flightDAO.updateAvailableSeats(order.getFlightId(), availableSeats);
            
            return true;
        }
        
        return false;
    }

    // 获取用户的所有订单
    public List<Order> getOrdersByUserId(int userId) {
        return orderDAO.getOrdersByUserId(userId);
    }

    // 获取订单详情
    public Order getOrderById(int orderId) {
        return orderDAO.findById(orderId);
    }

    // 获取航班的所有订单
    public List<Order> getOrdersByFlightId(int flightId) {
        return orderDAO.getOrdersByFlightId(flightId);
    }
}