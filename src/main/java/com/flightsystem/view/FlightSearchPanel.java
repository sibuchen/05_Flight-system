package com.flightsystem.view;

import com.flightsystem.controller.FlightController;
import com.flightsystem.model.Flight;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.List;

public class FlightSearchPanel extends JPanel {
    private FlightController flightController;
    private JTextField departureField;
    private JTextField destinationField;
    private JTextField dateField;
    private JButton searchButton;
    private JTable resultTable;
    private DefaultTableModel tableModel;

    public FlightSearchPanel(FlightController flightController) {
        this.flightController = flightController;
        setLayout(new BorderLayout());
        initComponents();
    }

    private void initComponents() {
        JPanel searchPanel = new JPanel(new FlowLayout());
        searchPanel.add(new JLabel("出发地:"));
        departureField = new JTextField(8);
        searchPanel.add(departureField);
        searchPanel.add(new JLabel("目的地:"));
        destinationField = new JTextField(8);
        searchPanel.add(destinationField);
        searchPanel.add(new JLabel("出发日期(yyyy-MM-dd):"));
        dateField = new JTextField(10);
        searchPanel.add(dateField);
        searchButton = new JButton("查询");
        searchPanel.add(searchButton);
        add(searchPanel, BorderLayout.NORTH);
        String[] columns = {"航班号", "出发地", "目的地", "出发时间", "到达时间", "价格", "日期"};
        tableModel = new DefaultTableModel(columns, 0);
        resultTable = new JTable(tableModel);
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        resultTable.setRowSorter(sorter);
        add(new JScrollPane(resultTable), BorderLayout.CENTER);
        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchFlights();
            }
        });
    }

    private void searchFlights() {
        String departure = departureField.getText().trim();
        String destination = destinationField.getText().trim();
        String dateStr = dateField.getText().trim();
        LocalDate date = null;
    
        if (!dateStr.isEmpty()) { // 只有填写了日期才校验格式
            try {
                date = LocalDate.parse(dateStr);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "日期格式错误，应为yyyy-MM-dd");
                return;
            }
        }
        // 这里date可以为null，表示不按日期筛选
        List<Flight> flights = flightController.searchFlights(departure, destination, date);
        tableModel.setRowCount(0);
        for (Flight f : flights) {
            tableModel.addRow(new Object[]{f.getFlightNumber(), f.getDeparture(), f.getDestination(), f.getDepartureTime(), f.getArrivalTime(), f.getPrice(), f.getFlightDate()});
        }
    }
}