package com.flightsystem.controller;

import com.flightsystem.model.Flight;
import com.flightsystem.model.Seat;
import com.flightsystem.service.FlightService;

import java.time.LocalDate;
import java.util.List;

public class FlightController {
    private FlightService flightService;
    
    public FlightController() {
        this.flightService = new FlightService();
    }
    
    // 添加航班
    public boolean addFlight(Flight flight) {
        return flightService.addFlight(flight);
    }
    
    // 更新航班信息
    public boolean updateFlight(Flight flight) {
        return flightService.updateFlight(flight);
    }
    
    // 删除航班
    public boolean deleteFlight(int flightId) {
        return flightService.deleteFlight(flightId);
    }
    
    // 根据ID查询航班
    public Flight findById(int flightId) {
        return flightService.findById(flightId);
    }
    
    // 根据航班号查询航班
    public Flight findByFlightNumber(String flightNumber) {
        return flightService.findByFlightNumber(flightNumber);
    }
    
    // 获取所有航班
    public List<Flight> getAllFlights() {
        return flightService.getAllFlights();
    }
    
    // 搜索航班
    public List<Flight> searchFlights(String departure, String destination, LocalDate flightDate) {
        return flightService.searchFlights(departure, destination, flightDate);
    }

    // 获取航班的所有座位
    public List<Seat> getSeatsForFlight(int flightId) {
        return flightService.getSeatsForFlight(flightId);
    }

    // 获取航班的可用座位
    public List<Seat> getAvailableSeatsForFlight(int flightId) {
        return flightService.getAvailableSeatsForFlight(flightId);
    }
}