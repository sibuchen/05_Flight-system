package com.flightsystem.view;

import com.flightsystem.controller.FlightController;
import com.flightsystem.model.Flight;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class FlightManagePanel extends JPanel {
    private FlightController flightController;
    private JTable flightTable;
    private DefaultTableModel tableModel;
    private JButton addButton, editButton, deleteButton, refreshButton;

    public FlightManagePanel(FlightController flightController) {
        this.flightController = flightController;
        setLayout(new BorderLayout());
        initComponents();
        loadFlights();
    }

    private void initComponents() {
        String[] columns = {"航班号", "出发地", "目的地", "出发时间", "到达时间", "价格"};
        tableModel = new DefaultTableModel(columns, 0);
        flightTable = new JTable(tableModel);
        add(new JScrollPane(flightTable), BorderLayout.CENTER);
        JPanel buttonPanel = new JPanel();
        addButton = new JButton("添加航班");
        editButton = new JButton("编辑航班");
        deleteButton = new JButton("删除航班");
        refreshButton = new JButton("刷新");
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        add(buttonPanel, BorderLayout.SOUTH);
        refreshButton.addActionListener(e -> loadFlights());
        // 其他按钮事件可根据需要补充
    }

    private void loadFlights() {
        List<Flight> flights = flightController.getAllFlights();
        tableModel.setRowCount(0);
        for (Flight f : flights) {
            tableModel.addRow(new Object[]{f.getFlightNumber(), f.getDeparture(), f.getDestination(), f.getDepartureTime(), f.getArrivalTime(), f.getPrice()});
        }
    }
}