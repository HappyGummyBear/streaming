package com.business.streaming.component;

import com.business.streaming.repository.VideoRepository;
import com.business.streaming.service.VideoEncodingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class VideoEncodingWorker {

    private static final Logger log = LoggerFactory.getLogger(VideoEncodingWorker.class);

    private final VideoRepository videos;
    private final VideoEncodingService encoding;

    public VideoEncodingWorker(VideoRepository videos, VideoEncodingService encoding) {
        this.videos = videos;
        this.encoding = encoding;
    }

    @Scheduled(fixedDelay = 10_000)
    public void processVideos() {
        for (UUID videoId : videos.findVideosAwaitingEncoding()) {
            try{
                encoding.advance(videoId);
            } catch (RuntimeException exception) {
                log.warn("Error processing video encoding {}", videoId, exception);
            }
        }
    }
}
