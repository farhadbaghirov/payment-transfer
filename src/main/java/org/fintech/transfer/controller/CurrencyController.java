package org.fintech.transfer.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class CurrencyController {

    @GetMapping("/currencies")
    public List<String> getCurrencies() {
        return List.of("AZN", "EUR", "USD");
    }
}
