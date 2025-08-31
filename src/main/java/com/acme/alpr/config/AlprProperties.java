package com.acme.alpr.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Configuration
@ConfigurationProperties(prefix = "alpr")
public class AlprProperties {

    private boolean enabled = true;
    private Duration pollInterval = Duration.ofSeconds(10);
    private int dedupSeconds = 15;

    private PlateRecognizer plateRecognizer = new PlateRecognizer();
    private List<Camera> cameras = new ArrayList<>();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Duration getPollInterval() {
        return pollInterval;
    }

    public void setPollInterval(Duration pollInterval) {
        this.pollInterval = pollInterval;
    }

    public int getDedupSeconds() {
        return dedupSeconds;
    }

    public void setDedupSeconds(int dedupSeconds) {
        this.dedupSeconds = dedupSeconds;
    }

    public PlateRecognizer getPlateRecognizer() {
        return plateRecognizer;
    }

    public void setPlateRecognizer(PlateRecognizer plateRecognizer) {
        this.plateRecognizer = plateRecognizer;
    }

    public List<Camera> getCameras() {
        return cameras;
    }

    public void setCameras(List<Camera> cameras) {
        this.cameras = cameras;
    }

    public static class PlateRecognizer {
        private boolean enabled = true;
        private String apiUrl = "https://api.platerecognizer.com/v1/plate-reader/";
        private String apiKey = "";
        private double minConfidence = 0.7;
        private int requestTimeoutMs = 5000;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getApiUrl() {
            return apiUrl;
        }

        public void setApiUrl(String apiUrl) {
            this.apiUrl = apiUrl;
        }

        public String getApiKey() {
            return apiKey;
        }

        public void setApiKey(String apiKey) {
            this.apiKey = apiKey;
        }

        public double getMinConfidence() {
            return minConfidence;
        }

        public void setMinConfidence(double minConfidence) {
            this.minConfidence = minConfidence;
        }

        public int getRequestTimeoutMs() {
            return requestTimeoutMs;
        }

        public void setRequestTimeoutMs(int requestTimeoutMs) {
            this.requestTimeoutMs = requestTimeoutMs;
        }
    }

    public static class Camera {
        private String id;
        private String snapshotUrl;
        private boolean enabled = true;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getSnapshotUrl() {
            return snapshotUrl;
        }

        public void setSnapshotUrl(String snapshotUrl) {
            this.snapshotUrl = snapshotUrl;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }
}

