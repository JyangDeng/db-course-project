package service;


import mapper.SubmissionMapper;

public class SubmissionService {

    SubmissionMapper mapper = new SubmissionMapper();

    // 提交代码
    public void submit(int userId, int problemId, String code, String language) {
        mapper.insertSubmission(userId, problemId, code, language);
    }

    // 查历史
    public void history(int userId) {
        mapper.getHistory(userId);
    }

    // 更新判题结果
    public void updateResult(int submissionId, String status, Integer runTime, Integer memoryUsed) {
        mapper.updateJudgementResult(submissionId, status, runTime, memoryUsed);
    }

    // 生成排行榜
    public void showRanking() {
        mapper.showRanking();
    }
}
