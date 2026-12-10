package service;

import mapper.SubmissionMapper;

/**
 * 提交相关的业务逻辑层。
 */
public class SubmissionService {

    private final SubmissionMapper mapper = new SubmissionMapper();

    /**
     * 提交代码。
     *
     * @return 新生成的 submission_id
     */
    public long submit(int userId, int problemId, String code, String language) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("提交失败：代码不能为空");
        }
        if (language == null || language.trim().isEmpty()) {
            throw new IllegalArgumentException("提交失败：语言不能为空");
        }
        return mapper.insertSubmission(userId, problemId, code, language.trim());
    }

    public void history(int userId) {
        mapper.printHistory(userId);
    }

    /**
     * 回写判题结果。
     *
     * @return 是否命中记录
     */
    public boolean updateResult(long submissionId, String status,
                                Integer execTimeMs, Integer memoryKb) {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("判题结果不能为空");
        }
        return mapper.updateJudgementResult(submissionId, status.trim(), execTimeMs, memoryKb);
    }

    public void showRanking() {
        mapper.showRanking();
    }
}
