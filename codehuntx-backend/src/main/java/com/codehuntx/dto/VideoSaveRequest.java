package com.codehuntx.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VideoSaveRequest {
    @NotBlank(message = "problemId is required")
    private String problemId;

    @NotBlank(message = "cloudinaryPublicId is required")
    private String cloudinaryPublicId;

    @NotBlank(message = "secureUrl is required")
    private String secureUrl;

    private Double duration;
}
