package com.codehuntx.service;

import com.codehuntx.dto.CodeExecutionRequest;
import com.codehuntx.dto.RunCodeResponse;
import com.codehuntx.dto.SubmitCodeResponse;
import com.codehuntx.model.HiddenTestCase;
import com.codehuntx.model.Problem;
import com.codehuntx.model.Submission;
import com.codehuntx.model.User;
import com.codehuntx.model.VisibilityTestCase;
import com.codehuntx.repository.ProblemRepository;
import com.codehuntx.repository.SubmissionRepository;
import com.codehuntx.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SubmissionService {

    private final ProblemRepository problemRepository;
    private final SubmissionRepository submissionRepository;
    private final UserRepository userRepository;
    private final Judge0Service judge0Service;

    public RunCodeResponse runCode(String problemId, CodeExecutionRequest request) {
        Problem problem = problemRepository.findById(problemId)
                .orElseThrow(() -> new IllegalArgumentException("Problem not found"));

        List<VisibilityTestCase> visibleTests = problem.getVisibilityTestCases();
        if (visibleTests == null || visibleTests.isEmpty()) {
            throw new IllegalArgumentException("No visible test cases found for this problem");
        }

        int languageId = Judge0Service.getLanguageId(request.getLanguage());

        List<Judge0Service.SubmissionItem> items = new ArrayList<>();
        for (VisibilityTestCase tc : visibleTests) {
            String stdin = tc.getTarget() != null && !tc.getTarget().isEmpty()
                    ? tc.getInput() + "\n" + tc.getTarget()
                    : tc.getInput();

            items.add(Judge0Service.SubmissionItem.builder()
                    .languageId(languageId)
                    .sourceCode(Judge0Service.encodeBase64(request.getCode()))
                    .stdin(Judge0Service.encodeBase64(stdin))
                    .expectedOutput(Judge0Service.encodeBase64(tc.getOutput()))
                    .build());
        }

        List<String> tokens = judge0Service.submitBatch(items);
        List<Judge0Service.Judge0Result> results = judge0Service.pollTokens(tokens);

        boolean success = true;
        double runtime = 0.0;
        double memory = 0.0;
        String errorMessage = null;

        for (Judge0Service.Judge0Result res : results) {
            if (res.getEffectiveStatusId() == 3) {
                if (res.getTime() != null) {
                    try {
                        runtime += Double.parseDouble(res.getTime());
                    } catch (NumberFormatException ignored) {}
                }
                if (res.getMemory() != null) {
                    memory = Math.max(memory, res.getMemory());
                }
            } else {
                success = false;
                errorMessage = res.getStderr() != null ? Judge0Service.decodeBase64(res.getStderr())
                        : (res.getCompileOutput() != null ? Judge0Service.decodeBase64(res.getCompileOutput()) : "Unknown error");
            }
        }

        return RunCodeResponse.builder()
                .success(success)
                .testCases(new ArrayList<>(results))
                .runtime(runtime)
                .memory(memory)
                .error(errorMessage)
                .build();
    }

    public SubmitCodeResponse submitCode(String problemId, String userId, CodeExecutionRequest request) {
        Problem problem = problemRepository.findById(problemId)
                .orElseThrow(() -> new IllegalArgumentException("Problem not found"));

        List<HiddenTestCase> hiddenTests = problem.getHiddenTestCases();
        if (hiddenTests == null || hiddenTests.isEmpty()) {
            throw new IllegalArgumentException("No hidden test cases found for this problem");
        }

        Submission submission = Submission.builder()
                .userId(userId)
                .problemId(problemId)
                .code(request.getCode())
                .language(request.getLanguage())
                .status("pending")
                .testCasesPassed(0)
                .testCasesTotal(hiddenTests.size())
                .build();
        submission = submissionRepository.save(submission);

        int languageId = Judge0Service.getLanguageId(request.getLanguage());

        List<Judge0Service.SubmissionItem> items = new ArrayList<>();
        for (HiddenTestCase tc : hiddenTests) {
            items.add(Judge0Service.SubmissionItem.builder()
                    .languageId(languageId)
                    .sourceCode(Judge0Service.encodeBase64(request.getCode()))
                    .stdin(Judge0Service.encodeBase64(tc.getInput()))
                    .expectedOutput(Judge0Service.encodeBase64(tc.getOutput()))
                    .build());
        }

        List<String> tokens = judge0Service.submitBatch(items);
        List<Judge0Service.Judge0Result> results = judge0Service.pollTokens(tokens);

        int passed = 0;
        double runtime = 0.0;
        double memory = 0.0;
        String status = "accepted";
        String errorMessage = null;

        for (Judge0Service.Judge0Result res : results) {
            if (res.getEffectiveStatusId() == 3) {
                passed++;
                if (res.getTime() != null) {
                    try {
                        runtime += Double.parseDouble(res.getTime());
                    } catch (NumberFormatException ignored) {}
                }
                if (res.getMemory() != null) {
                    memory = Math.max(memory, res.getMemory());
                }
            } else {
                status = res.getEffectiveStatusId() == 4 ? "wrong" : "error";
                errorMessage = res.getStderr() != null ? Judge0Service.decodeBase64(res.getStderr())
                        : (res.getCompileOutput() != null ? Judge0Service.decodeBase64(res.getCompileOutput()) : "Execution error");
            }
        }

        submission.setStatus(status);
        submission.setTestCasesPassed(passed);
        submission.setRuntime(runtime);
        submission.setMemory(memory);
        submission.setErrorMessage(errorMessage);
        submissionRepository.save(submission);

        if ("accepted".equals(status)) {
            User user = userRepository.findById(userId).orElse(null);
            if (user != null) {
                if (user.getProblemSolved() == null) {
                    user.setProblemSolved(new ArrayList<>());
                }
                if (!user.getProblemSolved().contains(problemId)) {
                    user.getProblemSolved().add(problemId);
                    userRepository.save(user);
                }
            }
        }

        return SubmitCodeResponse.builder()
                .accepted("accepted".equals(status))
                .totalTestCases(hiddenTests.size())
                .passedTestCases(passed)
                .runtime(runtime)
                .memory(memory)
                .build();
    }
}
