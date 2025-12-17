package com.flightsystem.dao;

import com.flightsystem.model.Order;
import com.flightsystem.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {
    
    // 添加订单
    public boolean addOrder(Order order, Connection conn) throws SQLException {
        String sql = "INSERT INTO orders (user_id, flight_id, seat_id, order_time, status, passenger_name, passenger_id_number, passenger_contact) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        boolean closeConn = false;
        if (conn == null) {
            conn = DatabaseUtil.getConnection();
            closeConn = true;
        }
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, order.getUserId());
            stmt.setInt(2, order.getFlightId());
            stmt.setInt(3, order.getSeatId());
            stmt.setTimestamp(4, Timestamp.valueOf(order.getOrderTime()));
            stmt.setString(5, order.getStatus());
            stmt.setString(6, order.getPassengerName());
            stmt.setString(7, order.getPassengerIdNumber());
            stmt.setString(8, order.getPassengerContact());
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    order.setOrderId(rs.getInt(1));
                    return true;
                }
            }
            return false;
        } finally {
            if (closeConn && conn != null) conn.close();
        }
    }
    
    // 保留原有方法
    public boolean addOrder(Order order) {
        try {
            return addOrder(order, null);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 更新订单状态
    public boolean updateOrderStatus(int orderId, String status) {
        System.out.println("尝试更新订单状态: orderId=" + orderId + ", status=" + status);
        String sql = "UPDATE orders SET status = ? WHERE order_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setInt(2, orderId);
            
            int rowsAffected = stmt.executeUpdate();
            System.out.println("更新订单状态结果: rowsAffected=" + rowsAffected);
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace(); // 确保打印异常堆栈
            return false;
        }
    }
    
    // 更新订单状态 (带 Connection 参数)
    public boolean updateOrderStatus(int orderId, String status, Connection conn) throws SQLException {
        System.out.println("尝试更新订单状态 (带 Connection): orderId=" + orderId + ", status=" + status);
        String sql = "UPDATE orders SET status = ? WHERE order_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, orderId);

            int rowsAffected = stmt.executeUpdate();
            System.out.println("更新订单状态结果 (带 Connection): rowsAffected=" + rowsAffected);
            return rowsAffected > 0;
        }
    }
    
    // 根据ID查询订单
    public Order findById(int orderId) {
        String sql = "SELECT * FROM orders WHERE order_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, orderId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extractOrderFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    // 获取用户的所有订单
    public List<Order> getOrdersByUserId(int userId) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE user_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                orders.add(extractOrderFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }
    
    // 获取航班的所有订单
    public List<Order> getOrdersByFlightId(int flightId) {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT * FROM orders WHERE flight_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, flightId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                orders.add(extractOrderFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orders;
    }
    
    // 新增：统计航班未取消的订单数
    public int countUncancelledOrdersByFlightId(int flightId) {
        String sql = "SELECT COUNT(*) FROM orders WHERE flight_id = ? AND status != 'CANCELLED'";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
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
    
    // 检查座位是否已被预订
    public boolean isSeatBooked(int flightId, int seatId, Connection conn) throws SQLException {
        String sql = "SELECT COUNT(*) FROM orders WHERE flight_id = ? AND seat_id = ? AND status = 'CONFIRMED'";
        boolean closeConn = false;
        
        if (conn == null) {
            conn = DatabaseUtil.getConnection();
            closeConn = true;
        }
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, flightId);
            stmt.setInt(2, seatId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                int count = rs.getInt(1);
                System.out.println("isSeatBooked: flightId=" + flightId + ", seatId=" + seatId + ", count=" + count);
                return count > 0;
            }
            return false;
        } finally {
            if (closeConn && conn != null) {
                conn.close();
            }
        }
    }
    
    // 保留原方法以兼容现有代码
    public boolean isSeatBooked(int flightId, int seatId) {
        try {
            return isSeatBooked(flightId, seatId, null);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 从ResultSet中提取订单信息
    private Order extractOrderFromResultSet(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setOrderId(rs.getInt("order_id"));
        order.setUserId(rs.getInt("user_id"));
        order.setFlightId(rs.getInt("flight_id"));
        order.setSeatId(rs.getInt("seat_id"));
        order.setOrderTime(rs.getTimestamp("order_time").toLocalDateTime());
        order.setStatus(rs.getString("status"));
        order.setPassengerName(rs.getString("passenger_name")); // 提取乘客姓名
        order.setPassengerIdNumber(rs.getString("passenger_id_number")); // 提取身份证号
        order.setPassengerContact(rs.getString("passenger_contact")); // 提取联系方式
        return order;
    }

    public int getLastInsertId(Connection conn) throws SQLException {
        String sql = "SELECT LAST_INSERT_ID()";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return -1;
    }
}