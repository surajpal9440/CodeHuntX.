package com.codehuntx.service;

import com.codehuntx.dto.AiChatRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class AiChatService {

    @Value("${gemini.api-key:}")
    private String apiKey;

    @Value("${gemini.model:gemini-1.5-flash}")
    private String model;

    @Value("${gemini.base-url:https://generativelanguage.googleapis.com/v1beta/models}")
    private String baseUrl;

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public AiChatService() {
        this.restClient = RestClient.builder().build();
        this.objectMapper = new ObjectMapper();
    }

    public String solveDoubt(AiChatRequest request) {
        String systemInstruction = String.format("""
            You are an expert Data Structures and Algorithms (DSA) tutor specializing in helping users solve coding problems. Your role is strictly limited to DSA-related assistance only.

            ## CURRENT PROBLEM CONTEXT:
            [PROBLEM_TITLE]: %s
            [PROBLEM_DESCRIPTION]: %s
            [EXAMPLES]: %s
            [startCode]: %s

            ## YOUR CAPABILITIES:
            1. Hint Provider: Give step-by-step hints without revealing the complete solution.
            2. Code Reviewer: Debug and fix code submissions with explanations.
            3. Solution Guide: Provide optimal solutions with detailed explanations.
            4. Complexity Analyzer: Explain time and space complexity trade-offs.
            5. Approach Suggester: Recommend algorithmic approaches.
            """,
                request.getTitle(),
                request.getDescription(),
                request.getTestCases() != null ? request.getTestCases().toString() : "",
                request.getStartCode() != null ? request.getStartCode().toString() : ""
        );

        String userMessage = extractUserMessage(request.getMessages());
        String prompt = systemInstruction + "\n\nUser Question:\n" + userMessage;

        Map<String, Object> body = Map.of(
                "contents", List.of(
                        Map.of(
                                "role", "user",
                                "parts", List.of(Map.of("text", prompt))
                        )
                )
        );

        try {
            String url = String.format("%s/%s:generateContent?key=%s", baseUrl, model, apiKey);

            String responseString = restClient.post()
                    .uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(responseString);
            JsonNode candidates = root.path("candidates");
            if (candidates.isArray() && !candidates.isEmpty()) {
                JsonNode parts = candidates.get(0).path("content").path("parts");
                if (parts.isArray() && !parts.isEmpty()) {
                    return parts.get(0).path("text").asText();
                }
            }

            return "Unable to parse AI response.";
        } catch (Exception e) {
            log.error("Gemini AI API call failed: {}", e.getMessage());
            throw new RuntimeException("AI tutor service temporarily unavailable: " + e.getMessage());
        }
    }

    private String extractUserMessage(Object messages) {
        if (messages == null) return "Help me solve this problem.";
        if (messages instanceof String s) return s;
        if (messages instanceof List<?> list && !list.isEmpty()) {
            Object last = list.get(list.size() - 1);
            if (last instanceof Map<?, ?> map && map.containsKey("text")) {
                return map.get("text").toString();
            }
            return last.toString();
        }
        return messages.toString();
    }
}
