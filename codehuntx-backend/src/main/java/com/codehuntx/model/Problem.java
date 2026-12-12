package com.codehuntx.model;

import com.fasterxml.jackson.annotation.JsonAlias;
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
@Document(collection = "problems")
public class Problem {

    @Id
    @JsonProperty("_id")
    private String id;

    private String title;

    private String description;

    @JsonProperty("Difficulty")
    @JsonAlias({"difficulty", "Difficulty"})
    private String difficulty; // "easy", "medium", "hard"

    private String tags; // "array", "linkedList", "graph", "tree", "dp"

    @Builder.Default
    private List<VisibilityTestCase> visibilityTestCases = new ArrayList<>();

    @Builder.Default
    private List<HiddenTestCase> hiddenTestCases = new ArrayList<>();

    @Builder.Default
    private List<StartCode> startCode = new ArrayList<>();

    @Builder.Default
    private List<ReferenceSolution> referenceSolution = new ArrayList<>();

    private String problemCreator; // Admin User ID

    @CreatedDate
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;
}
