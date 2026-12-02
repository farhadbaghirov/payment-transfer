package org.fintech.transfer.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RequestMapping("/banks")
@RestController
public class BankController {

    @GetMapping
    public List<Map<String, String>> getAllBanks() {
        return List.of(
                Map.of("code", "D1", "name", "Demo Bank One"),
                Map.of("code", "D2", "name", "Demo Bank Two")
        );
    }
}
