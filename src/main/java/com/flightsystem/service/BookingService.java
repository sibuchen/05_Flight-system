package com.flightsystem.service;

import com.flightsystem.dao.FlightDAO;
import com.flightsystem.dao.OrderDAO;
import com.flightsystem.dao.SeatDAO;
import com.flightsystem.model.Flight;
import com.flightsystem.model.Order;
import com.flightsystem.model.Seat;
import com.flightsystem.model.Waitlist;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.sql.Connection;
import java.sql.SQLException;
import com.flightsystem.util.DatabaseUtil;

public class BookingService {
    private OrderDAO orderDAO;
    private SeatDAO seatDAO;
    private FlightDAO flightDAO;
    private WaitlistService waitlistService = new WaitlistService();
    
    public BookingService() {
        this.orderDAO = new OrderDAO();
        this.seatDAO = new SeatDAO();
        this.flightDAO = new FlightDAO();
    }
    
    // 查询航班
    public List<Flight> searchFlights(String departure, String destination, LocalDateTime departureTime) {
        Map<String, Object> criteria = new HashMap<>();
        criteria.put("departure", departure);
        criteria.put("destination", destination);
        criteria.put("flightDate", departureTime.toLocalDate());
        return flightDAO.searchFlights(criteria);
    }
    
    // 获取航班可用座位
    public List<Seat> getAvailableSeats(int flightId) {
        return seatDAO.getAvailableSeatsForFlight(flightId);
    }
    
    // 预订座位
    public boolean bookSeat(int userId, int flightId, int seatId, String passengerName, String passengerIdNumber, String passengerContact) {
        System.out.println("bookSeat: userId=" + userId + ", flightId=" + flightId + ", seatId=" + seatId);
        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            conn.setAutoCommit(false); // 开始事务
            
            // 检查座位是否可用（使用订单表检查，确保最新状态）
            if (orderDAO.isSeatBooked(flightId, seatId, conn)) {
                return false;
            }
            
            // 创建订单
            Order order = new Order();
            order.setUserId(userId);
            order.setFlightId(flightId);
            order.setSeatId(seatId);
            order.setOrderTime(LocalDateTime.now());
            order.setStatus("CONFIRMED");
            order.setPassengerName(passengerName);
            order.setPassengerIdNumber(passengerIdNumber);
            order.setPassengerContact(passengerContact);
            
            boolean orderCreated = orderDAO.addOrder(order, conn);
            
            if (orderCreated) {
                // 更新座位状态
                seatDAO.updateSeatStatus(seatId, true, conn);
                
                // 更新航班可用座位数
                int availableSeats = seatDAO.countAvailableSeats(flightId, conn);
                flightDAO.updateAvailableSeats(flightId, availableSeats, conn);
                
                conn.commit(); // 提交事务
                return true;
            } else {
                conn.rollback(); // 回滚事务
                return false;
            }
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback(); // 发生异常时回滚事务
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true); // 恢复自动提交
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    
    // 取消预订
    public boolean cancelBooking(int orderId) {
        Order order = null;
        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            conn.setAutoCommit(false);

            // 1. 取消订单、释放座位
            order = orderDAO.findById(orderId);
            if (order == null || !"CONFIRMED".equals(order.getStatus())) return false;
            boolean statusUpdated = orderDAO.updateOrderStatus(orderId, "CANCELLED", conn);
            if (statusUpdated) {
                seatDAO.updateSeatStatus(order.getSeatId(), false, conn);
                int availableSeats = seatDAO.countAvailableSeats(order.getFlightId(), conn);
                flightDAO.updateAvailableSeats(order.getFlightId(), availableSeats, conn);
                conn.commit(); // 先提交
                Flight flight = flightDAO.findById(order.getFlightId());
                String seatNumber = seatDAO.findById(order.getSeatId()) != null ? seatDAO.findById(order.getSeatId()).getSeatNumber() : "-";
                // 获取用户email
                String email = new com.flightsystem.service.UserService().findEmailById(order.getUserId());
                StringBuilder msg = new StringBuilder();
                msg.append("尊敬的").append(email).append("用户，您已成功取消订单！\n");
                msg.append("------------------------------\n");
                msg.append(String.format("%-8s%s\n", "航班号:", flight.getFlightNumber()));
                msg.append(String.format("%-8s%s\n", "座位号:", seatNumber));
                msg.append(String.format("%-8s%s\n", "出发地:", flight.getDeparture()));
                msg.append(String.format("%-8s%s\n", "目的地:", flight.getDestination()));
                msg.append(String.format("%-8s%s\n", "起飞日:", flight.getFlightDate()));
                msg.append(String.format("%-8s%s\n", "起飞时:", flight.getDepartureTime()));
                msg.append(String.format("%-8s%s\n", "到达时:", flight.getArrivalTime()));
                msg.append("------------------------------\n");
                msg.append("如有疑问请咨询客服。");
                NotificationService.addMessage(order.getUserId(), email, msg.toString());
            } else {
                conn.rollback();
                return false;
            }
        } catch (SQLException e) {
            if (conn != null) try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { e.printStackTrace(); }
        }

