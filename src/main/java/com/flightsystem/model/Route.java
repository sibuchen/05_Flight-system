package com.flightsystem.model;

import java.util.List;

public class Route {
    private List<Flight> flights; // 路线中的航班列表
    private double totalCost; // 总成本（时间或价格）

    public Route(List<Flight> flights, double totalCost) {
        this.flights = flights;
        this.totalCost = totalCost;
    }

    public List<Flight> getFlights() {
        return flights;
    }

    public double getTotalCost() {
        return totalCost;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Flight flight : flights) {
            sb.append("  ").append(flight.getFlightNumber()).append(": ")
              .append(flight.getDeparture()).append(" -> ").append(flight.getDestination())
              .append("  日期: ").append(flight.getFlightDate())
              .append(" (").append(flight.getDepartureTime()).append(" - ").append(flight.getArrivalTime()).append(")\n")
              .append("    价格: ").append(flight.getPrice()).append("\n");
        }
        return sb.toString();
    }

    // 新增：格式化总用时（分钟）为X小时Y分钟
    public String getTotalDurationString() {
        int minutes = (int) totalCost;
        int hours = minutes / 60;
        int remain = minutes % 60;
        return hours + "小时" + remain + "分钟";
    }
}
