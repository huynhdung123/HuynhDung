// File: src/main/java/com/dauuniversity/fucar/util/DatabaseUtil.java
package com.dauuniversity.fucar.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseUtil {

    // SỬA TÊN CSDL TỪ 'fucar_db' → 'car_rental_db'
    private static final String URL = "jdbc:mysql://localhost:3306/car_rental_db";
    private static final String USER = "root";
    private static final String PASS = "nhatdungskt1";

    public static Connection getConnection() throws SQLException {
        try {
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (SQLException e) {
            throw new SQLException("Không kết nối được CSDL!\n" +
                    "→ Kiểm tra:\n" +
                    "1. MySQL đang chạy?\n" +
                    "2. CSDL tên là: `car_rental_db`\n" +
                    "3. User/pass đúng?", e);
        }
    }
}