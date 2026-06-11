package service;

import entity.Problem;
import mapper.ProblemMapper;

import java.util.List;

public class ProblemService {

    private final ProblemMapper mapper = new ProblemMapper();

    public void showAllProblems() {
        List<Problem> problems = mapper.findAll();
        printProblems("全部题目列表", problems);
    }

    public void showProblemsByDifficulty(String difficulty) {
        List<Problem> problems = mapper.findByDifficulty(difficulty);
        printProblems(difficulty + " 难度题目列表", problems);
    }

    private void printProblems(String title, List<Problem> problems) {
        System.out.println("\n===== " + title + " =====");
        System.out.println("题目ID\t标题\t难度\t时间限制(ms)\t内存限制(KB)");

        for (Problem problem : problems) {
            System.out.println(
                    problem.getProblemId() + "\t" +
                            problem.getTitle() + "\t" +
                            problem.getDifficulty() + "\t" +
                            problem.getTimeLimit() + "\t" +
                            problem.getMemoryLimit()
            );
        }

        if (problems.isEmpty()) {
            System.out.println("暂无题目数据。");
        }
    }
}

