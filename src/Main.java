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
    }
}
