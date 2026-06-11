// 题目通过率统计
package entity;

import java.math.BigDecimal;

public class ProblemStatistics {
    private Long problemId;       // 对应视图中的 problem_id (BIGINT)
    private String title;         // 题目名称
    private String difficulty;    // 难度
    private Integer totalSubmit;  // 总提交数
    private Integer acceptedSubmit; // 通过数
    private BigDecimal passRate;  // 通过率 (视图中计算出的结果)

    // 构造方法
    public ProblemStatistics() {}

    // Getter 和 Setter 方法 (必须写，否则无法获取数据)
    public Long getProblemId() { return problemId; }
    public void setProblemId(Long problemId) { this.problemId = problemId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public Integer getTotalSubmit() { return totalSubmit; }
    public void setTotalSubmit(Integer totalSubmit) { this.totalSubmit = totalSubmit; }

    public Integer getAcceptedSubmit() { return acceptedSubmit; }
    public void setAcceptedSubmit(Integer acceptedSubmit) { this.acceptedSubmit = acceptedSubmit; }

    public BigDecimal getPassRate() { return passRate; }
    public void setPassRate(BigDecimal passRate) { this.passRate = passRate; }
}