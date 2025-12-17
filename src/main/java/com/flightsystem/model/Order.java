package com.flightsystem.model;

import java.time.LocalDateTime;

public class Order {
    private int orderId;
    private int userId;
    private int flightId;
    private int seatId;
    private LocalDateTime orderTime;
    private String status; // CONFIRMED, CANCELLED
    
    // 新增乘客信息字段
    private String passengerName;
    private String passengerIdNumber;
    private String passengerContact;

    public Order() {
    }

    public Order(int orderId, int userId, int flightId, int seatId, LocalDateTime orderTime, String status,
                 String passengerName, String passengerIdNumber, String passengerContact) {
        this.orderId = orderId;
        this.userId = userId;
        this.flightId = flightId;
        this.seatId = seatId;
        this.orderTime = orderTime;
        this.status = status;
        this.passengerName = passengerName;
        this.passengerIdNumber = passengerIdNumber;
        this.passengerContact = passengerContact;
    }

    // Getters and Setters
    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getFlightId() {
        return flightId;
    }

    public void setFlightId(int flightId) {
        this.flightId = flightId;
    }

    public int getSeatId() {
        return seatId;
    }

    public void setSeatId(int seatId) {
        this.seatId = seatId;
    }

    public LocalDateTime getOrderTime() {
        return orderTime;
    }

    public void setOrderTime(LocalDateTime orderTime) {
        this.orderTime = orderTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // 新增乘客信息的Getter和Setter
    public String getPassengerName() {
        return passengerName;
    }

    public void setPassengerName(String passengerName) {
        this.passengerName = passengerName;
    }

    public String getPassengerIdNumber() {
        return passengerIdNumber;
    }

    public void setPassengerIdNumber(String passengerIdNumber) {
        this.passengerIdNumber = passengerIdNumber;
    }

    public String getPassengerContact() {
        return passengerContact;
    }

    public void setPassengerContact(String passengerContact) {
        this.passengerContact = passengerContact;
    }

    @Override
    public String toString() {
        return "Order{" +
                "orderId=" + orderId +
                ", userId=" + userId +
                ", flightId=" + flightId +
                ", seatId=" + seatId +
                ", orderTime=" + orderTime +
                ", status='" + status + '\'' +
                ", passengerName='" + passengerName + '\'' +
                ", passengerIdNumber='" + passengerIdNumber + '\'' +
                ", passengerContact='" + passengerContact + '\'' +
                '}';
    }
}