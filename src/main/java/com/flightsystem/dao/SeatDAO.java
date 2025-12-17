package com.flightsystem.dao;

import com.flightsystem.model.Seat;
import com.flightsystem.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SeatDAO {
    
    // 添加座位
    public boolean addSeat(Seat seat) {
        String sql = "INSERT INTO seats (flight_id, seat_number, is_booked) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, seat.getFlightId());
            stmt.setString(2, seat.getSeatNumber());
            stmt.setBoolean(3, seat.isBooked());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    seat.setSeatId(rs.getInt(1));
                    return true;
                }
            }
            return false;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 更新座位状态
    public boolean updateSeatStatus(int seatId, boolean isBooked, Connection conn) {
        String sql = "UPDATE seats SET is_booked = ? WHERE seat_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBoolean(1, isBooked);
            stmt.setInt(2, seatId);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 不带 Connection 的重载
    public boolean updateSeatStatus(int seatId, boolean isBooked) {
        try (Connection conn = DatabaseUtil.getConnection()) {
            return updateSeatStatus(seatId, isBooked, conn);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 根据ID查询座位
    public Seat findById(int seatId) {
        String sql = "SELECT * FROM seats WHERE seat_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, seatId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extractSeatFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    // 获取航班的所有座位
    public List<Seat> getSeatsForFlight(int flightId) {
        List<Seat> seats = new ArrayList<>();
        String sql = "SELECT * FROM seats WHERE flight_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, flightId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                seats.add(extractSeatFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return seats;
    }
    
    // 获取航班的可用座位
    public List<Seat> getAvailableSeatsForFlight(int flightId) {
        List<Seat> seats = new ArrayList<>();
        String sql = "SELECT * FROM seats WHERE flight_id = ? AND is_booked = false";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, flightId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                seats.add(extractSeatFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return seats;
    }
    
    // 统计航班的可用座位数
    public int countAvailableSeats(int flightId, Connection conn) {
        String sql = "SELECT COUNT(*) FROM seats WHERE flight_id = ? AND is_booked = false";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, flightId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    
    // 不带 Connection 的重载
    public int countAvailableSeats(int flightId) {
        try (Connection conn = DatabaseUtil.getConnection()) {
            return countAvailableSeats(flightId, conn);
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }
    
    // 从ResultSet中提取座位信息
    private Seat extractSeatFromResultSet(ResultSet rs) throws SQLException {
        Seat seat = new Seat();
        seat.setSeatId(rs.getInt("seat_id"));
        seat.setFlightId(rs.getInt("flight_id"));
        seat.setSeatNumber(rs.getString("seat_number"));
        seat.setBooked(rs.getBoolean("is_booked"));
        return seat;
    }
}