package com.business.streaming.dto;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public record VideoUploadResponse(
        UUID videoId,
        String uploadUrl,
        Map<String, List<String>> uploadHeaders
) {}
