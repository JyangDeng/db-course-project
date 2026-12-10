package mapper;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * 数据库连接工具。
 *
 * <p>连接信息全部来自环境变量，仓库中不保存任何凭据：
 * <ul>
 *   <li>{@code OJ_DB_URL} 默认 jdbc:mysql://localhost:3306/oj_system</li>
 *   <li>{@code OJ_DB_USER} 默认 oj_user</li>
 *   <li>{@code OJ_DB_PASSWORD} 必填，未设置时直接报错，避免用空密码误连</li>
 * </ul>
 */
public final class DBUtil {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/oj_system"
                    + "?useUnicode=true&characterEncoding=utf8"
                    + "&serverTimezone=Asia/Shanghai"
                    + "&useSSL=false&allowPublicKeyRetrieval=true";

    private static final String URL = readEnv("OJ_DB_URL", DEFAULT_URL);
    private static final String USER = readEnv("OJ_DB_USER", "oj_user");
    private static final String PASSWORD = readEnv("OJ_DB_PASSWORD", "");

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(
                    "未找到 MySQL JDBC 驱动，请确认 lib/mysql-connector-j-8.0.33.jar 在 classpath 上", e);
        }
    }

    private DBUtil() {
    }

    public static Connection getConnection() throws SQLException {
        if (PASSWORD.isEmpty()) {
            throw new SQLException(
                    "未配置数据库密码：请先设置环境变量 OJ_DB_PASSWORD（见 README「配置数据库连接」）");
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private static String readEnv(String key, String fallback) {
        String value = System.getenv(key);
        return (value == null || value.trim().isEmpty()) ? fallback : value.trim();
    }
}
