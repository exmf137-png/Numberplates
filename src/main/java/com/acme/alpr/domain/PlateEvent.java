package com.acme.alpr.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;

@Entity
@Table(name = "plate_event", indexes = {
        @Index(name = "idx_plate_ts", columnList = "plate, timestamp"),
        @Index(name = "idx_ts", columnList = "timestamp")
})
public class PlateEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String plate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventType type;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventSource source;

    @NotNull
    @Column(nullable = false)
    private OffsetDateTime timestamp;

    private String cameraId;

    private Double confidence;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPlate() { return plate; }
    public void setPlate(String plate) { this.plate = plate; }
    public EventType getType() { return type; }
    public void setType(EventType type) { this.type = type; }
    public EventSource getSource() { return source; }
    public void setSource(EventSource source) { this.source = source; }
    public OffsetDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(OffsetDateTime timestamp) { this.timestamp = timestamp; }
    public String getCameraId() { return cameraId; }
    public void setCameraId(String cameraId) { this.cameraId = cameraId; }
    public Double getConfidence() { return confidence; }
    public void setConfidence(Double confidence) { this.confidence = confidence; }
}

