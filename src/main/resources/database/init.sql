-- 创建数据库
DROP DATABASE IF EXISTS FlightSystemApp;
CREATE DATABASE FlightSystemApp CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE FlightSystemApp;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    is_admin BOOLEAN DEFAULT FALSE,
    create_time DATETIME NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 航班表
CREATE TABLE IF NOT EXISTS flights (
    flight_id INT AUTO_INCREMENT PRIMARY KEY,
    flight_number VARCHAR(10) NOT NULL,
    departure VARCHAR(50) NOT NULL,
    destination VARCHAR(50) NOT NULL,
    flight_date DATE NOT NULL,
    departure_time TIME NOT NULL,
    arrival_time TIME NOT NULL,
    aircraft_type VARCHAR(20) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    available_seats INT NOT NULL,
    UNIQUE KEY unique_flight (flight_number, flight_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 座位表
CREATE TABLE IF NOT EXISTS seats (
    seat_id INT AUTO_INCREMENT PRIMARY KEY,
    flight_id INT NOT NULL,
    seat_number VARCHAR(5) NOT NULL,
    is_booked BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (flight_id) REFERENCES flights(flight_id) ON DELETE CASCADE,
    UNIQUE KEY unique_seat (flight_id, seat_number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 订单表（兼容Java代码orders表）
CREATE TABLE IF NOT EXISTS orders (
   order_id INT AUTO_INCREMENT PRIMARY KEY,
   user_id INT NOT NULL,
   flight_id INT NOT NULL,
   seat_id INT NOT NULL,
   order_time DATETIME NOT NULL,
   status VARCHAR(20) NOT NULL,
   -- 乘客信息
   passenger_name VARCHAR(255),
   passenger_id_number VARCHAR(255),
   passenger_contact VARCHAR(255),
   FOREIGN KEY (user_id) REFERENCES users(user_id),
   FOREIGN KEY (flight_id) REFERENCES flights(flight_id),
   FOREIGN KEY (seat_id) REFERENCES seats(seat_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 候补表
CREATE TABLE waitlist (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    flight_id VARCHAR(20) NOT NULL,
    passenger_name VARCHAR(50) NOT NULL,
    id_card VARCHAR(20) NOT NULL,
    contact VARCHAR(50) NOT NULL,
    wait_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_success BOOLEAN DEFAULT FALSE,
    order_id INT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    is_valid BOOLEAN DEFAULT TRUE
);

-- 触发器：自动创建座位
DELIMITER //
CREATE TRIGGER after_flight_insert
AFTER INSERT ON flights
FOR EACH ROW
BEGIN
    DECLARE seat_counter INT DEFAULT 1;
    DECLARE row_letter CHAR(1);
    DECLARE seat_number INT;
    
    WHILE seat_counter <= NEW.available_seats DO
        SET row_letter = CHAR(64 + ((seat_counter - 1) DIV 6) + 1); -- 生成排号A-Z
        SET seat_number = ((seat_counter - 1) MOD 6) + 1; -- 生成座位号1-6
        
        INSERT INTO seats (flight_id, seat_number, is_booked)
        VALUES (
            NEW.flight_id,
            CONCAT(row_letter, seat_number),
            FALSE
        );
        SET seat_counter = seat_counter + 1;
    END WHILE;
END;//
DELIMITER ;

-- 插入管理员账户（明文密码）
INSERT INTO users (email, password, is_admin, create_time)
VALUES (
    '006@qq.com',
    '006', -- 明文密码
    TRUE,
    NOW()
);

-- 信息表
CREATE TABLE notification (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT,
    email VARCHAR(100),
    content TEXT NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);