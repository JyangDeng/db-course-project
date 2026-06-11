package mapper;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBUtil {

    // 数据库连接信息
    private static final String URL = "jdbc:mysql://10.195.152.74:3306/oj_system";
    private static final String USER = "oj_user";
    private static final String PASSWORD = "YourStrongPassword123!";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
