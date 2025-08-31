package com.acme.alpr.service;

import com.acme.alpr.config.AlprProperties;
import com.acme.alpr.domain.EventSource;
import com.acme.alpr.domain.EventType;
import com.acme.alpr.domain.PlateEvent;
import com.acme.alpr.repo.PlateEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Service
public class EventService {
    private final PlateEventRepository repository;
    private final AlprProperties properties;

    public EventService(PlateEventRepository repository, AlprProperties properties) {
        this.repository = repository;
        this.properties = properties;
    }

    @Transactional
    public PlateEvent recordEvent(String plate, EventSource source, String cameraId, Double confidence) {
        String normalizedPlate = normalizePlate(plate);
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        // Deduplicate if same plate seen very recently
        List<PlateEvent> recent = repository.findRecentByPlate(normalizedPlate, now.minusSeconds(properties.getDedupSeconds()));
        if (!recent.isEmpty()) {
            return recent.get(0);
        }

        EventType type = computeNextType(normalizedPlate);
        PlateEvent evt = new PlateEvent();
        evt.setPlate(normalizedPlate);
        evt.setType(type);
        evt.setSource(source);
        evt.setTimestamp(now);
        evt.setCameraId(cameraId);
        evt.setConfidence(confidence);
        return repository.save(evt);
    }

    public List<PlateEvent> listRecent(int limit) {
        return repository.findAll().stream()
                .sorted((a, b) -> b.getTimestamp().compareTo(a.getTimestamp()))
                .limit(limit)
                .toList();
    }

    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    public List<PlateEvent> historyForPlate(String plate) {
        return repository.findByPlateOrderByTimestampDesc(normalizePlate(plate));
    }

    private String normalizePlate(String plate) {
        return plate == null ? null : plate.replaceAll("\\s+", "").toUpperCase();
    }

    private EventType computeNextType(String normalizedPlate) {
        List<PlateEvent> history = repository.findByPlateOrderByTimestampDesc(normalizedPlate);
        if (history.isEmpty()) {
            return EventType.ARRIVAL;
        }
        return history.get(0).getType() == EventType.ARRIVAL ? EventType.DEPARTURE : EventType.ARRIVAL;
    }
}

