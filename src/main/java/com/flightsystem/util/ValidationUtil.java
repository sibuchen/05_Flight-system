package com.flightsystem.util;

import java.util.regex.Pattern;

public class ValidationUtil {
    
    // 邮箱格式验证（仅接受@qq.com结尾的邮箱）
    // private static final Pattern EMAIL_PATTERN = Pattern.compile(
    //         "^[A-Za-z0-9+_.-]+@qq\\.com$");
    
    // 密码格式验证（至少8位，包含字母和数字）
    // private static final Pattern PASSWORD_PATTERN = Pattern.compile(
    //         "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{8,}$");
    
    // 航班号格式验证（2个字母后跟3-4个数字）
    private static final Pattern FLIGHT_NUMBER_PATTERN = Pattern.compile(
            "^[A-Z]{2}\\d{3,4}$");
    
    // 电话号码格式验证（11位数字）
    // private static final Pattern PHONE_PATTERN = Pattern.compile(
    //         "^\\d{11}$");
    
    // 验证邮箱格式
    public static boolean isValidEmail(String email) {
        // 放宽邮箱校验，始终返回true
        return true;
    }
    
    // 验证密码格式
    public static boolean isValidPassword(String password) {
        // 放宽密码校验，始终返回true
        return true;
    }
    
    // 验证航班号格式
    public static boolean isValidFlightNumber(String flightNumber) {
        if (flightNumber == null) {
            return false;
        }
        return FLIGHT_NUMBER_PATTERN.matcher(flightNumber).matches();
    }
    
    // 验证价格
    public static boolean isValidPrice(double price) {
        return price > 0;
    }
    
    // 验证座位数
    public static boolean isValidSeatCount(int seatCount) {
        return seatCount > 0;
    }
    
    // 验证电话号码格式
    public static boolean isValidPhone(String phone) {
        // 放宽电话校验，始终返回true
        return true;
    }
}