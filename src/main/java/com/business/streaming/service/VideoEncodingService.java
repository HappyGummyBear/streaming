package com.business.streaming.service;

import com.business.streaming.entity.Video;
import com.business.streaming.repository.VideoRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.mediaconvert.MediaConvertClient;
import software.amazon.awssdk.services.mediaconvert.model.AudioDefaultSelection;
import software.amazon.awssdk.services.mediaconvert.model.AudioSelector;
import software.amazon.awssdk.services.mediaconvert.model.Job;
import software.amazon.awssdk.services.mediaconvert.model.OutputGroup;

import java.util.Map;
import java.util.UUID;

@Service
public class VideoEncodingService {

    private final VideoRepository videos;
    private final MediaConvertClient mediaConvertClient;
    private final String bucket;
    private final String template;
    private final String roleArn;

    public VideoEncodingService(
            VideoRepository videos,
            MediaConvertClient mediaConvertClient,
            @Value("${aws.s3.bucket-name}") String bucket,
            @Value("${aws.mediaconvert.template}") String template,
            @Value("${aws.mediaconvert.role-arn}") String roleArn) {
        this.videos = videos;
        this.mediaConvertClient = mediaConvertClient;
        this.bucket = bucket;
        this.template = template;
        this.roleArn = roleArn;
    }

    @Transactional
    public void advance(UUID videoId) {
        Video video = videos.findForUploadConfirmation(videoId).orElse(null);

        if (video == null) {
            return;
        }

        switch (video.getStatus()) {
            case "UPLOADED" -> submit(video);
            case "PROCESSING" -> refresh(video);
            default -> { }
        }
    }

    private void submit(Video video) {
        OutputGroup templateGroup = mediaConvertClient
                .getJobTemplate(request -> request.name(template))
                .jobTemplate().settings().outputGroups().get(0);

        String destination = "s3://" + bucket + "/hls/" + video.getId() + "/video";
        var groupSettings = templateGroup.outputGroupSettings();
        var hlsSettings = groupSettings.hlsGroupSettings().toBuilder()
                .destination(destination)
                .build();

        OutputGroup outputGroup = templateGroup.toBuilder()
                .outputGroupSettings(groupSettings.toBuilder()
                        .hlsGroupSettings(hlsSettings)
                                .build())
                        .build();

        Job job = mediaConvertClient.createJob(request -> request
                .jobTemplate(template)
                .role(roleArn)
                .clientRequestToken(video.getId().toString())
                .userMetadata(Map.of("videoId", video.getId().toString()))
                .settings(settings -> settings
                        .inputs(input -> input
                                .fileInput("s3://" + bucket + "/" + video.getSourceKey())
                                .audioSelectors(Map.of("Audio Selector 1",
                                        AudioSelector.builder()
                                                .defaultSelection(AudioDefaultSelection.DEFAULT)
                                                .build())))
                        .outputGroups(outputGroup)))
                .job();

        video.setEncodingJobId(job.id());
        video.setStatus("PROCESSING");
    }

    private void refresh(Video video) {
        Job job = mediaConvertClient.getJob(request -> request.id(video.getEncodingJobId())).job();

        switch (job.statusAsString()) {
            case "COMPLETE" -> {
                video.setHlsManifestKey("hls/" + video.getId() + "/video.m3u8");
                video.setStatus("READY");
            }
            case "ERROR", "CANCELED" -> video.setStatus("FAILED");
            default -> { }
        }
    }
}
