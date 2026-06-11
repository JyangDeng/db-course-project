package mapper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

// 引入刚才创建的实体类
// import entity.ProblemStatistics; // 如果实体类在 entity 包，取消注释这行

public class ProblemStatisticsMapper {

    /**
     * 获取所有题目的统计数据
     * 直接查询我们在数据库建好的视图：problem_statistics_view
     */
    public List<ProblemStatistics> getAllStatistics() {
        List<ProblemStatistics> list = new ArrayList<>();

        // 这里的 DBUtil 应该和你截图里 SubmissionMapper 用的是同一个工具类
        try (Connection conn = DBUtil.getConnection()) {

            // 【关键点】直接 Select 视图，不需要 Join 表，也不需要算除法
            String sql = "SELECT problem_id, title, difficulty, total_submit, accepted_submit, pass_rate FROM problem_statistics_view ORDER BY pass_rate ASC";

            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                ProblemStatistics stat = new ProblemStatistics();
                // 将数据库字段映射到 Java 对象
                stat.setProblemId(rs.getInt("problem_id"));
                stat.setTitle(rs.getString("title"));
                stat.setDifficulty(rs.getString("difficulty"));
                stat.setTotalSubmit(rs.getInt("total_submit"));
                stat.setAcceptedSubmit(rs.getInt("accepted_submit"));
                // 注意：数据库里的 pass_rate 如果是小数，这里用 getBigDecimal
                stat.setPassRate(rs.getBigDecimal("pass_rate"));

                list.add(stat);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}