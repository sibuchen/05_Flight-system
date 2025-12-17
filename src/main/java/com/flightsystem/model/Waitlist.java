package com.flightsystem.model;

import java.time.LocalDateTime;

public class Waitlist {
    private int id;
    private int flightId;
    private String passengerName;
    private String idCard;
    private String contact;
    private LocalDateTime waitTime;
    private boolean isSuccess;
    private Integer orderId;
    private int userId;
    private boolean isValid = true;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getFlightId() { return flightId; }
    public void setFlightId(int flightId) { this.flightId = flightId; }

    public String getPassengerName() { return passengerName; }
    public void setPassengerName(String passengerName) { this.passengerName = passengerName; }

    public String getIdCard() { return idCard; }
    public void setIdCard(String idCard) { this.idCard = idCard; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public LocalDateTime getWaitTime() { return waitTime; }
    public void setWaitTime(LocalDateTime waitTime) { this.waitTime = waitTime; }

    public boolean isSuccess() { return isSuccess; }
    public void setSuccess(boolean isSuccess) { this.isSuccess = isSuccess; }

    public Integer getOrderId() { return orderId; }
    public void setOrderId(Integer orderId) { this.orderId = orderId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public boolean isValid() { return isValid; }
    public void setValid(boolean isValid) { this.isValid = isValid; }
} 