package com.flightsystem.view;

import com.flightsystem.controller.FlightController;
import com.flightsystem.controller.UserController;
import com.flightsystem.model.Flight;
import com.flightsystem.model.User;
import com.flightsystem.controller.BookingController;
import com.flightsystem.model.Notification;
import com.flightsystem.service.NotificationService;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class AdminFrame extends JFrame {
    private User currentUser;
    private FlightController flightController;
    private UserController userController;
    private BookingController bookingController;

    
    private JTabbedPane tabbedPane;
    private JPanel flightManagePanel;
    private JPanel userManagePanel;
    private JPanel orderLogPanel;
    private JPanel dataBlueScreenPanel;
    
    public AdminFrame(User user) {
        this.currentUser = user;
        this.flightController = new FlightController();
        this.userController = new UserController();
        this.bookingController = new BookingController();

        setTitle("航班系统 - 管理员界面");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        initComponents();

        // 添加Tab切换监听，切换到订单流水时自动刷新内容
        tabbedPane.addChangeListener(e -> {
            int idx = tabbedPane.getSelectedIndex();
            String title = tabbedPane.getTitleAt(idx);
            if ("订单流水".equals(title)) {
                refreshOrderLogPanel();
            }
        });
    }
    
    private void initComponents() {
        tabbedPane = new JTabbedPane();
        
        // 航班管理面板
        flightManagePanel = createFlightManagePanel();
        tabbedPane.addTab("航班管理", flightManagePanel);
        
        // 用户管理面板
        userManagePanel = createUserManagePanel();
        tabbedPane.addTab("用户管理", userManagePanel);
        
        // 订单流水面板
        orderLogPanel = createOrderLogPanel();
        tabbedPane.addTab("订单流水", orderLogPanel);
        
        // 数据蓝屏面板
        dataBlueScreenPanel = createDataBlueScreenPanel();
        tabbedPane.addTab("数据蓝屏", dataBlueScreenPanel);
        
        add(tabbedPane);

        // 退出按钮面板
        JPanel logoutPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton logoutButton = new JButton("退出管理员账号");
        logoutPanel.add(logoutButton);

        add(logoutPanel, BorderLayout.SOUTH); // 将退出面板添加到南部

        // 添加退出按钮事件
        logoutButton.addActionListener(e -> logout());
    }
    
    private JPanel createFlightManagePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // 航班列表
        List<Flight> flights = flightController.getAllFlights();
        String[] columnNames = {"航班ID", "航班号", "出发地", "目的地", "日期", "出发时间", "到达时间", "机型", "价格", "可用座位"};
        Object[][] data = new Object[flights.size()][10];
        
        for (int i = 0; i < flights.size(); i++) {
            Flight flight = flights.get(i);
            data[i][0] = flight.getFlightId();
            data[i][1] = flight.getFlightNumber();
            data[i][2] = flight.getDeparture();
            data[i][3] = flight.getDestination();
            data[i][4] = flight.getFlightDate();
            data[i][5] = flight.getDepartureTime();
            data[i][6] = flight.getArrivalTime();
            data[i][7] = flight.getAircraftType();
            data[i][8] = flight.getPrice();
            data[i][9] = flight.getAvailableSeats();
        }
        
        JTable flightTable = new JTable(data, columnNames);
        JScrollPane scrollPane = new JScrollPane(flightTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // 查询面板
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("航班号:"));
        JTextField searchField = new JTextField(15);
        searchPanel.add(searchField);
        JButton searchButton = new JButton("查询航班");
        searchPanel.add(searchButton);

        panel.add(searchPanel, BorderLayout.NORTH); // 将查询面板添加到北部

        // 按钮面板
        JPanel buttonPanel = new JPanel();
        JButton addButton = new JButton("添加航班");
        JButton editButton = new JButton("编辑航班");
        JButton deleteButton = new JButton("删除航班");
        
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        
        // 添加刷新按钮
        JButton refreshButton = new JButton("刷新航班");
        buttonPanel.add(refreshButton);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        // 添加航班按钮事件
        addButton.addActionListener(e -> showAddFlightDialog());
        
        // 编辑航班按钮事件
        editButton.addActionListener(e -> {
            int selectedRow = flightTable.getSelectedRow();
            if (selectedRow >= 0) {
                int flightId = (int) flightTable.getValueAt(selectedRow, 0);
                Flight flight = flightController.findById(flightId);
                if (flight != null) {
                    showEditFlightDialog(flight);
                }
            } else {
                JOptionPane.showMessageDialog(this, "请选择要编辑的航班", "提示", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        // 删除航班按钮事件
        deleteButton.addActionListener(e -> {
            int selectedRow = flightTable.getSelectedRow();
            if (selectedRow >= 0) {
                int flightId = (int) flightTable.getValueAt(selectedRow, 0);
                int confirm = JOptionPane.showConfirmDialog(this, "确定要删除该航班吗？", "确认", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    boolean success = flightController.deleteFlight(flightId);
                    if (success) {
                        JOptionPane.showMessageDialog(this, "航班删除成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                        refreshFlightTable();
                    } else {
                        JOptionPane.showMessageDialog(this, "航班删除失败，可能存在相关订单", "错误", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "请选择要删除的航班", "提示", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        // 添加刷新按钮事件
        refreshButton.addActionListener(e -> refreshFlightTable());

        // 添加查询按钮事件
        searchButton.addActionListener(e -> searchFlights(searchField.getText().trim()));
        
        return panel;
    }
    
    // 刷新航班表格
    private void refreshFlightTable() {
        List<Flight> flights = flightController.getAllFlights();
        updateFlightTable(flights);
    }

    // 根据查询条件更新航班表格
    private void searchFlights(String query) {
        // 这里可以根据query调用不同的搜索方法，例如按航班号或出发地/目的地
        // 暂时简单实现：如果query为空，显示所有航班，否则按航班号搜索
        List<Flight> flights;
        if (query == null || query.isEmpty()) {
            flights = flightController.getAllFlights();
        } else {
            // 可以在FlightController或Service中添加更灵活的搜索方法
            // 这里假设findByFlightNumber可以作为简单查询
            Flight flight = flightController.findByFlightNumber(query);
            flights = new java.util.ArrayList<>();
            if (flight != null) {
                flights.add(flight);
            }
        }
        updateFlightTable(flights);
    }

    // 更新航班表格数据
    private void updateFlightTable(List<Flight> flights) {
        String[] columnNames = {"航班ID", "航班号", "出发地", "目的地", "日期", "出发时间", "到达时间", "机型", "价格", "可用座位"};
        Object[][] data = new Object[flights.size()][10];

        for (int i = 0; i < flights.size(); i++) {
            Flight flight = flights.get(i);
            data[i][0] = flight.getFlightId();
            data[i][1] = flight.getFlightNumber();
            data[i][2] = flight.getDeparture();
            data[i][3] = flight.getDestination();
            data[i][4] = flight.getFlightDate();
            data[i][5] = flight.getDepartureTime();
            data[i][6] = flight.getArrivalTime();
            data[i][7] = flight.getAircraftType();
            data[i][8] = flight.getPrice();
            data[i][9] = flight.getAvailableSeats();
        }

        // 重新创建表格模型并设置给表格
        javax.swing.table.DefaultTableModel newModel = new javax.swing.table.DefaultTableModel(data, columnNames);
        JTable currentTable = findFlightTable(flightManagePanel); // 找到当前的航班表格
        if (currentTable != null) {
            currentTable.setModel(newModel);
        }
    }

    // 辅助方法：查找面板中的JTable
    private JTable findFlightTable(Container container) {
        for (Component comp : container.getComponents()) {
            if (comp instanceof JScrollPane) {
                JScrollPane scrollPane = (JScrollPane) comp;
                Component viewPortView = scrollPane.getViewport().getView();
                if (viewPortView instanceof JTable) {
                    return (JTable) viewPortView;
                }
            } else if (comp instanceof Container) {
                JTable foundTable = findFlightTable((Container) comp);
                if (foundTable != null) {
                    return foundTable;
                }
            }
        }
        return null;
    }

    private JPanel createUserManagePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // 用户列表
        List<User> users = userController.getAllUsers();
        String[] columnNames = {"用户ID", "邮箱", "是否管理员", "创建时间"};
        Object[][] data = new Object[users.size()][4];
        
        for (int i = 0; i < users.size(); i++) {
            User user = users.get(i);
            data[i][0] = user.getUserId();
            data[i][1] = user.getEmail();
            data[i][2] = user.isAdmin() ? "是" : "否";
            data[i][3] = user.getCreateTime();
        }
        
        JTable userTable = new JTable(data, columnNames);
        JScrollPane scrollPane = new JScrollPane(userTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createOrderLogPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // 订单流水列表
        JTextArea logArea = new JTextArea();
        logArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(logArea);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        for (Notification n : NotificationService.getAllMessages()) {
            String oneLine = "用户:" + n.getEmail() + " | " + n.getContent().replaceAll("\n", " ").replaceAll(" +", " ");
            logArea.append(oneLine + "\n");
        }
        
        return panel;
    }
    
    private JPanel createDataBlueScreenPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("起始日期(yyyy-MM-dd):"));
        JTextField startField = new JTextField(10);
        topPanel.add(startField);
        topPanel.add(new JLabel("结束日期(yyyy-MM-dd):"));
        JTextField endField = new JTextField(10);
        topPanel.add(endField);
        JButton statBtn = new JButton("统计");
        topPanel.add(statBtn);
        panel.add(topPanel, BorderLayout.NORTH);
        String[] columns = {"城市", "总得分", "热门程度"};
        Object[][] data = {};
        javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(data, columns);
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        statBtn.addActionListener(e -> {
            String startStr = startField.getText().trim();
            String endStr = endField.getText().trim();
            java.time.LocalDateTime start, end;
            try {
                start = java.time.LocalDate.parse(startStr).atStartOfDay();
                end = java.time.LocalDate.parse(endStr).atTime(23,59,59);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(panel, "日期格式错误！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            java.util.List<com.flightsystem.service.DataBlueScreenService.CityStat> stats = new com.flightsystem.service.DataBlueScreenService().getCityStats(start, end);
            model.setRowCount(0);
            for (com.flightsystem.service.DataBlueScreenService.CityStat stat : stats) {
                model.addRow(new Object[]{stat.city, stat.score, stat.hotness});
            }
        });
        return panel;
    }
    
    private void showAddFlightDialog() {
        JDialog dialog = new JDialog(this, "添加航班", true);
        dialog.setSize(400, 400);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridLayout(10, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        panel.add(new JLabel("航班号:"));
        JTextField flightNumberField = new JTextField();
        panel.add(flightNumberField);
        
        panel.add(new JLabel("出发地:"));
        JTextField departureField = new JTextField();
        panel.add(departureField);
        
        panel.add(new JLabel("目的地:"));
        JTextField destinationField = new JTextField();
        panel.add(destinationField);
        
        panel.add(new JLabel("日期 (yyyy-MM-dd):"));
        JTextField dateField = new JTextField();
        panel.add(dateField);
        
        panel.add(new JLabel("出发时间 (HH:mm):"));
        JTextField departureTimeField = new JTextField();
        panel.add(departureTimeField);
        
        panel.add(new JLabel("到达时间 (HH:mm):"));
        JTextField arrivalTimeField = new JTextField();
        panel.add(arrivalTimeField);
        
        panel.add(new JLabel("机型:"));
        JTextField aircraftTypeField = new JTextField();
        panel.add(aircraftTypeField);
        
        panel.add(new JLabel("价格:"));
        JTextField priceField = new JTextField();
        panel.add(priceField);
        
        panel.add(new JLabel("座位数:"));
        JTextField seatsField = new JTextField();
        panel.add(seatsField);
        
        JButton saveButton = new JButton("保存");
        JButton cancelButton = new JButton("取消");
        
        panel.add(saveButton);
        panel.add(cancelButton);
        
        dialog.add(panel);
        
        saveButton.addActionListener(e -> {
            try {
                String flightNumber = flightNumberField.getText();
                String departure = departureField.getText();
                String destination = destinationField.getText();
                LocalDate flightDate = LocalDate.parse(dateField.getText());
                LocalTime departureTime = LocalTime.parse(departureTimeField.getText());
                LocalTime arrivalTime = LocalTime.parse(arrivalTimeField.getText());
                String aircraftType = aircraftTypeField.getText();
                double price = Double.parseDouble(priceField.getText());
                int seats = Integer.parseInt(seatsField.getText());
                
                Flight flight = new Flight();
                flight.setFlightNumber(flightNumber);
                flight.setDeparture(departure);
                flight.setDestination(destination);
                flight.setFlightDate(flightDate);
                flight.setDepartureTime(departureTime);
                flight.setArrivalTime(arrivalTime);
                flight.setAircraftType(aircraftType);
                flight.setPrice(price);
                flight.setAvailableSeats(seats);
                
                boolean success = flightController.addFlight(flight);
                
                if (success) {
                    JOptionPane.showMessageDialog(dialog, "航班添加成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    refreshFlightTable();
                } else {
                    JOptionPane.showMessageDialog(dialog, "航班添加失败", "错误", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "输入格式错误: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        dialog.setVisible(true);
    }
    
    private void showEditFlightDialog(Flight flight) {
        JDialog dialog = new JDialog(this, "编辑航班", true);
        dialog.setSize(400, 400);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new GridLayout(10, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        panel.add(new JLabel("航班号:"));
        JTextField flightNumberField = new JTextField(flight.getFlightNumber());
        panel.add(flightNumberField);
        
        panel.add(new JLabel("出发地:"));
        JTextField departureField = new JTextField(flight.getDeparture());
        panel.add(departureField);
        
        panel.add(new JLabel("目的地:"));
        JTextField destinationField = new JTextField(flight.getDestination());
        panel.add(destinationField);
        
        panel.add(new JLabel("日期 (yyyy-MM-dd):"));
        JTextField dateField = new JTextField(flight.getFlightDate().toString());
        panel.add(dateField);
        
        panel.add(new JLabel("出发时间 (HH:mm):"));
        JTextField departureTimeField = new JTextField(flight.getDepartureTime().toString());
        panel.add(departureTimeField);
        
        panel.add(new JLabel("到达时间 (HH:mm):"));
        JTextField arrivalTimeField = new JTextField(flight.getArrivalTime().toString());
        panel.add(arrivalTimeField);
        
        panel.add(new JLabel("机型:"));
        JTextField aircraftTypeField = new JTextField(flight.getAircraftType());
        panel.add(aircraftTypeField);
        
        panel.add(new JLabel("价格:"));
        JTextField priceField = new JTextField(String.valueOf(flight.getPrice()));
        panel.add(priceField);
        
        panel.add(new JLabel("座位数:"));
        JTextField seatsField = new JTextField(String.valueOf(flight.getAvailableSeats()));
        panel.add(seatsField);
        
        JButton saveButton = new JButton("保存");
        JButton cancelButton = new JButton("取消");
        
        panel.add(saveButton);
        panel.add(cancelButton);
        
        dialog.add(panel);
        
        saveButton.addActionListener(e -> {
            try {
                String flightNumber = flightNumberField.getText();
                String departure = departureField.getText();
                String destination = destinationField.getText();
                LocalDate flightDate = LocalDate.parse(dateField.getText());
                LocalTime departureTime = LocalTime.parse(departureTimeField.getText());
                LocalTime arrivalTime = LocalTime.parse(arrivalTimeField.getText());
                String aircraftType = aircraftTypeField.getText();
                double price = Double.parseDouble(priceField.getText());
                int seats = Integer.parseInt(seatsField.getText());
                
                // 修改变量名，避免重复定义
                Flight updatedFlight = new Flight();
                updatedFlight.setFlightId(flight.getFlightId()); // 设置航班ID
                updatedFlight.setFlightNumber(flightNumber);
                updatedFlight.setDeparture(departure);
                updatedFlight.setDestination(destination);
                updatedFlight.setFlightDate(flightDate);
                updatedFlight.setDepartureTime(departureTime);
                updatedFlight.setArrivalTime(arrivalTime);
                updatedFlight.setAircraftType(aircraftType);
                updatedFlight.setPrice(price);
                updatedFlight.setAvailableSeats(seats);

                performFlightUpdate(dialog, updatedFlight);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "输入格式错误: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        dialog.setVisible(true);
    }

    // 执行航班更新操作，包括检查未取消订单
    private void performFlightUpdate(JDialog dialog, Flight updatedFlight) {
        // 检查bookingController是否已初始化
        if (this.bookingController == null) {
            JOptionPane.showMessageDialog(dialog, "系统错误：预订控制器未初始化", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 检查是否存在未取消的订单
        if (this.bookingController.hasUncancelledOrders(updatedFlight.getFlightId())) { // 使用this访问bookingController
            JOptionPane.showMessageDialog(dialog, "该航班存在未取消的订单，无法修改！", "错误", JOptionPane.ERROR_MESSAGE);
            return; // 存在未取消订单，中止修改
        }

        // 调用更新航班信息的方法
        boolean success = flightController.updateFlight(updatedFlight);

        if (success) {
            JOptionPane.showMessageDialog(dialog, "航班信息修改成功", "成功", JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
            refreshFlightTable();
        } else {
            JOptionPane.showMessageDialog(dialog, "航班信息修改失败", "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void logout() {
        // 关闭当前管理员界面
        dispose();

        // 打开登录界面
        LoginFrame loginFrame = new LoginFrame(); // 假设你的登录窗口类是 LoginFrame
        loginFrame.setVisible(true);
    }

    // 新增：订单流水Tab自动刷新方法
    private void refreshOrderLogPanel() {
        if (orderLogPanel == null) return;
        JScrollPane scrollPane = null;
        for (Component comp : orderLogPanel.getComponents()) {
            if (comp instanceof JScrollPane) {
                scrollPane = (JScrollPane) comp;
                break;
            }
        }
        if (scrollPane != null) {
            JTextArea logArea = (JTextArea) ((JViewport) scrollPane.getViewport()).getView();
            logArea.setText("");
            for (com.flightsystem.model.Notification n : com.flightsystem.service.NotificationService.getAllMessages()) {
                String oneLine = "用户:" + n.getEmail() + " | " + n.getContent().replaceAll("\n", " ").replaceAll(" +", " ");
                logArea.append(oneLine + "\n");
            }
        }
    }
}