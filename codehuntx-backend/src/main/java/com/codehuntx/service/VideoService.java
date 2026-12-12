package com.codehuntx.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.codehuntx.dto.VideoSaveRequest;
import com.codehuntx.dto.VideoSignatureResponse;
import com.codehuntx.model.SolutionVideo;
import com.codehuntx.repository.ProblemRepository;
import com.codehuntx.repository.SolutionVideoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class VideoService {

    private final SolutionVideoRepository solutionVideoRepository;
    private final ProblemRepository problemRepository;

    @Value("${cloudinary.cloud-name:}")
    private String cloudName;

    @Value("${cloudinary.api-key:}")
    private String apiKey;

    @Value("${cloudinary.api-secret:}")
    private String apiSecret;

    private Cloudinary getCloudinary() {
        return new Cloudinary(ObjectUtils.asMap(
                "cloud_name", cloudName,
                "api_key", apiKey,
                "api_secret", apiSecret
        ));
    }

    public VideoSignatureResponse generateUploadSignature(String problemId, String userId) {
        if (problemId != null && !problemId.equals("new") && !problemRepository.existsById(problemId)) {
            throw new IllegalArgumentException("Problem not found");
        }

        long timestamp = System.currentTimeMillis() / 1000L;
        String folder = (problemId != null && !problemId.equals("new")) ? problemId : "temp_uploads";
        String publicId = String.format("leetcode-solutions/%s/%s_%d", folder, userId, timestamp);

        Map<String, Object> paramsToSign = new HashMap<>();
        paramsToSign.put("timestamp", timestamp);
        paramsToSign.put("public_id", publicId);

        String signature = getCloudinary().apiSignRequest(paramsToSign, apiSecret);
        String uploadUrl = String.format("https://api.cloudinary.com/v1_1/%s/video/upload", cloudName);

        return VideoSignatureResponse.builder()
                .signature(signature)
                .timestamp(timestamp)
                .publicId(publicId)
                .apiKey(apiKey)
                .cloudName(cloudName)
                .uploadUrl(uploadUrl)
                .build();
    }

    public SolutionVideo saveVideoMetadata(VideoSaveRequest request, String userId) {
        try {
            // Verify resource exists on Cloudinary
            Map resource = getCloudinary().api().resource(
                    request.getCloudinaryPublicId(),
                    ObjectUtils.asMap("resource_type", "video")
            );

            if (resource == null) {
                throw new IllegalArgumentException("Video not found on Cloudinary");
            }

            if (solutionVideoRepository.findByProblemIdAndUserIdAndCloudinaryPublicId(
                    request.getProblemId(), userId, request.getCloudinaryPublicId()).isPresent()) {
                throw new IllegalStateException("Video already exists for this problem");
            }

            Double duration = request.getDuration();
            if (resource.get("duration") != null) {
                duration = Double.valueOf(resource.get("duration").toString());
            }

            String thumbnailUrl = String.format("https://res.cloudinary.com/%s/video/upload/%s.jpg",
                    cloudName, request.getCloudinaryPublicId());

            SolutionVideo solutionVideo = SolutionVideo.builder()
                    .problemId(request.getProblemId())
                    .userId(userId)
                    .cloudinaryPublicId(request.getCloudinaryPublicId())
                    .secureUrl(request.getSecureUrl())
                    .thumbnailUrl(thumbnailUrl)
                    .duration(duration)
                    .build();

            return solutionVideoRepository.save(solutionVideo);
        } catch (Exception e) {
            log.error("Cloudinary resource verification failed: {}", e.getMessage());
            throw new RuntimeException("Failed to save video metadata: " + e.getMessage());
        }
    }

    public void deleteVideo(String problemId) {
        SolutionVideo video = solutionVideoRepository.findByProblemId(problemId)
                .orElseThrow(() -> new IllegalArgumentException("Video not found for problem: " + problemId));

        try {
            getCloudinary().uploader().destroy(
                    video.getCloudinaryPublicId(),
                    ObjectUtils.asMap("resource_type", "video", "invalidate", true)
            );
        } catch (Exception e) {
            log.warn("Cloudinary delete call failed: {}", e.getMessage());
        }

        solutionVideoRepository.deleteByProblemId(problemId);
    }
}
