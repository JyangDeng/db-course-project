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
}
