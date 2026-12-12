package com.codehuntx.controller;

import com.codehuntx.dto.ProblemDetailDto;
import com.codehuntx.dto.ProblemSummaryDto;
import com.codehuntx.model.Problem;
import com.codehuntx.model.Submission;
import com.codehuntx.security.UserPrincipal;
import com.codehuntx.service.ProblemService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/problem")
@RequiredArgsConstructor
public class ProblemController {

    private final ProblemService problemService;

    @PostMapping("/create")
    public ResponseEntity<String> createProblem(@RequestBody Problem problem,
                                                @AuthenticationPrincipal UserPrincipal userPrincipal) {
        problemService.createProblem(problem, userPrincipal.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body("Problem Saved Successfully");
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Problem> updateProblem(@PathVariable String id,
                                                 @RequestBody Problem problem) {
        Problem updated = problemService.updateProblem(id, problem);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteProblem(@PathVariable String id) {
        problemService.deleteProblem(id);
        return ResponseEntity.ok("Successfully Deleted");
    }

    @GetMapping("/problemById/{id}")
    public ResponseEntity<ProblemDetailDto> getProblemById(@PathVariable String id) {
        ProblemDetailDto detail = problemService.getProblemById(id);
        return ResponseEntity.ok(detail);
    }

    @GetMapping("/getAllProblem")
    public ResponseEntity<List<ProblemSummaryDto>> getAllProblems() {
        List<ProblemSummaryDto> list = problemService.getAllProblems();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/problemSolvedByUser")
    public ResponseEntity<List<ProblemSummaryDto>> getSolvedProblems(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        List<ProblemSummaryDto> list = problemService.getSolvedProblemsByUser(userPrincipal.getId());
        return ResponseEntity.ok(list);
    }

    @GetMapping("/submittedProblem/{id}")
    public ResponseEntity<List<Submission>> getSubmissions(@PathVariable String id,
                                                           @AuthenticationPrincipal UserPrincipal userPrincipal) {
        List<Submission> list = problemService.getSubmissionsForProblem(id, userPrincipal.getId());
        return ResponseEntity.ok(list);
    }
}
