package com.flightsystem.view;

import com.flightsystem.controller.FlightController;
import com.flightsystem.model.Flight;
import com.flightsystem.model.FlightGraph;
import com.flightsystem.model.Route;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class SmartRecommendationPanel extends JPanel {
    private FlightController flightController; // 可能需要FlightController来获取航班数据

    private JTextField originField;
    private JTextField destinationField;
    private JComboBox<String> goalComboBox;
    private JButton searchButton;
    private JTextArea resultArea;
    private JTextField startDateField; // 新增：起始日期
    private JTextField endDateField;   // 新增：终止日期

    public SmartRecommendationPanel(FlightController flightController) {
        this.flightController = flightController;
        setLayout(new BorderLayout());
        initComponents();
    }

    private void initComponents() {
        // 输入面板
        JPanel inputPanel = new JPanel(new FlowLayout());
        inputPanel.add(new JLabel("出发地:"));
        originField = new JTextField(10);
        inputPanel.add(originField);
        inputPanel.add(new JLabel("目的地:"));
        destinationField = new JTextField(10);
        inputPanel.add(destinationField);

        // 新增：起始日期和终止日期输入框
        inputPanel.add(new JLabel("起始日期:"));
        startDateField = new JTextField(10);
        startDateField.setToolTipText("格式: yyyy-MM-dd");
        inputPanel.add(startDateField);
        inputPanel.add(new JLabel("终止日期:"));
        endDateField = new JTextField(10);
        endDateField.setToolTipText("格式: yyyy-MM-dd");
        inputPanel.add(endDateField);

        // 目标选择
        inputPanel.add(new JLabel("推荐目标:"));
        String[] goals = {"最快路线", "最便宜路线"};
        goalComboBox = new JComboBox<>(goals);
        inputPanel.add(goalComboBox);

        searchButton = new JButton("智能推荐");
        inputPanel.add(searchButton);

        add(inputPanel, BorderLayout.NORTH);

        // 结果显示区域
        resultArea = new JTextArea();
        resultArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(resultArea);
        add(scrollPane, BorderLayout.CENTER);

        // 添加搜索按钮事件
        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performRecommendation();
            }
        });
    }

    private void performRecommendation() {
        String origin = originField.getText().trim();
        String destination = destinationField.getText().trim();
        String goal = (String) goalComboBox.getSelectedItem();
        String startDateStr = startDateField.getText().trim();
        String endDateStr = endDateField.getText().trim();

        if (origin.isEmpty() || destination.isEmpty() || startDateStr.isEmpty() || endDateStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入出发地、目的地和日期范围");
            return;
        }

        java.time.LocalDate startDate, endDate;
        try {
            startDate = java.time.LocalDate.parse(startDateStr);
            endDate = java.time.LocalDate.parse(endDateStr);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "日期格式错误，请使用yyyy-MM-dd");
            return;
        }
        if (endDate.isBefore(startDate)) {
            JOptionPane.showMessageDialog(this, "终止日期不能早于起始日期");
            return;
        }

        resultArea.setText("正在查找从 " + origin + " 到 " + destination + " 的" + goal + "...\n");

        // 传递日期参数
        List<Route> recommendedRoutes = findRoutes(origin, destination, goal, startDate, endDate);
        displayRoutes(recommendedRoutes, goal);
    }

    // 实现查找路线的方法，增加日期参数
    private List<Route> findRoutes(String origin, String destination, String goal, java.time.LocalDate startDate, java.time.LocalDate endDate) {
        // 获取所有航班数据
        List<Flight> allFlights = flightController.getAllFlights();
        // 先筛选出在日期范围内的航班
        List<Flight> filteredFlights = new java.util.ArrayList<>();
        for (Flight flight : allFlights) {
            if (!flight.getFlightDate().isBefore(startDate) && !flight.getFlightDate().isAfter(endDate)) {
                filteredFlights.add(flight);
            }
        }
        // 构建图
        FlightGraph graph = new FlightGraph(filteredFlights);
        // 运行推荐算法
        List<Route> routes = com.flightsystem.service.RouteFinder.findRoutes(graph, origin, destination, goal, startDate, endDate);
        return routes;
    }

    // 修改显示方法，传递goal参数
    private void displayRoutes(List<Route> routes, String goal) {
        resultArea.setText(""); // 清空之前的结果
        if (routes.isEmpty()) {
            resultArea.append("未找到符合条件的路线。请检查出发地、目的地和日期范围是否正确。");
            return;
        }
        resultArea.append("找到以下推荐路线:\n");
        for (int i = 0; i < routes.size(); i++) {
            Route route = routes.get(i);
            resultArea.append("\n路线 " + (i + 1) + ":\n");
            // 格式化并显示路线详情，包括中转信息
            if ("最快路线".equals(goal)) {
                resultArea.append("总用时: " + route.getTotalDurationString() + "\n");
            } else {
                resultArea.append("总成本: " + route.getTotalCost() + "\n");
            }
            resultArea.append(route.toString());
        }
    }
}
