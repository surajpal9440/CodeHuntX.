package com.codehuntx.controller;

import com.codehuntx.dto.CodeExecutionRequest;
import com.codehuntx.dto.RunCodeResponse;
import com.codehuntx.dto.SubmitCodeResponse;
import com.codehuntx.security.UserPrincipal;
import com.codehuntx.service.SubmissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/submission")
@RequiredArgsConstructor
public class SubmissionController {

    private final SubmissionService submissionService;

    @PostMapping("/run/{id}")
    public ResponseEntity<RunCodeResponse> runCode(@PathVariable String id,
                                                   @Valid @RequestBody CodeExecutionRequest request) {
        RunCodeResponse response = submissionService.runCode(id, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/submit/{id}")
    public ResponseEntity<SubmitCodeResponse> submitCode(@PathVariable String id,
                                                         @AuthenticationPrincipal UserPrincipal userPrincipal,
                                                         @Valid @RequestBody CodeExecutionRequest request) {
        SubmitCodeResponse response = submissionService.submitCode(id, userPrincipal.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
