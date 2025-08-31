package com.acme.alpr.web.ui;

import com.acme.alpr.service.EventService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class UiController {
    private final EventService service;
    public UiController(EventService service) { this.service = service; }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("events", service.listRecent(200));
        return "index";
    }
}

