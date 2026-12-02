package org.fintech.transfer.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class WorkingHoursController {

    @GetMapping("/working-hours")
    public Map<String, Object> workingHours() {
        return Map.of(
                "Monday", Map.of("open", "09:00", "close", "18:00"),
                "Tuesday", Map.of("open", "09:00", "close", "18:00"),
                "Wednesday", Map.of("open", "09:00", "close", "18:00"),
                "Thursday", Map.of("open", "09:00", "close", "18:00"),
                "Friday", Map.of("open", "09:00", "close", "18:00"),
                "Saturday", Map.of("closed", true),
                "Sunday", Map.of("closed", true)
        );
    }
}
