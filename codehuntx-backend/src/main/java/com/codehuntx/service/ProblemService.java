package com.codehuntx.service;

import com.codehuntx.dto.ProblemDetailDto;
import com.codehuntx.dto.ProblemSummaryDto;
import com.codehuntx.model.Problem;
import com.codehuntx.model.ReferenceSolution;
import com.codehuntx.model.SolutionVideo;
import com.codehuntx.model.Submission;
import com.codehuntx.model.User;
import com.codehuntx.model.VisibilityTestCase;
import com.codehuntx.repository.ProblemRepository;
import com.codehuntx.repository.SolutionVideoRepository;
import com.codehuntx.repository.SubmissionRepository;
import com.codehuntx.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProblemService {

    private final ProblemRepository problemRepository;
    private final SolutionVideoRepository solutionVideoRepository;
    private final SubmissionRepository submissionRepository;
    private final UserRepository userRepository;
    private final Judge0Service judge0Service;

    public Problem createProblem(Problem problem, String adminUserId) {
        validateReferenceSolutions(problem);

        problem.setProblemCreator(adminUserId);
        return problemRepository.save(problem);
    }

    public Problem updateProblem(String id, Problem updateData) {
        Problem existing = problemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Problem not found with ID: " + id));

        if (updateData.getReferenceSolution() != null && !updateData.getReferenceSolution().isEmpty()) {
            validateReferenceSolutions(updateData);
        }

        if (updateData.getTitle() != null) existing.setTitle(updateData.getTitle());
        if (updateData.getDescription() != null) existing.setDescription(updateData.getDescription());
        if (updateData.getDifficulty() != null) existing.setDifficulty(updateData.getDifficulty());
        if (updateData.getTags() != null) existing.setTags(updateData.getTags());
        if (updateData.getVisibilityTestCases() != null) existing.setVisibilityTestCases(updateData.getVisibilityTestCases());
        if (updateData.getHiddenTestCases() != null) existing.setHiddenTestCases(updateData.getHiddenTestCases());
        if (updateData.getStartCode() != null) existing.setStartCode(updateData.getStartCode());
        if (updateData.getReferenceSolution() != null) existing.setReferenceSolution(updateData.getReferenceSolution());

        return problemRepository.save(existing);
    }

    public void deleteProblem(String id) {
        if (!problemRepository.existsById(id)) {
            throw new IllegalArgumentException("Problem not found with ID: " + id);
        }
        problemRepository.deleteById(id);
    }

    public List<ProblemSummaryDto> getAllProblems() {
        List<Problem> problems = problemRepository.findAll();
        return problems.stream()
                .map(p -> ProblemSummaryDto.builder()
                        .id(p.getId())
                        .title(p.getTitle())
                        .difficulty(p.getDifficulty())
                        .tags(p.getTags())
                        .build())
                .toList();
    }

    public ProblemDetailDto getProblemById(String id) {
        Problem problem = problemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Problem not found with ID: " + id));

        SolutionVideo video = solutionVideoRepository.findByProblemId(id).orElse(null);

        return ProblemDetailDto.builder()
                .id(problem.getId())
                .title(problem.getTitle())
                .description(problem.getDescription())
                .difficulty(problem.getDifficulty())
                .tags(problem.getTags())
                .visibilityTestCases(problem.getVisibilityTestCases())
                .hiddenTestCases(problem.getHiddenTestCases())
                .startCode(problem.getStartCode())
                .referenceSolution(problem.getReferenceSolution())
                .problemCreator(problem.getProblemCreator())
                .secureUrl(video != null ? video.getSecureUrl() : null)
                .thumbnailUrl(video != null ? video.getThumbnailUrl() : null)
                .duration(video != null ? video.getDuration() : null)
                .build();
    }

    public List<ProblemSummaryDto> getSolvedProblemsByUser(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        List<String> solvedIds = user.getProblemSolved();
        if (solvedIds == null || solvedIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<Problem> problems = problemRepository.findAllByIdIn(solvedIds);
        return problems.stream()
                .map(p -> ProblemSummaryDto.builder()
                        .id(p.getId())
                        .title(p.getTitle())
                        .difficulty(p.getDifficulty())
                        .tags(p.getTags())
                        .build())
                .toList();
    }

    public List<Submission> getSubmissionsForProblem(String problemId, String userId) {
        return submissionRepository.findByUserIdAndProblemIdOrderByCreatedAtDesc(userId, problemId);
    }

    private void validateReferenceSolutions(Problem problem) {
        if (problem.getReferenceSolution() == null || problem.getVisibilityTestCases() == null) {
            return;
        }

        for (ReferenceSolution refSol : problem.getReferenceSolution()) {
            int languageId = Judge0Service.getLanguageId(refSol.getLanguage());

            List<Judge0Service.SubmissionItem> items = new ArrayList<>();
            for (VisibilityTestCase tc : problem.getVisibilityTestCases()) {
                String stdin = tc.getTarget() != null && !tc.getTarget().isEmpty()
                        ? tc.getInput() + "\n" + tc.getTarget()
                        : tc.getInput();

                items.add(Judge0Service.SubmissionItem.builder()
                        .languageId(languageId)
                        .sourceCode(Judge0Service.encodeBase64(refSol.getCompleteCode()))
                        .stdin(Judge0Service.encodeBase64(stdin))
                        .expectedOutput(Judge0Service.encodeBase64(tc.getOutput()))
                        .build());
            }

            if (items.isEmpty()) continue;

            List<String> tokens = judge0Service.submitBatch(items);
            List<Judge0Service.Judge0Result> results = judge0Service.pollTokens(tokens);

            for (Judge0Service.Judge0Result res : results) {
                if (res.getEffectiveStatusId() != 3) {
                    String desc = res.getStatus() != null ? res.getStatus().getDescription() : "Error";
                    throw new IllegalArgumentException("Code Execution Failed: " + desc + ". Check reference solution for " + refSol.getLanguage());
                }
            }
        }
    }
}
