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
public class VideoSignatureResponse {
    private String signature;
    private Long timestamp;

    @JsonProperty("public_id")
    private String publicId;

    @JsonProperty("api_key")
    private String apiKey;

    @JsonProperty("cloud_name")
    private String cloudName;

    @JsonProperty("upload_url")
    private String uploadUrl;
}
