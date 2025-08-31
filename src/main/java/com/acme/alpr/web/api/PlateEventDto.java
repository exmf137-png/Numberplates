package com.acme.alpr.web.api;

import com.acme.alpr.domain.EventSource;
import com.acme.alpr.domain.EventType;
import com.acme.alpr.domain.PlateEvent;

import java.time.OffsetDateTime;

public class PlateEventDto {
    public Long id;
    public String plate;
    public EventType type;
    public EventSource source;
    public OffsetDateTime timestamp;
    public String cameraId;
    public Double confidence;

    public static PlateEventDto from(PlateEvent e) {
        PlateEventDto d = new PlateEventDto();
        d.id = e.getId();
        d.plate = e.getPlate();
        d.type = e.getType();
        d.source = e.getSource();
        d.timestamp = e.getTimestamp();
        d.cameraId = e.getCameraId();
        d.confidence = e.getConfidence();
        return d;
    }
}

