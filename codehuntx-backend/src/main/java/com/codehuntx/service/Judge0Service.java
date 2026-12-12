package com.codehuntx.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.*;

@Slf4j
@Service
public class Judge0Service {

    @Value("${judge0.api-key:}")
    private String apiKey;

    @Value("${judge0.api-host:judge0-ce.p.rapidapi.com}")
    private String apiHost;

    @Value("${judge0.base-url:https://judge0-ce.p.rapidapi.com}")
    private String baseUrl;

    private final RestClient restClient;

    public Judge0Service() {
        this.restClient = RestClient.builder().build();
    }

    public static int getLanguageId(String language) {
        if (language == null) return 63;
        String lang = language.toLowerCase().trim();
        return switch (lang) {
            case "c++", "cpp" -> 54;
            case "java" -> 62;
            case "javascript", "js" -> 63;
            default -> 63;
        };
    }

    public static String encodeBase64(String value) {
        if (value == null) return "";
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    public static String decodeBase64(String value) {
        if (value == null || value.isEmpty()) return "";
        try {
            return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            return value; // If not base64 encoded, return as is
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SubmissionItem {
        @JsonProperty("language_id")
        private int languageId;

        @JsonProperty("source_code")
        private String sourceCode;

        @JsonProperty("stdin")
        private String stdin;

        @JsonProperty("expected_output")
        private String expectedOutput;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BatchTokenResponse {
        private String token;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BatchResultResponse {
        private List<Judge0Result> submissions;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Judge0Result {
        private String token;
        private Judge0Status status;

        @JsonProperty("status_id")
        private Integer statusId;

        private String stdout;
        private String stderr;

        @JsonProperty("compile_output")
        private String compileOutput;

        private String message;
        private String time;
        private Double memory;

        public int getEffectiveStatusId() {
            if (statusId != null) return statusId;
            if (status != null && status.getId() != null) return status.getId();
            return 0;
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Judge0Status {
        private Integer id;
        private String description;
    }

    public List<String> submitBatch(List<SubmissionItem> items) {
        // Wrap submissions in {"submissions": [...]}
        Map<String, Object> body = Map.of("submissions", items);

        List<BatchTokenResponse> response = restClient.post()
                .uri(baseUrl + "/submissions/batch?base64_encoded=true")
                .header("x-rapidapi-key", apiKey)
                .header("x-rapidapi-host", apiHost)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        if (response == null || response.isEmpty()) {
            return Collections.emptyList();
        }

        return response.stream().map(BatchTokenResponse::getToken).toList();
    }

    public List<Judge0Result> pollTokens(List<String> tokens) {
        if (tokens == null || tokens.isEmpty()) {
            return Collections.emptyList();
        }

        String joinedTokens = String.join(",", tokens);

        while (true) {
            try {
                BatchResultResponse response = restClient.get()
                        .uri(baseUrl + "/submissions/batch?tokens=" + joinedTokens + "&base64_encoded=true&fields=*")
                        .header("x-rapidapi-key", apiKey)
                        .header("x-rapidapi-host", apiHost)
                        .retrieve()
                        .body(BatchResultResponse.class);

                if (response != null && response.getSubmissions() != null && !response.getSubmissions().isEmpty()) {
                    boolean allFinished = response.getSubmissions().stream()
                            .allMatch(res -> res.getEffectiveStatusId() > 2); // > 2 means finished (3=Accepted, 4=Wrong, etc.)

                    if (allFinished) {
                        return response.getSubmissions();
                    }
                }

                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Judge0 polling interrupted", e);
            } catch (Exception e) {
                log.error("Error polling Judge0: {}", e.getMessage());
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException ignored) {}
            }
        }
    }
}
