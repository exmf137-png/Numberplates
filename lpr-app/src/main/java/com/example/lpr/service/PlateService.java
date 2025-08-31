package com.example.lpr.service;

import com.example.lpr.domain.PlateEvent;
import com.example.lpr.domain.StaySession;
import com.example.lpr.repo.PlateEventRepository;
import com.example.lpr.repo.StaySessionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PlateService {

    private final PlateEventRepository plateEventRepository;
    private final StaySessionRepository staySessionRepository;

    @Transactional
    public PlateEvent recordEvent(String plate, PlateEvent.EventType type, OffsetDateTime time, String source) {
        PlateEvent event = PlateEvent.builder()
                .plate(plate.trim().toUpperCase())
                .eventType(type)
                .eventTime(time == null ? OffsetDateTime.now() : time)
                .source(source)
                .build();
        PlateEvent saved = plateEventRepository.save(event);
        applyToSessions(saved);
        return saved;
    }

    @Transactional
    public PlateEvent recordAutoEvent(String plate, OffsetDateTime time, String source) {
        String normalized = plate.trim().toUpperCase();
        Optional<StaySession> open = staySessionRepository.findTopByPlateAndOpenTrueOrderByArrivalTimeAsc(normalized);
        PlateEvent.EventType inferred = open.isPresent() ? PlateEvent.EventType.DEPARTURE : PlateEvent.EventType.ARRIVAL;
        return recordEvent(normalized, inferred, time, source);
    }

    @Transactional
    protected void applyToSessions(PlateEvent event) {
        String normalizedPlate = event.getPlate();
        if (event.getEventType() == PlateEvent.EventType.ARRIVAL) {
            staySessionRepository.findTopByPlateAndOpenTrueOrderByArrivalTimeAsc(normalizedPlate)
                    .ifPresentOrElse(
                            existing -> { },
                            () -> {
                                StaySession session = StaySession.builder()
                                        .plate(normalizedPlate)
                                        .arrivalTime(event.getEventTime())
                                        .open(true)
                                        .build();
                                staySessionRepository.save(session);
                            }
                    );
        } else if (event.getEventType() == PlateEvent.EventType.DEPARTURE) {
            staySessionRepository.findTopByPlateAndOpenTrueOrderByArrivalTimeAsc(normalizedPlate)
                    .ifPresent(session -> {
                        session.setDepartureTime(event.getEventTime());
                        session.setOpen(false);
                        staySessionRepository.save(session);
                    });
        }
    }

    public List<PlateEvent> listEvents() {
        return plateEventRepository.findAll();
    }

    public List<StaySession> listOpenSessions() {
        return staySessionRepository.findByOpenTrueOrderByArrivalTimeAsc();
    }

    @Transactional
    public void deleteEvent(Long id) {
        plateEventRepository.findById(id).ifPresent(event -> {
            String plate = event.getPlate();
            plateEventRepository.deleteById(id);
            rebuildSessionsForPlate(plate);
        });
    }

    @Transactional
    public void rebuildSessionsForPlate(String plate) {
        String normalized = plate.trim().toUpperCase();
        staySessionRepository.findByPlateOrderByArrivalTimeDesc(normalized)
                .forEach(staySessionRepository::delete);
        List<PlateEvent> events = plateEventRepository.findByPlateOrderByEventTimeAsc(normalized);
        StaySession current = null;
        for (PlateEvent event : events) {
            if (event.getEventType() == PlateEvent.EventType.ARRIVAL) {
                if (current == null) {
                    current = StaySession.builder()
                            .plate(normalized)
                            .arrivalTime(event.getEventTime())
                            .open(true)
                            .build();
                }
            } else {
                if (current != null && current.isOpen()) {
                    current.setDepartureTime(event.getEventTime());
                    current.setOpen(false);
                    staySessionRepository.save(current);
                    current = null;
                }
            }
        }
        if (current != null) {
            staySessionRepository.save(current);
        }
    }
}

