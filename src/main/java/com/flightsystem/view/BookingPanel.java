package com.flightsystem.view;

import com.flightsystem.controller.BookingController;
import com.flightsystem.controller.FlightController;
import com.flightsystem.model.Flight;
import com.flightsystem.model.Seat;
import com.flightsystem.model.User;
import com.flightsystem.model.Waitlist;
import com.flightsystem.service.NotificationService;
import com.flightsystem.service.WaitlistService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.List;

public class BookingPanel extends JPanel {
    private BookingController bookingController;
    private FlightController flightController;
    private User currentUser;
    private JTextField flightNumberField;
    private JButton searchSeatsButton;
    private JTable seatTable;
    private DefaultTableModel tableModel;
    private JButton bookButton;
    private JButton refreshButton;
    private WaitlistService waitlistService = new WaitlistService();

    public BookingPanel(BookingController bookingController, User user) {
        this.bookingController = bookingController;
        this.currentUser = user;
        this.flightController = new FlightController();
        setLayout(new BorderLayout());
        initComponents();
    }

    private void initComponents() {
        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("航班号:"));
        flightNumberField = new JTextField(8);
        topPanel.add(flightNumberField);
        searchSeatsButton = new JButton("查询座位");
        topPanel.add(searchSeatsButton);
        add(topPanel, BorderLayout.NORTH);
        String[] columns = {"座位ID", "座位号", "状态"};
        tableModel = new DefaultTableModel(columns, 0);
        seatTable = new JTable(tableModel);
        add(new JScrollPane(seatTable), BorderLayout.CENTER);
        bookButton = new JButton("预订选中座位");
        refreshButton = new JButton("刷新");
        JPanel bottomPanel = new JPanel();
        bottomPanel.add(bookButton);
        bottomPanel.add(refreshButton);
        add(bottomPanel, BorderLayout.SOUTH);
        searchSeatsButton.addActionListener(e -> searchSeats());
        bookButton.addActionListener(e -> bookSelectedSeat());
        refreshButton.addActionListener(e -> refreshSeatTable());
    }

    private void searchSeats() {
        String flightNumber = flightNumberField.getText().trim();
        if (flightNumber.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入航班号");
            return;
        }
        Flight flight = flightController.findByFlightNumber(flightNumber);
        if (flight == null) {
            JOptionPane.showMessageDialog(this, "未找到该航班号对应的航班");
            return;
        }
        int flightId = flight.getFlightId();
        List<Seat> seats = bookingController.getAvailableSeats(flightId);
        tableModel.setRowCount(0);
        for (Seat s : seats) {
            tableModel.addRow(new Object[]{s.getId(), s.getSeatNumber(), s.getStatus()});
        }
    }

    private void bookSelectedSeat() {
        String flightNumber = flightNumberField.getText().trim();
        if (flightNumber.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入航班号");
            return;
        }
        Flight flight = flightController.findByFlightNumber(flightNumber);
        if (flight == null) {
            JOptionPane.showMessageDialog(this, "未找到该航班号对应的航班");
            return;
        }
        int flightId = flight.getFlightId();
        List<Seat> availableSeats = bookingController.getAvailableSeats(flightId);
        if (availableSeats.isEmpty()) {
            int waitResult = JOptionPane.showConfirmDialog(this, "该航班无可用座位，是否进入候补？", "候补提示", JOptionPane.YES_NO_OPTION);
            if (waitResult == JOptionPane.YES_OPTION) {
                // 填写乘客信息
                JTextField passengerNameField = new JTextField();
                JTextField passengerIdNumberField = new JTextField();
                JTextField passengerContactField = new JTextField();
                JPanel passengerInfoPanel = new JPanel(new GridLayout(0, 2));
                passengerInfoPanel.add(new JLabel("乘客姓名:"));
                passengerInfoPanel.add(passengerNameField);
                passengerInfoPanel.add(new JLabel("身份证号:"));
                passengerInfoPanel.add(passengerIdNumberField);
                passengerInfoPanel.add(new JLabel("联系方式:"));
                passengerInfoPanel.add(passengerContactField);
                int infoResult = JOptionPane.showConfirmDialog(this, passengerInfoPanel, "填写乘客信息", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                if (infoResult == JOptionPane.OK_OPTION) {
                    String passengerName = passengerNameField.getText().trim();
                    String passengerIdNumber = passengerIdNumberField.getText().trim();
                    String passengerContact = passengerContactField.getText().trim();
                    if (passengerName.isEmpty() || passengerIdNumber.isEmpty() || passengerContact.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "请填写完整的乘客信息");
                        return;
                    }
                    // 弹出候补航班信息确认框
                    StringBuilder standbyInfo = new StringBuilder();
                    standbyInfo.append("请确认候补航班信息:\n");
                    standbyInfo.append("---------------------\n");
                    standbyInfo.append("航班号: ").append(flight.getFlightNumber()).append("\n");
                    standbyInfo.append("出发地: ").append(flight.getDeparture()).append("\n");
                    standbyInfo.append("目的地: ").append(flight.getDestination()).append("\n");
                    standbyInfo.append("日期: ").append(flight.getFlightDate()).append("\n");
                    standbyInfo.append("出发时间: ").append(flight.getDepartureTime()).append("\n");
                    standbyInfo.append("到达时间: ").append(flight.getArrivalTime()).append("\n");
                    standbyInfo.append("票价: ").append(flight.getPrice()).append("\n");
                    standbyInfo.append("---------------------\n");
                    standbyInfo.append("乘客姓名: ").append(passengerName).append("\n");
                    standbyInfo.append("身份证号: ").append(passengerIdNumber).append("\n");
                    standbyInfo.append("联系方式: ").append(passengerContact).append("\n");
                    standbyInfo.append("---------------------\n");
                    int standbyConfirm = JOptionPane.showConfirmDialog(this, standbyInfo.toString(), "确认候补航班信息", JOptionPane.OK_CANCEL_OPTION, JOptionPane.INFORMATION_MESSAGE);
                    if (standbyConfirm != JOptionPane.OK_OPTION) {
                        return;
                    }
                    Waitlist waitlist = new Waitlist();
                    waitlist.setFlightId(flightId);
                    waitlist.setPassengerName(passengerName);
                    waitlist.setIdCard(passengerIdNumber);
                    waitlist.setContact(passengerContact);
                    waitlist.setWaitTime(LocalDateTime.now());
                    waitlist.setUserId(currentUser.getId());
                    boolean success = waitlistService.addWaitlist(waitlist);
                    if (success) {
                        StringBuilder msg = new StringBuilder();
                        msg.append("尊敬的").append(currentUser.getEmail()).append("用户，您已成功候补登记！\n");
                        msg.append("------------------------------\n");
                        msg.append(String.format("%-8s%s\n", "航班号:", flight.getFlightNumber()));
                        msg.append(String.format("%-8s%s\n", "座位号:", "-"));
                        msg.append(String.format("%-8s%s\n", "出发地:", flight.getDeparture()));
                        msg.append(String.format("%-8s%s\n", "目的地:", flight.getDestination()));
                        msg.append(String.format("%-8s%s\n", "起飞日:", flight.getFlightDate()));
                        msg.append(String.format("%-8s%s\n", "起飞时:", flight.getDepartureTime()));
                        msg.append(String.format("%-8s%s\n", "到达时:", flight.getArrivalTime()));
                        msg.append("------------------------------\n");
                        msg.append("系统将为您留意最新航班动态，如有新动向将第一时间通知您，也请您关注最新通知。\n");
                        msg.append("如有疑问请咨询客服。");
                        NotificationService.addMessage(currentUser.getId(), currentUser.getEmail(), msg.toString());
                        JOptionPane.showMessageDialog(this, "候补登记成功！");
                    } else {
                        JOptionPane.showMessageDialog(this, "候补登记失败，请重试！");
                    }
                }
            }
            return;
        }
        // 原有选座预定逻辑
        int selectedRow = seatTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一个座位");
            return;
        }
        int seatId = (int) tableModel.getValueAt(selectedRow, 0);
        System.out.println("seatId: " + seatId); // 这里加
        // 或者用 JOptionPane.showMessageDialog(this, "seatId: " + seatId);
    
        // 弹出对话框填写乘客信息
        JTextField passengerNameField = new JTextField();
        JTextField passengerIdNumberField = new JTextField();
        JTextField passengerContactField = new JTextField();

        JPanel passengerInfoPanel = new JPanel(new GridLayout(0, 2));
        passengerInfoPanel.add(new JLabel("乘客姓名:"));
        passengerInfoPanel.add(passengerNameField);
        passengerInfoPanel.add(new JLabel("身份证号:"));
        passengerInfoPanel.add(passengerIdNumberField);
        passengerInfoPanel.add(new JLabel("联系方式:"));
        passengerInfoPanel.add(passengerContactField);

        int result = JOptionPane.showConfirmDialog(this, passengerInfoPanel,
                "填写乘客信息", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String passengerName = passengerNameField.getText().trim();
            String passengerIdNumber = passengerIdNumberField.getText().trim();
            String passengerContact = passengerContactField.getText().trim();

            // 验证乘客信息是否填写
            if (passengerName.isEmpty() || passengerIdNumber.isEmpty() || passengerContact.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请填写完整的乘客信息");
                return;
            }

            // 获取座位号
            String seatNumber = "未知座位";
            Seat seat = bookingController.getSeatDetails(seatId); // 使用BookingController获取座位详情
            if (seat != null) {
                seatNumber = seat.getSeatNumber();
            }

            // 构建购票信息字符串
            StringBuilder bookingDetails = new StringBuilder();
            bookingDetails.append("请确认购票信息:\n");
            bookingDetails.append("---------------------\n");
            bookingDetails.append("航班号: ").append(flight.getFlightNumber()).append("\n");
            bookingDetails.append("出发地: ").append(flight.getDeparture()).append("\n");
            bookingDetails.append("目的地: ").append(flight.getDestination()).append("\n");
            bookingDetails.append("日期: ").append(flight.getFlightDate()).append("\n");
            bookingDetails.append("出发时间: ").append(flight.getDepartureTime()).append("\n");
            bookingDetails.append("到达时间: ").append(flight.getArrivalTime()).append("\n");
            bookingDetails.append("票价: ").append(flight.getPrice()).append("\n");
            bookingDetails.append("座位号: ").append(seatNumber).append("\n");
            bookingDetails.append("---------------------\n");
            bookingDetails.append("乘客姓名: ").append(passengerName).append("\n");
            bookingDetails.append("身份证号: ").append(passengerIdNumber).append("\n");
            bookingDetails.append("联系方式: ").append(passengerContact).append("\n");
            bookingDetails.append("---------------------\n");

            // 弹出确认购票信息对话框
            int confirmResult = JOptionPane.showConfirmDialog(this, bookingDetails.toString(),
                    "确认购票信息", JOptionPane.OK_CANCEL_OPTION, JOptionPane.INFORMATION_MESSAGE);

            if (confirmResult == JOptionPane.OK_OPTION) {
                // 调用预订逻辑，传递乘客信息
                boolean success = bookingController.bookSeat(currentUser.getId(), flightId, seatId, passengerName, passengerIdNumber, passengerContact);

                if (success) {
                    StringBuilder msg = new StringBuilder();
                    msg.append("尊敬的").append(currentUser.getEmail()).append("用户，您已成功预定航班！\n");
                    msg.append("------------------------------\n");
                    msg.append(String.format("%-8s%s\n", "航班号:", flight.getFlightNumber()));
                    msg.append(String.format("%-8s%s\n", "座位号:", seatNumber));
                    msg.append(String.format("%-8s%s\n", "出发地:", flight.getDeparture()));
                    msg.append(String.format("%-8s%s\n", "目的地:", flight.getDestination()));
                    msg.append(String.format("%-8s%s\n", "起飞日:", flight.getFlightDate()));
                    msg.append(String.format("%-8s%s\n", "起飞时:", flight.getDepartureTime()));
                    msg.append(String.format("%-8s%s\n", "到达时:", flight.getArrivalTime()));
                    msg.append("------------------------------\n");
                    msg.append("请您提前30分钟到达机场办理登机手续，祝您旅途愉快！\n");
                    msg.append("如有疑问请咨询客服。");
                    NotificationService.addMessage(currentUser.getId(), currentUser.getEmail(), msg.toString());
                    JOptionPane.showMessageDialog(this, "预订成功！");
                    searchSeats(); // 刷新座位列表
                } else {
                    JOptionPane.showMessageDialog(this, "预订失败，座位可能已被占用或系统错误！");
                    searchSeats(); // 刷新座位列表，显示最新状态
                }
            }

        }
    }

    private void refreshSeatTable() {
        searchSeats();
    }
}