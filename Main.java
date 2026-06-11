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

        // 3. 更新判题结果
        service.updateResult(1, "Accepted", 120, 2560);
        
        // 4. 生成排行榜
        service.showRanking();
    }
}