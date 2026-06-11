import service.SubmissionService;

public class Main {

    public static void main(String[] args) {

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
