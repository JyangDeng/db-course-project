package entity;

import java.math.BigDecimal;

/**
 * 题目通过率统计，对应 problem_statistics_view 视图。
 */
public class ProblemStatistics {

    private int problemId;
    private String title;
    private String difficulty;
    private int totalSubmit;
    private int acceptedSubmit;
    private BigDecimal passRate;

    public int getProblemId() {
        return problemId;
    }

    public void setProblemId(int problemId) {
        this.problemId = problemId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public int getTotalSubmit() {
        return totalSubmit;
    }

    public void setTotalSubmit(int totalSubmit) {
        this.totalSubmit = totalSubmit;
    }

    public int getAcceptedSubmit() {
        return acceptedSubmit;
    }

    public void setAcceptedSubmit(int acceptedSubmit) {
        this.acceptedSubmit = acceptedSubmit;
    }

    public BigDecimal getPassRate() {
        return passRate;
    }

    public void setPassRate(BigDecimal passRate) {
        this.passRate = passRate;
    }

    @Override
    public String toString() {
        return "ProblemStatistics{problemId=" + problemId
                + ", title='" + title + '\''
                + ", totalSubmit=" + totalSubmit
                + ", acceptedSubmit=" + acceptedSubmit
                + ", passRate=" + passRate
                + '}';
    }
}
