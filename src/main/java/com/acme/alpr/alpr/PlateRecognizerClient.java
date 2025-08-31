package com.acme.alpr.alpr;

import com.acme.alpr.config.AlprProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
@ConditionalOnProperty(prefix = "alpr.plate-recognizer", name = "enabled", havingValue = "true", matchIfMissing = true)
public class PlateRecognizerClient implements AlprProvider {
    private final RestClient restClient;
    private final AlprProperties properties;

    public PlateRecognizerClient(AlprProperties properties) {
        this.properties = properties;
        this.restClient = RestClient.builder()
                .baseUrl(properties.getPlateRecognizer().getApiUrl())
                .build();
    }

    @Override
    public List<PlateDetection> recognize(byte[] imageBytes) throws Exception {
        String apiKey = properties.getPlateRecognizer().getApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            return List.of();
        }

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("upload", new ByteArrayResourceWithFilename(imageBytes, "snapshot.jpg"));

        ResponseEntity<Map> response = restClient.post()
                .uri("")
                .header("Authorization", "Token " + apiKey)
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(body)
                .retrieve()
                .toEntity(Map.class);

        if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            return List.of();
        }

        Object resultsObj = response.getBody().get("results");
        List<PlateDetection> detections = new ArrayList<>();
        if (resultsObj instanceof List<?> results) {
            double minConf = properties.getPlateRecognizer().getMinConfidence();
            for (Object r : results) {
                if (r instanceof Map<?, ?> m) {
                    Object plate = m.get("plate");
                    Object score = m.get("score");
                    if (plate instanceof String p && score instanceof Number s) {
                        double conf = ((Number) score).doubleValue();
                        if (conf >= minConf) {
                            detections.add(new PlateDetection(p, conf));
                        }
                    }
                }
            }
        }
        return detections;
    }

    private static class ByteArrayResourceWithFilename extends org.springframework.core.io.ByteArrayResource {
        private final String filename;
        public ByteArrayResourceWithFilename(byte[] byteArray, String filename) {
            super(byteArray);
            this.filename = filename;
        }
        @Override
        public String getFilename() {
            return filename;
        }
    }
}

