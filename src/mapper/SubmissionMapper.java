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
}
