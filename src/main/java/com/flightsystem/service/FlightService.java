package com.flightsystem.service;

import com.flightsystem.dao.FlightDAO;
import com.flightsystem.dao.SeatDAO;
import com.flightsystem.model.Flight;
import com.flightsystem.model.Seat;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FlightService {
    private FlightDAO flightDAO;
    private SeatDAO seatDAO;
    private BookingService bookingService = new BookingService();
    
    public FlightService() {
        this.flightDAO = new FlightDAO();
        this.seatDAO = new SeatDAO();
    }
    
    // 添加航班
    public boolean addFlight(Flight flight) {
        return flightDAO.addFlight(flight);
    }
    
    // 更新航班信息
    public boolean updateFlight(Flight flight) {
        return flightDAO.updateFlight(flight);
    }
    
    // 删除航班
    public boolean deleteFlight(int flightId) {
        if (bookingService.hasUncancelledOrders(flightId)) {
            return false;
        }
        return flightDAO.deleteFlight(flightId);
    }
    
    // 根据ID查询航班
    public Flight findById(int flightId) {
        return flightDAO.findById(flightId);
    }
    
    // 根据航班号查询航班
    public Flight findByFlightNumber(String flightNumber) {
        return flightDAO.findByFlightNumber(flightNumber);
    }
    
    // 获取所有航班
    public List<Flight> getAllFlights() {
        return flightDAO.getAllFlights();
    }
    
    // 搜索航班
    public List<Flight> searchFlights(String departure, String destination, LocalDate flightDate) {
        Map<String, Object> criteria = new HashMap<>();
        if (departure != null && !departure.isEmpty()) {
            criteria.put("departure", departure);
        }
        if (destination != null && !destination.isEmpty()) {
            criteria.put("destination", destination);
        }
        if (flightDate != null) {
            criteria.put("flightDate", java.sql.Date.valueOf(flightDate));
        }
        
        return flightDAO.searchFlights(criteria);
    }
    
    // 获取航班的所有座位
    public List<Seat> getSeatsForFlight(int flightId) {
        return seatDAO.getSeatsForFlight(flightId);
    }
    
    // 获取航班的可用座位
    public List<Seat> getAvailableSeatsForFlight(int flightId) {
        return seatDAO.getAvailableSeatsForFlight(flightId);
    }
    
    // 更新航班可用座位数
    public boolean updateAvailableSeats(int flightId) {
        int availableSeats = seatDAO.countAvailableSeats(flightId);
        return flightDAO.updateAvailableSeats(flightId, availableSeats);
    }
}