package com.flightsystem.model;

public class Seat {
    private int seatId;
    private int flightId;
    private String seatNumber;
    private boolean isBooked;

    public Seat() {
    }

    public Seat(int seatId, int flightId, String seatNumber, boolean isBooked) {
        this.seatId = seatId;
        this.flightId = flightId;
        this.seatNumber = seatNumber;
        this.isBooked = isBooked;
    }

    // Getters and Setters
    // 添加 getId 方法
    public int getId() {
        return seatId;
    }
    
    // 添加 getStatus 方法
    public String getStatus() {
        return isBooked ? "已预订" : "可预订";
    }

    public void setSeatId(int seatId) {
        this.seatId = seatId;
    }

    public int getFlightId() {
        return flightId;
    }

    public void setFlightId(int flightId) {
        this.flightId = flightId;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }

    public boolean isBooked() {
        return isBooked;
    }

    public void setBooked(boolean booked) {
        isBooked = booked;
    }

    @Override
    public String toString() {
        return "Seat{" +
                "seatId=" + seatId +
                ", flightId=" + flightId +
                ", seatNumber='" + seatNumber + '\'' +
                ", isBooked=" + isBooked +
                '}';
    }
}