        // 2. 新事务分配候补
        try (Connection conn2 = DatabaseUtil.getConnection()) {
            List<Waitlist> waitlist = waitlistService.getPendingWaitlistByFlightId(order.getFlightId());
            if (!waitlist.isEmpty()) {
                List<Seat> seats = seatDAO.getAvailableSeatsForFlight(order.getFlightId());
                if (!seats.isEmpty()) {
                    Seat seat = seats.get(0);
                    Waitlist w = waitlist.get(0);
                    Order newOrder = new Order();
                    newOrder.setUserId(w.getUserId());
                    newOrder.setFlightId(order.getFlightId());
                    newOrder.setSeatId(seat.getId());
                    newOrder.setOrderTime(java.time.LocalDateTime.now());
                    newOrder.setStatus("CONFIRMED");
                    newOrder.setPassengerName(w.getPassengerName());
                    newOrder.setPassengerIdNumber(w.getIdCard());
                    newOrder.setPassengerContact(w.getContact());
                    boolean orderCreated = orderDAO.addOrder(newOrder, conn2);
                    System.out.println("候补自动分配：新订单插入结果：" + orderCreated + "，userId=" + w.getUserId() + "，seatId=" + seat.getId());
                    if (orderCreated) {
                        seatDAO.updateSeatStatus(seat.getId(), true, conn2);
                        waitlistService.updateWaitlistSuccess(w.getId(), newOrder.getOrderId());
                        int leftSeats = seatDAO.countAvailableSeats(order.getFlightId(), conn2);
                        flightDAO.updateAvailableSeats(order.getFlightId(), leftSeats, conn2);
                        System.out.println("候补自动分配：waitlist已更新为成功，orderId=" + newOrder.getOrderId());
                        Flight flight = flightDAO.findById(order.getFlightId());
                        // 先组装候补转正消息，后写入
                        String email2 = new com.flightsystem.service.UserService().findEmailById(w.getUserId());
                        StringBuilder msg2 = new StringBuilder();
                        msg2.append("尊敬的").append(email2).append("用户，您的候补已转为正式预定！\n");
                        msg2.append("------------------------------\n");
                        msg2.append(String.format("%-8s%s\n", "航班号:", flight.getFlightNumber()));
                        msg2.append(String.format("%-8s%s\n", "座位号:", seat.getSeatNumber()));
                        msg2.append(String.format("%-8s%s\n", "出发地:", flight.getDeparture()));
                        msg2.append(String.format("%-8s%s\n", "目的地:", flight.getDestination()));
                        msg2.append(String.format("%-8s%s\n", "起飞日:", flight.getFlightDate()));
                        msg2.append(String.format("%-8s%s\n", "起飞时:", flight.getDepartureTime()));
                        msg2.append(String.format("%-8s%s\n", "到达时:", flight.getArrivalTime()));
                        msg2.append("------------------------------\n");
                        msg2.append("请您提前30分钟到达机场办理登机手续，祝您旅途愉快！\n");
                        msg2.append("如有疑问请咨询客服。");
                        NotificationService.addMessage(w.getUserId(), email2, msg2.toString());
                    } else {
                        System.out.println("候补自动分配：新订单插入失败！");
                    }
                } else {
                    System.out.println("候补自动分配：没有可用座位！");
                }
            } else {
                System.out.println("候补自动分配：没有待分配的候补用户！");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }
    
    // 获取用户订单
    public List<Order> getUserOrders(int userId) {
        return orderDAO.getOrdersByUserId(userId);
    }
    
    // 新增：检查航班是否存在未取消的订单
    public boolean hasUncancelledOrders(int flightId) {
        return orderDAO.countUncancelledOrdersByFlightId(flightId) > 0;
    }
    
    // 新增：根据座位ID获取座位详情
    public Seat getSeatDetails(int seatId) {
        return seatDAO.findById(seatId);
    }
    
    // 批量预订座位
    public boolean bookMultipleSeats(int userId, int flightId, List<Integer> seatIds) {
        boolean allSuccess = true;
        for (Integer seatId : seatIds) {
            boolean success = bookSeat(userId, flightId, seatId, "", "", "");
            if (!success) {
                allSuccess = false;
                break;
            }
        }
        return allSuccess;
    }
    
    // 获取航班详细信息
    public Flight getFlightDetails(int flightId) {
        return flightDAO.findById(flightId);
    }
    
    // 检查座位可用性
    public boolean isSeatAvailable(int flightId, int seatId) {
        Seat seat = seatDAO.findById(seatId);
        return seat != null && !seat.isBooked();
    }
    
    // 获取订单详情
    public Order getOrderDetails(int orderId) {
        return orderDAO.findById(orderId);
    }
    
    // 获取航班座位统计
    public int getAvailableSeatCount(int flightId) {
        return seatDAO.countAvailableSeats(flightId);
    }
    
    // 验证预订信息
    public boolean validateBookingInfo(int userId, int flightId, int seatId) {
        // 检查用户是否存在
        // 检查航班是否存在
        Flight flight = flightDAO.findById(flightId);
        if (flight == null) return false;
        
        // 检查座位是否可用
        return isSeatAvailable(flightId, seatId);
    }
    
    // 获取用户所有订单和候补
    public List<Object> getUserAllOrdersAndWaitlist(int userId) {
        List<Object> result = new java.util.ArrayList<>();
        List<Order> orders = orderDAO.getOrdersByUserId(userId);
        result.addAll(orders);
        List<Waitlist> waitlists = waitlistService.getWaitlistByUserId(userId);
        for (Waitlist w : waitlists) {
            if (!w.isSuccess()) {
                result.add(w);
            }
        }
        return result;
    }
}