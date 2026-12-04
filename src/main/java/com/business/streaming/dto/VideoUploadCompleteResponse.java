package com.business.streaming.dto;

import java.time.Instant;
import java.util.UUID;

public record VideoUploadCompleteResponse(
        UUID videoId,
        String status,
        Instant uploadedAt
) {}
