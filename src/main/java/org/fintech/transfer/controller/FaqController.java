package org.fintech.transfer.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class FaqController {

    @GetMapping("/faq")
    public List<Map<String, String>> faq() {
        return List.of(
                Map.of("question", "How long does a transfer take?", "answer", "Instantly."),
                Map.of("question", "Is there a fee?", "answer", "No.")
        );
    }
}
