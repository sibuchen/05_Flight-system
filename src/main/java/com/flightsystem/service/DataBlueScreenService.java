package com.flightsystem.service;

import com.flightsystem.util.DatabaseUtil;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class DataBlueScreenService {
    public static class CityStat {
        public String city;
        public double score;
        public double hotness;
    }

    public List<CityStat> getCityStats(LocalDateTime start, LocalDateTime end) {
        Set<String> allCities = new HashSet<>();
        // 1. 获取所有城市
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery("SELECT departure AS city FROM flights UNION SELECT destination AS city FROM flights");
            while (rs.next()) allCities.add(rs.getString("city"));
        } catch (SQLException e) { e.printStackTrace(); }

        // 2. 统计分数
        Map<String, Double> scoreMap = new HashMap<>();
        for (String city : allCities) scoreMap.put(city, 0.0);

        String sql = "SELECT o.order_time, o.status, f.departure, f.destination FROM orders o JOIN flights f ON o.flight_id = f.flight_id WHERE o.status = 'CONFIRMED' AND o.order_time BETWEEN ? AND ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setTimestamp(1, Timestamp.valueOf(start));
            stmt.setTimestamp(2, Timestamp.valueOf(end));
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String dep = rs.getString("departure");
                String dest = rs.getString("destination");
                scoreMap.put(dep, scoreMap.get(dep) + 0.5);
                scoreMap.put(dest, scoreMap.get(dest) + 1.0);
            }
        } catch (SQLException e) { e.printStackTrace(); }

        // 3. 计算热门程度
        double maxScore = scoreMap.values().stream().max(Double::compareTo).orElse(1.0);
        List<CityStat> result = new ArrayList<>();
        for (String city : allCities) {
            double score = scoreMap.get(city);
            double hot = maxScore > 0 ? Math.round(10000.0 * score / maxScore) / 100.0 : 0.0;
            CityStat stat = new CityStat();
            stat.city = city;
            stat.score = score;
            stat.hotness = hot;
            result.add(stat);
        }
        // 4. 按分数降序排序
        result.sort((a, b) -> Double.compare(b.score, a.score));
        return result;
    }
} 