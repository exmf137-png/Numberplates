package com.example.lpr.web;

import com.example.lpr.domain.PlateEvent;
import com.example.lpr.domain.StaySession;
import com.example.lpr.service.PlateService;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.List;

@Controller
@Validated
@RequiredArgsConstructor
public class PlateController {

    private final PlateService plateService;

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("events", plateService.listEvents());
        model.addAttribute("openSessions", plateService.listOpenSessions());
        return "index";
    }

    @PostMapping("/api/events")
    @ResponseBody
    public PlateEvent createEvent(
            @RequestParam @NotBlank String plate,
            @RequestParam PlateEvent.EventType type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime time,
            @RequestParam(required = false) String source
    ) {
        return plateService.recordEvent(plate, type, time, source == null ? "manual" : source);
    }

    @PostMapping("/api/events/auto")
    @ResponseBody
    public PlateEvent createAutoEvent(
            @RequestParam @NotBlank String plate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime time,
            @RequestParam(required = false) String source
    ) {
        return plateService.recordAutoEvent(plate, time, source == null ? "camera" : source);
    }

    @DeleteMapping("/api/events/{id}")
    @ResponseBody
    public void deleteEvent(@PathVariable Long id) {
        plateService.deleteEvent(id);
    }

    @GetMapping("/api/events")
    @ResponseBody
    public List<PlateEvent> getEvents() {
        return plateService.listEvents();
    }

    @GetMapping("/api/sessions/open")
    @ResponseBody
    public List<StaySession> getOpenSessions() {
        return plateService.listOpenSessions();
    }
}

