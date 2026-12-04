package com.business.streaming.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "videos")
@Data
public class Video {

    @Id
    private UUID id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(name = "source_key", nullable = false, unique = true,
        columnDefinition = "text")
    private String sourceKey;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "uploaded_at")
    private Instant uploadedAt;

    @Column(name = "encoding_job_id", columnDefinition = "text")
    private String encodingJobId;

    @Column(name = "hls_manifest_key", columnDefinition = "text")
    private String hlsManifestKey;

    public Video() {}

    public Video(UUID id, String title, String sourceKey) {
        this.id = id;
        this.title = title;
        this.sourceKey = sourceKey;
        this.status = "UPLOADING";
        this.createdAt = Instant.now();
    }

    public void markUploaded() {
        this.status = "UPLOADED";
        this.uploadedAt = Instant.now();
    }
}
