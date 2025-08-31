package com.acme.alpr.ingest;

import com.acme.alpr.alpr.AlprProvider;
import com.acme.alpr.alpr.PlateDetection;
import com.acme.alpr.config.AlprProperties;
import com.acme.alpr.domain.EventSource;
import com.acme.alpr.service.EventService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
@ConditionalOnProperty(prefix = "alpr", name = "enabled", havingValue = "true", matchIfMissing = true)
public class CameraIngestScheduler {
    private static final Logger log = LoggerFactory.getLogger(CameraIngestScheduler.class);

    private final AlprProperties properties;
    private final AlprProvider alprProvider;
    private final EventService eventService;
    private final RestClient http;

    public CameraIngestScheduler(AlprProperties properties, AlprProvider alprProvider, EventService eventService) {
        this.properties = properties;
        this.alprProvider = alprProvider;
        this.eventService = eventService;
        this.http = RestClient.create();
    }

    @Scheduled(fixedDelayString = "${alpr.poll-interval:PT10S}")
    public void pollCameras() {
        for (AlprProperties.Camera camera : properties.getCameras()) {
            if (!camera.isEnabled()) continue;
            try {
                byte[] bytes = http.get().uri(camera.getSnapshotUrl()).retrieve().body(byte[].class);
                if (bytes == null || bytes.length == 0) continue;
                List<PlateDetection> detections = alprProvider.recognize(bytes);
                for (PlateDetection d : detections) {
                    eventService.recordEvent(d.getPlate(), EventSource.CAMERA, camera.getId(), d.getConfidence());
                }
            } catch (Exception e) {
                log.warn("Failed to ingest from camera {}: {}", camera.getId(), e.getMessage());
            }
        }
    }
}

