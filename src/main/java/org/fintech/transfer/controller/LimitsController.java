package org.fintech.transfer.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class LimitsController {

    @GetMapping("/limits")
    public Map<String, Integer> limits() {
        return Map.of("minAmount", 1, "maxAmount", 10000);
    }
}
