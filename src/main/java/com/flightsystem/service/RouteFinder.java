package com.flightsystem.service;

import com.flightsystem.model.Flight;
import com.flightsystem.model.FlightGraph;
import com.flightsystem.model.Route;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.*;

public class RouteFinder {

    private static final long MIN_TRANSIT_TIME_MINUTES = 60; // 至少1小时中转时间
    private static final long MAX_TRANSIT_TIME_MINUTES = 180; // 最多3小时中转时间

    public static List<Route> findRoutes(FlightGraph graph, String origin, String destination, String goal, LocalDate startDate, LocalDate endDate) {
        List<Route> recommendedRoutes = new ArrayList<>();
        
        // 使用DFS查找所有可能的路线
        List<Flight> currentRouteFlights = new ArrayList<>();
        Set<String> visitedAirports = new HashSet<>(); // 用于避免循环
        
        // 修正对findRoutesDFS的调用，使其参数与签名匹配
        findRoutesDFS(graph, origin, origin, destination, goal, currentRouteFlights, visitedAirports, recommendedRoutes);
        
        // 根据推荐目标对路线进行排序
        if ("最快路线".equals(goal)) {
            recommendedRoutes.sort(Comparator.comparingDouble(Route::getTotalCost)); // 按总时间升序
        } else if ("最便宜路线".equals(goal)) {
            recommendedRoutes.sort(Comparator.comparingDouble(Route::getTotalCost)); // 按总价格升序
        }

        return recommendedRoutes;
    }

    // 递归实现的DFS查找路线方法
    private static void findRoutesDFS(FlightGraph graph, String origin, String currentAirport, String destination, String goal,
                                      List<Flight> currentRouteFlights, Set<String> visitedAirports,
                                      List<Route> recommendedRoutes) {

        visitedAirports.add(currentAirport); // 标记当前机场已访问

        // 如果到达目的地，构建路线并添加到结果列表
        if (currentAirport.equals(destination)) {
            // 找到一条完整路线，构建Route对象并添加到结果列表
            // 需要创建一个新的列表来存储当前路线的航班，避免后续修改影响已找到的路线
            List<Flight> foundRouteFlights = new ArrayList<>(currentRouteFlights);
            double totalCost = calculateRouteCost(foundRouteFlights, goal); // 计算路线总成本
            recommendedRoutes.add(new Route(foundRouteFlights, totalCost));
            visitedAirports.remove(currentAirport); // 回溯时移除标记
            return;
        }

        // 遍历当前机场出发的航班
        List<Flight> outgoingFlights = graph.getFlightsFrom(currentAirport);
        for (Flight flight : outgoingFlights) {
            String nextAirport = flight.getDestination();

            // 检查中转条件（如果不是第一个航班）
            boolean canConnectToNext = true; // 假设第一个航班可以出发
            if (!currentRouteFlights.isEmpty()) {
                Flight lastFlightInRoute = currentRouteFlights.get(currentRouteFlights.size() - 1);
                canConnectToNext = canConnect(lastFlightInRoute, flight); // 检查中转是否满足时间限制
            }

            // 如果可以连接，且下一个机场未访问（避免循环），则继续DFS
            // 注意：为了找到多次中转，visitedAirports的逻辑需要调整，或者限制最大中转次数
            // 简单版本：如果下一个机场不是起点，且可以连接，继续搜索
            if (canConnectToNext && !nextAirport.equals(origin)) {
                currentRouteFlights.add(flight); // 将当前航班添加到路线中
                findRoutesDFS(graph, origin, nextAirport, destination, goal, currentRouteFlights, visitedAirports, recommendedRoutes);
                currentRouteFlights.remove(currentRouteFlights.size() - 1); // 回溯：移除当前航班
            }
        }

        visitedAirports.remove(currentAirport); // 回溯时移除标记
    }

    // 检查两个航班是否可以衔接（满足中转时间限制）
    private static boolean canConnect(Flight flight1, Flight flight2) {
        // 检查日期和时间衔接
        LocalDateTime arrival1 = LocalDateTime.of(flight1.getFlightDate(), flight1.getArrivalTime());
        LocalDateTime departure2 = LocalDateTime.of(flight2.getFlightDate(), flight2.getDepartureTime());

        // 后一个航班出发时间必须晚于或等于前一个航班到达时间
         if (departure2.isBefore(arrival1)) {
             return false;
         }

        Duration transitDuration = Duration.between(arrival1, departure2);
        long transitMinutes = transitDuration.toMinutes();

        // 检查中转时间是否在1小时到3小时之间
        return transitMinutes >= MIN_TRANSIT_TIME_MINUTES && transitMinutes <= MAX_TRANSIT_TIME_MINUTES;
    }

    // 计算路线的总成本
    private static double calculateRouteCost(List<Flight> routeFlights, String goal) {
        double totalCost = 0;
        if (routeFlights.isEmpty()) {
            return totalCost;
        }

        if ("最快路线".equals(goal)) {
            // 用首航班出发LocalDateTime和末航班到达LocalDateTime的差值作为总用时
            Flight first = routeFlights.get(0);
            Flight last = routeFlights.get(routeFlights.size() - 1);
            java.time.LocalDateTime start = java.time.LocalDateTime.of(first.getFlightDate(), first.getDepartureTime());
            java.time.LocalDateTime end = java.time.LocalDateTime.of(last.getFlightDate(), last.getArrivalTime());
            java.time.Duration duration = java.time.Duration.between(start, end);
            totalCost = duration.toMinutes();
        } else if ("最便宜路线".equals(goal)) {
            // 最便宜路线成本 = 所有航班价格总和
            for (Flight flight : routeFlights) {
                totalCost += flight.getPrice();
            }
        }
        return totalCost;
    }

    // RouteFinder不再需要Node内部类和buildRoute方法（逻辑已融入）
    // private static class Node { ... }
    // private static Route buildRoute(Map<String, Flight> edgeTo, String origin, String destination) { ... }
} 