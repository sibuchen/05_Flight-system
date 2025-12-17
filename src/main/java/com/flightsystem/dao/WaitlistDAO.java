package com.flightsystem.dao;

import com.flightsystem.model.Waitlist;
import com.flightsystem.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WaitlistDAO {
    // 添加候补
    public boolean addWaitlist(Waitlist waitlist) {
        String sql = "INSERT INTO waitlist (user_id, flight_id, passenger_name, id_card, contact, wait_time, is_success, order_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, waitlist.getUserId());
            stmt.setInt(2, waitlist.getFlightId());
            stmt.setString(3, waitlist.getPassengerName());
            stmt.setString(4, waitlist.getIdCard());
            stmt.setString(5, waitlist.getContact());
            stmt.setTimestamp(6, Timestamp.valueOf(waitlist.getWaitTime()));
            stmt.setBoolean(7, waitlist.isSuccess());
            if (waitlist.getOrderId() == null) stmt.setNull(8, java.sql.Types.INTEGER); else stmt.setInt(8, waitlist.getOrderId());
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    waitlist.setId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // 查询某航班所有候补，按时间排序
    public List<Waitlist> getWaitlistByFlightId(int flightId) {
        List<Waitlist> list = new ArrayList<>();
        String sql = "SELECT * FROM waitlist WHERE flight_id = ? ORDER BY wait_time ASC";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, flightId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(extractWaitlist(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // 删除候补
    public boolean deleteWaitlist(int id) {
        String sql = "DELETE FROM waitlist WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // 更新候补为成功预定
    public boolean updateWaitlistSuccess(int id, int orderId) {
        String sql = "UPDATE waitlist SET is_success = TRUE, order_id = ? WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, orderId);
            stmt.setInt(2, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // 根据身份证号查询候补记录
    public List<Waitlist> getWaitlistByIdCard(String idCard) {
        List<Waitlist> list = new ArrayList<>();
        String sql = "SELECT * FROM waitlist WHERE id_card = ? ORDER BY wait_time ASC";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, idCard);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(extractWaitlist(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // 根据userId查询候补记录
    public List<Waitlist> getWaitlistByUserId(int userId) {
        List<Waitlist> list = new ArrayList<>();
        String sql = "SELECT * FROM waitlist WHERE user_id = ? ORDER BY wait_time ASC";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(extractWaitlist(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // 只查未成功预定的候补
    public List<Waitlist> getPendingWaitlistByFlightId(int flightId) {
        List<Waitlist> list = new ArrayList<>();
        String sql = "SELECT * FROM waitlist WHERE flight_id = ? AND is_success = 0 AND is_valid = 1 ORDER BY wait_time ASC";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, flightId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(extractWaitlist(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // 提取候补对象
    private Waitlist extractWaitlist(ResultSet rs) throws SQLException {
        Waitlist w = new Waitlist();
        w.setId(rs.getInt("id"));
        w.setUserId(rs.getInt("user_id"));
        w.setFlightId(rs.getInt("flight_id"));
        w.setPassengerName(rs.getString("passenger_name"));
        w.setIdCard(rs.getString("id_card"));
        w.setContact(rs.getString("contact"));
        w.setWaitTime(rs.getTimestamp("wait_time").toLocalDateTime());
        w.setSuccess(rs.getBoolean("is_success"));
        int oid = rs.getInt("order_id");
        w.setOrderId(rs.wasNull() ? null : oid);
        w.setValid(rs.getBoolean("is_valid"));
        return w;
    }

    public boolean cancelWaitlist(int id) {
        String sql = "UPDATE waitlist SET is_valid = FALSE WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
} 