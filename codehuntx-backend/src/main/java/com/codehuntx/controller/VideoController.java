package com.codehuntx.controller;

import com.codehuntx.dto.VideoSaveRequest;
import com.codehuntx.dto.VideoSignatureResponse;
import com.codehuntx.model.SolutionVideo;
import com.codehuntx.security.UserPrincipal;
import com.codehuntx.service.VideoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/video")
@RequiredArgsConstructor
public class VideoController {

    private final VideoService videoService;

    @GetMapping("/create/{problemId}")
    public ResponseEntity<VideoSignatureResponse> generateUploadSignature(@PathVariable String problemId,
                                                                          @AuthenticationPrincipal UserPrincipal userPrincipal) {
        VideoSignatureResponse response = videoService.generateUploadSignature(problemId, userPrincipal.getId());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/save")
    public ResponseEntity<Map<String, Object>> saveVideoMetadata(@Valid @RequestBody VideoSaveRequest request,
                                                                 @AuthenticationPrincipal UserPrincipal userPrincipal) {
        SolutionVideo video = videoService.saveVideoMetadata(request, userPrincipal.getId());
        Map<String, Object> response = Map.of(
                "message", "Video solution saved successfully",
                "videoSolution", Map.of(
                        "id", video.getId(),
                        "thumbnailUrl", video.getThumbnailUrl() != null ? video.getThumbnailUrl() : "",
                        "duration", video.getDuration() != null ? video.getDuration() : 0.0,
                        "uploadedAt", video.getCreatedAt() != null ? video.getCreatedAt() : ""
                )
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/delete/{problemId}")
    public ResponseEntity<Map<String, String>> deleteVideo(@PathVariable String problemId) {
        videoService.deleteVideo(problemId);
        return ResponseEntity.ok(Map.of("message", "Video deleted successfully"));
    }
}
