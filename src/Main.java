import entity.ProblemStatistics;
import entity.User;
import mapper.ProblemStatisticsMapper;
import service.ProblemService;
import service.SubmissionService;
import service.UserService;

import java.util.List;

/**
 * 演示入口：注册/登录 → 题目浏览 → 提交 → 历史 → 判题回写 → 排行榜 → 通过率统计。
 *
 * <p>运行前请先执行 {@code sql/create.sql} 与 {@code sql/init.sql}，
 * 并设置环境变量 OJ_DB_PASSWORD（见 README）。
 */
public class Main {

    public static void main(String[] args) {

        UserService userService = new UserService();
        ProblemService problemService = new ProblemService();
        SubmissionService submissionService = new SubmissionService();

        // ============ 1. 登录，账号不存在则先注册 ============
        String username = "demo01";
        String password = "123456";

        User loginUser = userService.login(username, password);
        if (loginUser == null) {
            userService.register(username, password, "student");
            loginUser = userService.login(username, password);
        }

        if (loginUser == null) {
            System.out.println("登录失败，演示终止。请确认已执行 sql/create.sql 与 sql/init.sql。");
            return;
        }
        System.out.println("当前登录用户：" + loginUser.getUsername()
                + "（user_id=" + loginUser.getUserId() + ", role=" + loginUser.getRole() + "）");

        // ============ 2. 浏览题目 ============
        problemService.showAllProblems();
        problemService.showProblemsByDifficulty("Easy");

        // ============ 3. 提交代码，拿回真实 submission_id ============
        long submissionId = submissionService.submit(
                loginUser.getUserId(),
                1,
                "print('hello world')",
                "Python"
        );
        System.out.println("提交成功，submission_id=" + submissionId);

        // ============ 4. 提交历史 ============
        submissionService.history(loginUser.getUserId());

        // ============ 5. 回写判题结果 ============
        boolean updated = submissionService.updateResult(submissionId, "Accepted", 120, 2560);
        if (!updated) {
            System.out.println("未找到 submission_id=" + submissionId);
        }

        // ============ 6. 排行榜 ============
        submissionService.showRanking();

        // ============ 7. 题目通过率（读视图） ============
        List<ProblemStatistics> stats = new ProblemStatisticsMapper().getAllStatistics();

        System.out.println("\n===== 题目通过率 =====");
        if (stats.isEmpty()) {
            System.out.println("暂无统计数据。");
        }
        for (ProblemStatistics s : stats) {
            System.out.println(
                    s.getProblemId() + "\t"
                            + s.getTitle() + "\t"
                            + s.getAcceptedSubmit() + "/" + s.getTotalSubmit() + "\t"
                            + s.getPassRate()
            );
        }
    }
}
