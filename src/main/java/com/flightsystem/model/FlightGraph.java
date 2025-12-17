package com.flightsystem.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FlightGraph {
    private Map<String, List<Flight>> adjList;
    private List<String> airports; // 存储所有机场，方便索引

    public FlightGraph(List<Flight> allFlights) {
        adjList = new HashMap<>();
        airports = new ArrayList<>();
        buildGraph(allFlights);
    }

    private void buildGraph(List<Flight> allFlights) {
        // 收集所有唯一的机场
        for (Flight flight : allFlights) {
            if (!airports.contains(flight.getDeparture())) {
                airports.add(flight.getDeparture());
            }
            if (!airports.contains(flight.getDestination())) {
                airports.add(flight.getDestination());
            }
        }

        // 构建邻接表
        for (Flight flight : allFlights) {
            adjList.computeIfAbsent(flight.getDeparture(), k -> new ArrayList<>()).add(flight);
        }
    }

    public List<Flight> getFlightsFrom(String airport) {
        return adjList.getOrDefault(airport, new ArrayList<>());
    }

    public List<String> getAirports() {
        return airports;
    }

    public int getAirportIndex(String airport) {
        return airports.indexOf(airport);
    }

    public String getAirportName(int index) {
        if (index >= 0 && index < airports.size()) {
            return airports.get(index);
        }
        return null;
    }
} 