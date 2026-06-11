package mapper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class SubmissionMapper {

    // 提交代码
    public void insertSubmission(int userId, int problemId, String code, String language) {

        try (Connection conn = DBUtil.getConnection()) {

            String sql = "INSERT INTO submissions(user_id, problem_id, code, language, status) VALUES (?,?,?,?, 'Pending')";

            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setInt(1, userId);
            ps.setInt(2, problemId);
            ps.setString(3, code);
            ps.setString(4, language);

            ps.executeUpdate();

            System.out.println("提交成功！");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 查询历史
    public void getHistory(int userId) {

        try (Connection conn = DBUtil.getConnection()) {

            String sql =
                    "SELECT s.submission_id, p.title, s.language, s.status, s.submitted_at " +
                            "FROM submissions s " +
                            "JOIN problems p ON s.problem_id = p.problem_id " +
                            "WHERE s.user_id = ? ORDER BY s.submitted_at DESC";

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                System.out.println(
                        rs.getInt("submission_id") + " | " +
                                rs.getString("title") + " | " +
                                rs.getString("language") + " | " +
                                rs.getString("status")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 更新判题结果
    public void updateJudgementResult(int submissionId, String status, Integer runTime, Integer memoryUsed) {
        String sql = "UPDATE submissions SET status = ?, run_time = ?, memory_used = ? WHERE submission_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            if (runTime == null) {
                ps.setNull(2, java.sql.Types.INTEGER);
            } else {
                ps.setInt(2, runTime);
            }
            if (memoryUsed == null) {
                ps.setNull(3, java.sql.Types.INTEGER);
            } else {
                ps.setInt(3, memoryUsed);
            }
            ps.setInt(4, submissionId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("更新判题结果成功！submission_id=" + submissionId + " 状态=" + status);
            } else {
                System.out.println("未找到 submission_id=" + submissionId);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 生成排行榜
    public void showRanking() {
        String sql = "SELECT u.user_id, u.username, COUNT(DISTINCT s.problem_id) AS ac_count " +
                     "FROM users u " +
                     "LEFT JOIN submissions s ON u.user_id = s.user_id AND s.status = 'Accepted' " +
                     "GROUP BY u.user_id, u.username " +
                     "ORDER BY ac_count DESC";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            System.out.println("\n===== 排行榜（按通过题目数）=====");
            System.out.println("用户ID\t用户名\t通过题目数");
            while (rs.next()) {
                int userId = rs.getInt("user_id");
                String username = rs.getString("username");
                int acCount = rs.getInt("ac_count");
                System.out.println(userId + "\t" + username + "\t" + acCount);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
