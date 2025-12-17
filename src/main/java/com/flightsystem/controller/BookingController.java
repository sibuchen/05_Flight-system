package com.flightsystem.controller;

import com.flightsystem.model.Flight;
import com.flightsystem.model.Order;
import com.flightsystem.model.Seat;
import com.flightsystem.service.BookingService;

import java.time.LocalDateTime;
import java.util.List;

public class BookingController {
    private BookingService bookingService;
    
    public BookingController() {
        this.bookingService = new BookingService();
    }

    // 查询航班
    public List<Flight> searchFlights(String departure, String destination, LocalDateTime departureTime) {
        return bookingService.searchFlights(departure, destination, departureTime);
    }

    // 获取航班可用座位
    public List<Seat> getAvailableSeats(int flightId) {
        return bookingService.getAvailableSeats(flightId);
    }
    
    // 预订座位
    public boolean bookSeat(int userId, int flightId, int seatId, String passengerName, String passengerIdNumber, String passengerContact) {
        return bookingService.bookSeat(userId, flightId, seatId, passengerName, passengerIdNumber, passengerContact);
    }
    
    // 取消预订
    public boolean cancelBooking(int orderId) {
        return bookingService.cancelBooking(orderId);
    }

    // 获取用户订单
    public List<Order> getUserOrders(int userId) {
        return bookingService.getUserOrders(userId);
    }

    // 新增：检查航班是否存在未取消的订单
    public boolean hasUncancelledOrders(int flightId) {
        return bookingService.hasUncancelledOrders(flightId);
    }

    // 新增：批量预订座位
    public boolean bookMultipleSeats(int userId, int flightId, List<Integer> seatIds) {
        return bookingService.bookMultipleSeats(userId, flightId, seatIds);
    }

    // 新增：获取航班详细信息
    public Flight getFlightDetails(int flightId) {
        return bookingService.getFlightDetails(flightId);
    }

    // 新增：检查座位可用性
    public boolean isSeatAvailable(int flightId, int seatId) {
        return bookingService.isSeatAvailable(flightId, seatId);
    }

    // 新增：获取订单详情
    public Order getOrderDetails(int orderId) {
        return bookingService.getOrderDetails(orderId);
    }

    // 新增：获取航班座位统计
    public int getAvailableSeatCount(int flightId) {
        return bookingService.getAvailableSeatCount(flightId);
    }

    // 新增：验证预订信息
    public boolean validateBookingInfo(int userId, int flightId, int seatId) {
        return bookingService.validateBookingInfo(userId, flightId, seatId);
    }

    // 新增：根据座位ID获取座位详情
    public Seat getSeatDetails(int seatId) {
        return bookingService.getSeatDetails(seatId);
    }
    
    // 获取用户所有订单和候补
    public List<Object> getUserAllOrdersAndWaitlist(int userId) {
        return bookingService.getUserAllOrdersAndWaitlist(userId);
    }
}