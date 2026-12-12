package com.codehuntx.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiChatRequest {
    private Object messages;
    private String title;
    private String description;
    private Object testCases;
    private Object startCode;
}
