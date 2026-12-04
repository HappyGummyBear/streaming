package com.business.streaming.controllers;

import com.business.streaming.dto.*;
import com.business.streaming.service.VideoUploadService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/videos")
public class VideoController {

    private final VideoUploadService videoUploadService;

    VideoController(VideoUploadService videoUploadService) {
        this.videoUploadService = videoUploadService;
    }

    @PostMapping("/upload")
    public ResponseEntity<VideoUploadResponse> uploadVideo(@Valid @RequestBody VideoUploadRequest videoUploadRequest){
        VideoUploadResponse videoUploadResponse = videoUploadService
                .createUpload(videoUploadRequest);

        return ResponseEntity.ok(videoUploadResponse);
    }

    @PostMapping("/{videoId}/upload-complete")
    public ResponseEntity<VideoUploadCompleteResponse> completeUpload(
            @PathVariable UUID videoId) {
        return ResponseEntity.ok(videoUploadService.completedUpload(videoId));
    }

    @GetMapping("/{videoId}/playback")
    public ResponseEntity<PlaybackUrlResponse> getPlaybackUrl(
            @PathVariable UUID videoId) {
        return ResponseEntity.ok(videoUploadService.getPlaybackUrl(videoId));
    }

    @GetMapping("/{videoId}/status")
    public ResponseEntity<VideoUploadStatusResponse>  getVideoStatus(@PathVariable UUID videoId){
        return ResponseEntity.ok(videoUploadService.getVideoUploadStatus(videoId));
    }
}
