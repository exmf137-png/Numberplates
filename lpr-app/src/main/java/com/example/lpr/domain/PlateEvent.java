package com.example.lpr.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "plate_event")
public class PlateEvent {

    public enum EventType {
        ARRIVAL, DEPARTURE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "plate", nullable = false, length = 32)
    private String plate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 16)
    private EventType eventType;

    @NotNull
    @Column(name = "event_time", nullable = false)
    private OffsetDateTime eventTime;

    @Column(name = "source", length = 64)
    private String source; // camera id, manual, etc.
}

