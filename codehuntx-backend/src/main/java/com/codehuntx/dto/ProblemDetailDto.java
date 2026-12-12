package com.codehuntx.dto;

import com.codehuntx.model.HiddenTestCase;
import com.codehuntx.model.ReferenceSolution;
import com.codehuntx.model.StartCode;
import com.codehuntx.model.VisibilityTestCase;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProblemDetailDto {
    @JsonProperty("_id")
    private String id;

    private String title;

    private String description;

    @JsonProperty("Difficulty")
    private String difficulty;

    private String tags;

    private List<VisibilityTestCase> visibilityTestCases;

    private List<HiddenTestCase> hiddenTestCases;

    private List<StartCode> startCode;

    private List<ReferenceSolution> referenceSolution;

    private String problemCreator;

    private String secureUrl;

    private String thumbnailUrl;

    private Double duration;
}
