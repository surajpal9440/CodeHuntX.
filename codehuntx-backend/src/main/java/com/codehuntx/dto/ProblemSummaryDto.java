package com.codehuntx.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProblemSummaryDto {
    @JsonProperty("_id")
    private String id;

    private String title;

    @JsonProperty("Difficulty")
    private String difficulty;

    private String tags;
}
