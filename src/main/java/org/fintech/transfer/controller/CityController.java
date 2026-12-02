package org.fintech.transfer.controller;

import lombok.RequiredArgsConstructor;
import org.fintech.transfer.service.CityService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequestMapping("/cities")
@RestController
@RequiredArgsConstructor
public class CityController {

    private final CityService cityService;

    @GetMapping
    public List<String> getCities() {
        return cityService.getCities();
    }
}
