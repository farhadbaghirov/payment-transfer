package org.fintech.transfer.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CityService {

    private static final List<String> CITIES = List.of(
            "Baku",
            "Ganja",
            "Sumgait",
            "Mingachevir",
            "Shirvan",
            "Nakhchivan",
            "Lankaran",
            "Shaki",
            "Yevlakh",
            "Gabala",
            "Quba",
            "Shamakhi",
            "Zagatala",
            "Shusha",
            "Khankendi"
    );

    public List<String> getCities() {
        return CITIES;
    }
}
