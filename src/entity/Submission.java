package entity;

import java.time.LocalDateTime;

public class Submission {
    public int submissionId;
    public int userId;
    public int problemId;
    public String code;
    public String language;
    public String status;
    public LocalDateTime submittedAt;
}
