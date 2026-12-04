package com.business.streaming.dto;

public record PlaybackUrlResponse(
        String videoId,
        String playbackUrl
) {}
