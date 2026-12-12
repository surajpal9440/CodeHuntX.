package com.codehuntx.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubmitCodeResponse {
    private boolean accepted;
    private Integer totalTestCases;
    private Integer passedTestCases;
    private Double runtime;
    private Double memory;
}
