package com.flightsystem.view;

import com.flightsystem.controller.BookingController;
import com.flightsystem.controller.FlightController;
import com.flightsystem.model.Order;
import com.flightsystem.model.User;
import com.flightsystem.model.Flight;
import com.flightsystem.model.Seat;
import com.flightsystem.model.Notification;
import com.flightsystem.service.NotificationService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class UserFrame extends JFrame {
    private User user;
    private FlightController flightController;
    private BookingController bookingController;
    private JTabbedPane tabbedPane;
    private JTable orderTable;
    private DefaultTableModel orderTableModel;

    // 新增菜单相关成员变量
    private JMenuBar menuBar;
    private JMenu userMenu;
    private JMenuItem logoutMenuItem;

    private NotificationPanel notificationPanel;

    public UserFrame(User user) {
        this.user = user;
        this.flightController = new FlightController();
        this.bookingController = new BookingController();
        this.notificationPanel = new NotificationPanel();
        
        setTitle("航班系统 - 用户界面");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        initComponents();
        setupMenu();

        // 加载历史消息
        for (Notification n : NotificationService.getMessagesByUserId(user.getId())) {
            notificationPanel.addMessage(n.getContent());
        }

        tabbedPane.addChangeListener(e -> {
            int idx = tabbedPane.getSelectedIndex();
            String title = tabbedPane.getTitleAt(idx);
            if ("消息通知".equals(title)) {
                notificationPanel.clearMessages();
                for (Notification n : NotificationService.getMessagesByUserId(user.getId())) {
                    notificationPanel.addMessage(n.getContent());
                }
            }
        });
    }

    private void initComponents() {
        tabbedPane = new JTabbedPane();
        
        // 添加航班查询面板
        FlightSearchPanel flightSearchPanel = new FlightSearchPanel(flightController);
        tabbedPane.addTab("航班查询", flightSearchPanel);
        
        // 添加预订面板
        BookingPanel bookingPanel = new BookingPanel(bookingController, user);
        tabbedPane.addTab("座位预订", bookingPanel);
        
        // 添加订单管理面板
        JPanel orderPanel = createOrderPanel();
        tabbedPane.addTab("我的订单", orderPanel);
        
        // 添加智能推荐面板
        SmartRecommendationPanel recommendationPanel = new SmartRecommendationPanel(flightController); // 实例化智能推荐面板
        tabbedPane.addTab("智能推荐", recommendationPanel); // 添加tab页

        // 添加消息通知面板
        tabbedPane.addTab("消息通知", notificationPanel);

        // 添加状态栏
        JPanel statusPanel = createStatusPanel();
        
        // 设置布局
        setLayout(new BorderLayout());
        add(tabbedPane, BorderLayout.CENTER);
        add(statusPanel, BorderLayout.SOUTH);
        
        // 初始加载用户订单
        loadUserOrders();
    }
    
    private JPanel createOrderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // 创建表格模型
        String[] columns = {"订单ID", "航班号", "座位号", "订单时间", "状态", "操作"};
        orderTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5; // 只有操作列可编辑
            }
        };
        orderTable = new JTable(orderTableModel);
        
        // 添加刷新按钮
        JButton refreshButton = new JButton("刷新订单");
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadUserOrders();
            }
        });
        
        // 添加取消订单按钮
        JButton cancelButton = new JButton("取消订单");
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cancelSelectedOrder();
            }
        });
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(refreshButton);
        buttonPanel.add(cancelButton);
        
        panel.add(new JScrollPane(orderTable), BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void cancelSelectedOrder() {
        int selectedRow = orderTable.getSelectedRow();
        if (selectedRow >= 0) {
            Object orderIdObj = orderTable.getValueAt(selectedRow, 0);
            String status = (String) orderTable.getValueAt(selectedRow, 4);
            if ("STANDBY".equals(status)) {
                // 候补订单取消
                int waitlistRow = selectedRow;
                // 这里假设orderTableModel和allList顺序一致，实际可用更健壮的方式
                List<Object> allList = bookingController.getUserAllOrdersAndWaitlist(user.getId());
                com.flightsystem.model.Waitlist w = null;
                int idx = 0;
                for (Object obj : allList) {
                    if (obj instanceof com.flightsystem.model.Waitlist) {
                        if (idx == waitlistRow) {
                            w = (com.flightsystem.model.Waitlist) obj;
                            break;
                        }
                        idx++;
                    }
                }
                if (w != null) {
                    Flight flight = flightController.findById(w.getFlightId());
                    StringBuilder msg = new StringBuilder();
                    msg.append("尊敬的").append(user.getEmail()).append("用户，您已成功取消订单！\n");
                    msg.append("------------------------------\n");
                    if (flight != null) {
                        msg.append(String.format("%-8s%s\n", "航班号:", flight.getFlightNumber()));
                        msg.append(String.format("%-8s%s\n", "座位号:", "-"));
                        msg.append(String.format("%-8s%s\n", "出发地:", flight.getDeparture()));
                        msg.append(String.format("%-8s%s\n", "目的地:", flight.getDestination()));
                        msg.append(String.format("%-8s%s\n", "起飞日:", flight.getFlightDate()));
                        msg.append(String.format("%-8s%s\n", "起飞时:", flight.getDepartureTime()));
                        msg.append(String.format("%-8s%s\n", "到达时:", flight.getArrivalTime()));
                    } else {
                        msg.append(String.format("%-8s%s\n", "航班号:", w.getFlightId()));
                    }
                    msg.append("------------------------------\n");
                    msg.append("如有疑问请咨询客服。");
                    boolean success = new com.flightsystem.service.WaitlistService().cancelWaitlist(w.getId());
                    if (success) {
                        com.flightsystem.service.NotificationService.addMessage(user.getId(), user.getEmail(), msg.toString());
                        JOptionPane.showMessageDialog(this, "候补订单取消成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                        loadUserOrders();
                    } else {
                        JOptionPane.showMessageDialog(this, "候补订单取消失败", "错误", JOptionPane.ERROR_MESSAGE);
                    }
                }
                return;
            }
            int orderId = (orderIdObj instanceof Integer) ? (int) orderIdObj : -1;
            int confirm = JOptionPane.showConfirmDialog(this, "确定要取消该订单吗？", "确认", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                boolean success = bookingController.cancelBooking(orderId);
                if (success) {
                    JOptionPane.showMessageDialog(this, "订单取消成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                    loadUserOrders(); // 刷新订单列表
                } else {
                    JOptionPane.showMessageDialog(this, "订单取消失败", "错误", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "请选择要取消的订单", "提示", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void loadUserOrders() {
        System.out.println("当前用户ID: " + user.getId());
        List<Object> allList = bookingController.getUserAllOrdersAndWaitlist(user.getId());
        System.out.println("查到的订单和候补数: " + allList.size());
        orderTableModel.setRowCount(0); // 清空表格
        for (Object obj : allList) {
            if (obj instanceof com.flightsystem.model.Order) {
                Order o = (Order) obj;
                String operationText;
                if ("CONFIRMED".equals(o.getStatus())) {
                    operationText = "已预定";
                } else if ("CANCELLED".equals(o.getStatus())) {
                    operationText = "已取消";
                } else {
                    operationText = o.getStatus();
                }
                String flightNumber = "未知航班";
                Flight flight = flightController.findById(o.getFlightId());
                if (flight != null) {
                    flightNumber = flight.getFlightNumber();
                }
                String seatNumber = "未知座位";
                Seat seat = bookingController.getSeatDetails(o.getSeatId());
                if (seat != null) {
                    seatNumber = seat.getSeatNumber();
                }
                orderTableModel.addRow(new Object[]{
                    o.getOrderId(),
                    flightNumber,
                    seatNumber,
                    o.getOrderTime(),
                    o.getStatus(),
                    operationText
                });
            } else if (obj instanceof com.flightsystem.model.Waitlist) {
                com.flightsystem.model.Waitlist w = (com.flightsystem.model.Waitlist) obj;
                String operationText;
                String statusText;
                if (!w.isValid()) {
                    operationText = "已取消";
                    statusText = "CANCELLED";
                } else {
                    operationText = "候补中";
                    statusText = "STANDBY";
                }
                Flight flight = flightController.findById(w.getFlightId());
                String flightNumber = (flight != null) ? flight.getFlightNumber() : "未知航班";
                String seatNumber = "-";
                orderTableModel.addRow(new Object[]{
                    "-", // 没有订单ID
                    flightNumber,
                    seatNumber,
                    w.getWaitTime(),
                    statusText,
                    operationText
                });
            }
        }
    }

    private JPanel createStatusPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(new JLabel("当前用户: " + user.getEmail()));
        return panel;
    }

    private void setupMenu() {
        menuBar = new JMenuBar(); // 创建菜单栏

        userMenu = new JMenu("用户"); // 创建用户菜单

        logoutMenuItem = new JMenuItem("注销"); // 创建注销菜单项
        logoutMenuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                logout(); // 点击注销菜单项时调用 logout() 方法
            }
        });

        userMenu.add(logoutMenuItem); // 将注销菜单项添加到用户菜单

        menuBar.add(userMenu); // 将用户菜单添加到菜单栏

        setJMenuBar(menuBar); // 将菜单栏设置到当前 JFrame
    }

    private void logout() {
        int option = JOptionPane.showConfirmDialog(
            this,
            "确定要注销登录吗？",
            "确认注销",
            JOptionPane.YES_NO_OPTION
        );

        if (option == JOptionPane.YES_OPTION) {
            // 关闭当前用户界面
            dispose();

            // 打开登录界面
            LoginFrame loginFrame = new LoginFrame(); // 假设你的登录窗口类是 LoginFrame
            loginFrame.setVisible(true);
        }
    }
}