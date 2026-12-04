package com.business.streaming.service;

import com.business.streaming.dto.*;
import com.business.streaming.entity.Video;
import com.business.streaming.repository.VideoRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

@Service
public class VideoUploadService {

    private final S3Presigner presigner;
    private final String bucketName;
    private final VideoRepository videoRepository;
    private final S3Client s3Client;
    private final String cloudFrontBaseUrl;

    public VideoUploadService(
            S3Presigner presigner,
            @Value("${aws.s3.bucket-name}") String bucketName,
            VideoRepository videoRepository,
            S3Client s3Client,
            @Value("${aws.cloudfront.base-url}") String cloudFrontBaseUrl) {
        this.presigner = presigner;
        this.bucketName = bucketName;
        this.videoRepository = videoRepository;
        this.s3Client = s3Client;
        this.cloudFrontBaseUrl = cloudFrontBaseUrl;
    }

    @Transactional
    public VideoUploadResponse createUpload(VideoUploadRequest request) {
        UUID videoId = UUID.randomUUID();
        String objectKey = "source/" + videoId + "_" + ".mp4";

        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(objectKey)
                .contentType("video/mp4")
                .ifNoneMatch("*")
                .build();

        PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(15))
                .putObjectRequest(putObjectRequest)
                .build();

        PresignedPutObjectRequest signedRequest  =
                presigner.presignPutObject(presignRequest);

        Map<String, List<String>> uploadHeaders =
                new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

        uploadHeaders.putAll(signedRequest .signedHeaders());
        uploadHeaders.remove("Host");

        Video video = new Video(
                videoId,
                request.title().strip(),
                objectKey
        );

        videoRepository.save(video);

        return new VideoUploadResponse(
                videoId,
                signedRequest .url().toExternalForm(),
                uploadHeaders
        );
    }

    @Transactional
    public VideoUploadCompleteResponse completedUpload(UUID videoId) {
        Video video = videoRepository.findForUploadConfirmation(videoId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Video not found"));

        if (video.getUploadedAt() != null) {
            return new VideoUploadCompleteResponse(
                    video.getId(),
                    video.getStatus(),
                    video.getUploadedAt()
            );
        }

        HeadObjectResponse object;

        try {
            object = s3Client.headObject(HeadObjectRequest.builder()
                    .bucket(bucketName)
                    .key(video.getSourceKey())
                    .build());
        } catch (S3Exception e) {
            if (e.statusCode() == 404) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT, "Video has not been uploaded");
            }

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY, "Unable to verify the upload with S3", e);
        } catch (SdkClientException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY, "Unable to connect with S3", e);
        }

        if (object.contentLength() == 0
                || !"video/mp4".equalsIgnoreCase(object.contentType())) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY, "Expected a nonempty upload with content type video/mp4");
        }

        video.markUploaded();

        return new VideoUploadCompleteResponse(
                video.getId(),
                video.getStatus(),
                video.getUploadedAt()
        );
    }

    public PlaybackUrlResponse getPlaybackUrl(UUID videoId) {
        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Video not found"));

        String manifestKey = video.getHlsManifestKey();
        if (!"READY".equalsIgnoreCase(video.getStatus())
                || manifestKey == null || manifestKey.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Video is not ready for playback");
        }

        return new PlaybackUrlResponse(
                videoId.toString(),
                cloudFrontBaseUrl.replaceFirst("/+$", "") + "/" + manifestKey
        );
    }

    public VideoUploadStatusResponse getVideoUploadStatus(UUID videoId) {
        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Video not found"));

        return new VideoUploadStatusResponse(
                video.getId(), video.getStatus()
        );
    }
}
