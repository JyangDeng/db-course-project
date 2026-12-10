package mapper;

import entity.ProblemStatistics;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 题目通过率统计的读取入口。
 *
 * <p>通过率在数据库侧由视图 {@code problem_statistics_view} 计算，
 * 应用层只做查询与对象映射，避免同一套口径在多个地方重复实现。
 */
public class ProblemStatisticsMapper {

    private static final String SQL =
            "SELECT problem_id, title, difficulty, total_submit, accepted_submit, pass_rate "
                    + "FROM problem_statistics_view ORDER BY pass_rate DESC, problem_id";

    public List<ProblemStatistics> getAllStatistics() {
        List<ProblemStatistics> result = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ProblemStatistics stat = new ProblemStatistics();
                stat.setProblemId(rs.getInt("problem_id"));
                stat.setTitle(rs.getString("title"));
                stat.setDifficulty(rs.getString("difficulty"));
                stat.setTotalSubmit(rs.getInt("total_submit"));
                stat.setAcceptedSubmit(rs.getInt("accepted_submit"));
                stat.setPassRate(rs.getBigDecimal("pass_rate"));
                result.add(stat);
            }

        } catch (SQLException e) {
            throw new RuntimeException("查询题目通过率统计失败", e);
        }

        return result;
    }
}
