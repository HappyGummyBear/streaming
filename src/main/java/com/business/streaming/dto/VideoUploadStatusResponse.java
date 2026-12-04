package com.business.streaming.dto;

import java.util.UUID;

public record VideoUploadStatusResponse(
        UUID videoId,
        String status
) {}
