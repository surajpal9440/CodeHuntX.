package com.codehuntx.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "submissions")
public class Submission {

    @Id
    @JsonProperty("_id")
    private String id;

    private String userId;

    private String problemId;

    private String code;

    private String language; // "javascript", "c++", "java"

    @Builder.Default
    private List<HiddenTestCase> hiddenTestCases = new ArrayList<>();

    @Builder.Default
    private String status = "pending"; // "pending", "accepted", "wrong", "error"

    @Builder.Default
    private Double runtime = 0.0; // milliseconds or seconds

    @Builder.Default
    private Double memory = 0.0; // kB

    @Builder.Default
    private String errorMessage = "";

    @Builder.Default
    private Integer testCasesPassed = 0;

    @Builder.Default
    private Integer testCasesTotal = 0;

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;
}
