package mapper;

import entity.Problem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ProblemMapper {

    public List<Problem> findAll() {
        String sql = "SELECT problem_id, title, description, difficulty, time_limit, memory_limit FROM problems ORDER BY problem_id";
        return queryProblems(sql, null);
    }

    public List<Problem> findByDifficulty(String difficulty) {
        String sql = "SELECT problem_id, title, description, difficulty, time_limit, memory_limit FROM problems WHERE difficulty = ? ORDER BY problem_id";
        return queryProblems(sql, difficulty);
    }

    private List<Problem> queryProblems(String sql, String difficulty) {
        List<Problem> problems = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (difficulty != null) {
                ps.setString(1, difficulty);
            }

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Problem problem = new Problem();
                problem.setProblemId(rs.getInt("problem_id"));
                problem.setTitle(rs.getString("title"));
                problem.setDescription(rs.getString("description"));
                problem.setDifficulty(rs.getString("difficulty"));
                problem.setTimeLimit(rs.getInt("time_limit"));
                problem.setMemoryLimit(rs.getInt("memory_limit"));
                problems.add(problem);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return problems;
    }
}

