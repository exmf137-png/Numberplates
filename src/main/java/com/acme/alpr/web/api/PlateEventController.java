package com.acme.alpr.web.api;

import com.acme.alpr.domain.EventSource;
import com.acme.alpr.domain.PlateEvent;
import com.acme.alpr.service.EventService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
@Validated
public class PlateEventController {
    private final EventService service;
    public PlateEventController(EventService service) { this.service = service; }

    @GetMapping
    public List<PlateEventDto> list(@RequestParam(defaultValue = "100") int limit) {
        return service.listRecent(limit).stream().map(PlateEventDto::from).toList();
    }

    @PostMapping
    public PlateEventDto add(@RequestParam @NotBlank String plate) {
        PlateEvent e = service.recordEvent(plate, EventSource.MANUAL, null, null);
        return PlateEventDto.from(e);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

