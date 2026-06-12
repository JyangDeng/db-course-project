import entity.User;
import service.ProblemService;
import service.UserService;

public class Main {

    public static void main(String[] args) {
        UserService userService = new UserService();
        ProblemService problemService = new ProblemService();

        // 1. 用户注册
        userService.register("linketong", "123456", "student");

        // 2. 用户登录
        User loginUser = userService.login("linketong", "123456");

        if (loginUser != null) {
            System.out.println("当前登录用户：" + loginUser.getUsername());
        }

        // 3. 浏览全部题目列表
        problemService.showAllProblems();

        // 4. 按难度浏览题目列表
        problemService.showProblemsByDifficulty("Easy");

        SubmissionService service = new SubmissionService();

        // 1. 提交代码
        service.submit(
                1,
                1,
                "print('hello world')",
                "Python"
        );

        // 2. 查询历史
        service.history(1);

        // 3. 更新判题结果
        service.updateResult(1, "Accepted", 120, 2560);
        
        // 4. 生成排行榜
        service.showRanking();

        //实例化Mapper,调用方法获取题目统计数据
        ProblemStatisticsMapper statsMapper = new ProblemStatisticsMapper();

        // 获取数据
        List<ProblemStatistics> allStats = statsMapper.getAllStatistics();

        // 打印测试一下
        for (ProblemStatistics s : allStats) {
            System.out.println("题目：" + s.getTitle() + " | 通过率：" + s.getPassRate());
        }
    }
}
