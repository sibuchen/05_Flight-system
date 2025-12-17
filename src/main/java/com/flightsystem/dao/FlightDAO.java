package com.flightsystem.dao;

import com.flightsystem.model.Flight;
import com.flightsystem.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class FlightDAO {
    
    // 添加新航班
    public boolean addFlight(Flight flight) {
        String sql = "INSERT INTO flights (flight_number, departure, destination, flight_date, " +
                     "departure_time, arrival_time, aircraft_type, price, available_seats) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, flight.getFlightNumber());
            stmt.setString(2, flight.getDeparture());
            stmt.setString(3, flight.getDestination());
            stmt.setDate(4, Date.valueOf(flight.getFlightDate()));
            stmt.setTime(5, Time.valueOf(flight.getDepartureTime()));
            stmt.setTime(6, Time.valueOf(flight.getArrivalTime()));
            stmt.setString(7, flight.getAircraftType());
            stmt.setDouble(8, flight.getPrice());
            stmt.setInt(9, flight.getAvailableSeats());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // 获取生成的航班ID
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    int flightId = rs.getInt(1);
                    flight.setFlightId(flightId);
                    
                    // 为新航班创建座位
                    createSeatsForFlight(flightId, flight.getAvailableSeats());
                    return true;
                }
            }
            return false;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 为航班创建座位
    private void createSeatsForFlight(int flightId, int seatCount) {
        String sql = "INSERT INTO seats (flight_id, seat_number, is_booked) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            conn.setAutoCommit(false);
            
            for (int i = 1; i <= seatCount; i++) {
                // 生成座位号，例如：A1, A2, ..., B1, B2, ...
                String seatNumber = generateSeatNumber(i);
                
                stmt.setInt(1, flightId);
                stmt.setString(2, seatNumber);
                stmt.setBoolean(3, false); // 初始状态为未预订
                stmt.addBatch();
                
                if (i % 100 == 0) {
                    stmt.executeBatch();
                    stmt.clearBatch();
                }
            }
            
            stmt.executeBatch();
            conn.commit();
            conn.setAutoCommit(true);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    // 生成座位号
    private String generateSeatNumber(int seatIndex) {
        // 每排6个座位，从A到F
        char row = (char) ('A' + (seatIndex - 1) / 6);
        int col = (seatIndex - 1) % 6 + 1;
        return row + String.valueOf(col);
    }
    
    // 更新航班信息
    public boolean updateFlight(Flight flight) {
        String sql = "UPDATE flights SET flight_number = ?, departure = ?, destination = ?, " +
                     "flight_date = ?, departure_time = ?, arrival_time = ?, aircraft_type = ?, " +
                     "price = ?, available_seats = ? WHERE flight_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, flight.getFlightNumber());
            stmt.setString(2, flight.getDeparture());
            stmt.setString(3, flight.getDestination());
            stmt.setDate(4, Date.valueOf(flight.getFlightDate()));
            stmt.setTime(5, Time.valueOf(flight.getDepartureTime()));
            stmt.setTime(6, Time.valueOf(flight.getArrivalTime()));
            stmt.setString(7, flight.getAircraftType());
            stmt.setDouble(8, flight.getPrice());
            stmt.setInt(9, flight.getAvailableSeats());
            stmt.setInt(10, flight.getFlightId());
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 删除航班
    public boolean deleteFlight(int flightId) {
        // 开始事务，删除航班及其座位
        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            conn.setAutoCommit(false);
            
            // 删除座位
            String deleteSeatsSql = "DELETE FROM seats WHERE flight_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(deleteSeatsSql)) {
                stmt.setInt(1, flightId);
                stmt.executeUpdate();
            }
            
            // 删除航班
            String deleteFlightSql = "DELETE FROM flights WHERE flight_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(deleteFlightSql)) {
                stmt.setInt(1, flightId);
                int rowsAffected = stmt.executeUpdate();
                
                if (rowsAffected > 0) {
                    conn.commit();
                    return true;
                } else {
                    conn.rollback();
                    return false;
                }
            }
        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    
    // 根据ID查询航班
    public Flight findById(int flightId) {
        String sql = "SELECT * FROM flights WHERE flight_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, flightId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Flight flight = new Flight();
                flight.setFlightId(rs.getInt("flight_id"));
                flight.setFlightNumber(rs.getString("flight_number"));
                flight.setDeparture(rs.getString("departure"));
                flight.setDestination(rs.getString("destination"));
                flight.setFlightDate(rs.getDate("flight_date").toLocalDate());
                flight.setDepartureTime(rs.getTime("departure_time").toLocalTime());
                flight.setArrivalTime(rs.getTime("arrival_time").toLocalTime());
                flight.setAircraftType(rs.getString("aircraft_type"));
                flight.setPrice(rs.getDouble("price"));
                flight.setAvailableSeats(rs.getInt("available_seats"));
                return flight;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    // 根据航班号查询航班
    public Flight findByFlightNumber(String flightNumber) {
        String sql = "SELECT * FROM flights WHERE flight_number = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, flightNumber);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Flight flight = new Flight();
                flight.setFlightId(rs.getInt("flight_id"));
                flight.setFlightNumber(rs.getString("flight_number"));
                flight.setDeparture(rs.getString("departure"));
                flight.setDestination(rs.getString("destination"));
                flight.setFlightDate(rs.getDate("flight_date").toLocalDate());
                flight.setDepartureTime(rs.getTime("departure_time").toLocalTime());
                flight.setArrivalTime(rs.getTime("arrival_time").toLocalTime());
                flight.setAircraftType(rs.getString("aircraft_type"));
                flight.setPrice(rs.getDouble("price"));
                flight.setAvailableSeats(rs.getInt("available_seats"));
                return flight;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    // 获取所有航班
    public List<Flight> getAllFlights() {
        List<Flight> flights = new ArrayList<>();
        String sql = "SELECT * FROM flights";
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Flight flight = new Flight();
                flight.setFlightId(rs.getInt("flight_id"));
                flight.setFlightNumber(rs.getString("flight_number"));
                flight.setDeparture(rs.getString("departure"));
                flight.setDestination(rs.getString("destination"));
                flight.setFlightDate(rs.getDate("flight_date").toLocalDate());
                flight.setDepartureTime(rs.getTime("departure_time").toLocalTime());
                flight.setArrivalTime(rs.getTime("arrival_time").toLocalTime());
                flight.setAircraftType(rs.getString("aircraft_type"));
                flight.setPrice(rs.getDouble("price"));
                flight.setAvailableSeats(rs.getInt("available_seats"));
                flights.add(flight);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return flights;
    }
    
    // 搜索航班
    public List<Flight> searchFlights(Map<String, Object> criteria) {
        List<Flight> flights = new ArrayList<>();
        
        StringBuilder sqlBuilder = new StringBuilder("SELECT * FROM flights WHERE 1=1");
        List<Object> params = new ArrayList<>();
        
        if (criteria.containsKey("departure")) {
            sqlBuilder.append(" AND departure = ?");
            params.add(criteria.get("departure"));
        }
        
        if (criteria.containsKey("destination")) {
            sqlBuilder.append(" AND destination = ?");
            params.add(criteria.get("destination"));
        }
        
        if (criteria.containsKey("flightDate")) {
            sqlBuilder.append(" AND flight_date = ?");
            params.add(criteria.get("flightDate"));
        }
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlBuilder.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Flight flight = new Flight();
                flight.setFlightId(rs.getInt("flight_id"));
                flight.setFlightNumber(rs.getString("flight_number"));
                flight.setDeparture(rs.getString("departure"));
                flight.setDestination(rs.getString("destination"));
                flight.setFlightDate(rs.getDate("flight_date").toLocalDate());
                flight.setDepartureTime(rs.getTime("departure_time").toLocalTime());
                flight.setArrivalTime(rs.getTime("arrival_time").toLocalTime());
                flight.setAircraftType(rs.getString("aircraft_type"));
                flight.setPrice(rs.getDouble("price"));
                flight.setAvailableSeats(rs.getInt("available_seats"));
                flights.add(flight);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return flights;
    }
    
    // 更新航班可用座位数
    public boolean updateAvailableSeats(int flightId, int availableSeats, Connection conn) {
        String sql = "UPDATE flights SET available_seats = ? WHERE flight_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, availableSeats);
            stmt.setInt(2, flightId);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateAvailableSeats(int flightId, int availableSeats) {
        try (Connection conn = DatabaseUtil.getConnection()) {
            return updateAvailableSeats(flightId, availableSeats, conn);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}