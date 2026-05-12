package QuanLyPhongTro.src.dal;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL      = "jdbc:mysql://localhost:3306/quan_ly_phong_tro?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Ho_Chi_Minh";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "";

    private static Connection connection = null;

    private DBConnection() {}

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                System.out.println("[DB] Kết nối thành công!");
            }
        } catch (ClassNotFoundException e) {
            System.err.println("[DB] Không tìm thấy MySQL Driver: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("[DB] Lỗi kết nối CSDL: " + e.getMessage());
        }
        return connection;
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Đã đóng kết nối.");
            }
        } catch (SQLException e) {
            System.err.println("[DB] Lỗi đóng kết nối: " + e.getMessage());
        }
    }
}
