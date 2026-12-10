package mapper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;

/**
 * 提交记录的数据访问层。
 *
 * <p>约定：SQL 异常统一包装成 {@link RuntimeException} 抛出，
 * 不再「捕获后打印堆栈并继续」，避免上层把失败误判为成功。
 */
public class SubmissionMapper {

    /**
     * 插入一条提交记录。
     *
     * @return 数据库生成的 submission_id
     */
    public long insertSubmission(int userId, int problemId, String code, String language) {
        String sql = "INSERT INTO submissions(user_id, problem_id, code, language, status) "
                + "VALUES (?, ?, ?, ?, 'Pending')";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, userId);
            ps.setInt(2, problemId);
            ps.setString(3, code);
            ps.setString(4, language);

            if (ps.executeUpdate() == 0) {
                throw new SQLException("插入提交记录失败：影响行数为 0");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
            throw new SQLException("插入提交记录失败：未返回自增主键");

        } catch (SQLException e) {
            throw new RuntimeException(
                    "提交代码失败（user_id=" + userId + ", problem_id=" + problemId + "）", e);
        }
    }

    /**
     * 打印某个用户的提交历史，按提交时间倒序。
     */
    public void printHistory(int userId) {
        String sql = "SELECT s.submission_id, p.title, s.language, s.status, s.submit_time "
                + "FROM submissions s "
                + "JOIN problems p ON s.problem_id = p.problem_id "
                + "WHERE s.user_id = ? "
                + "ORDER BY s.submit_time DESC, s.submission_id DESC";

        System.out.println("\n===== 提交历史（user_id=" + userId + "）=====");

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                boolean empty = true;
                while (rs.next()) {
                    empty = false;
                    System.out.println(
                            rs.getLong("submission_id") + "\t"
                                    + rs.getString("title") + "\t"
                                    + rs.getString("language") + "\t"
                                    + rs.getString("status") + "\t"
                                    + rs.getTimestamp("submit_time")
                    );
                }
                if (empty) {
                    System.out.println("暂无提交记录。");
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("查询提交历史失败（user_id=" + userId + "）", e);
        }
    }

    /**
     * 回写判题结果。
     *
     * @return 是否命中记录
     */
    public boolean updateJudgementResult(long submissionId, String status,
                                         Integer execTimeMs, Integer memoryKb) {
        String sql = "UPDATE submissions SET status = ?, exec_time_ms = ?, memory_kb = ? "
                + "WHERE submission_id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);

            if (execTimeMs == null) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, execTimeMs);
            }

            if (memoryKb == null) {
                ps.setNull(3, Types.INTEGER);
            } else {
                ps.setInt(3, memoryKb);
            }

            ps.setLong(4, submissionId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("更新判题结果失败（submission_id=" + submissionId + "）", e);
        }
    }

    /**
     * 打印排行榜：按通过题目数降序，同分按提交总耗时升序。
     *
     * <p>{@code COUNT(DISTINCT problem_id)} 保证同一道题多次 AC 只计一次；
     * {@code LEFT JOIN} 保证零提交用户也会出现在榜上（显示 0）。
     */
    public void showRanking() {
        String sql = "SELECT u.user_id, u.username, "
                + "COUNT(DISTINCT s.problem_id) AS ac_count, "
                + "COALESCE(SUM(s.exec_time_ms), 0) AS total_ms "
                + "FROM users u "
                + "LEFT JOIN submissions s ON u.user_id = s.user_id AND s.status = 'Accepted' "
                + "GROUP BY u.user_id, u.username "
                + "ORDER BY ac_count DESC, total_ms ASC, u.user_id ASC";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n===== 排行榜（按通过题目数）=====");
            System.out.println("用户ID\t用户名\t通过题目数\tAC 总耗时(ms)");

            while (rs.next()) {
                System.out.println(
                        rs.getInt("user_id") + "\t"
                                + rs.getString("username") + "\t"
                                + rs.getInt("ac_count") + "\t"
                                + rs.getLong("total_ms")
                );
            }

        } catch (SQLException e) {
            throw new RuntimeException("生成排行榜失败", e);
        }
    }
}
