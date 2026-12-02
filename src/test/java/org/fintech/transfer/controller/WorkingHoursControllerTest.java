package org.fintech.transfer.controller;

import org.fintech.transfer.util.BaseControllerTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.springframework.http.HttpStatus.OK;

class WorkingHoursControllerTest extends BaseControllerTest {

    @Test
    @DisplayName("GET /working-hours returns 200 OK with weekly support working hours")
    void workingHours() {
        //Act
        ResponseEntity<Map<String, Object>> responseEntity = makeGetRequest("/working-hours", new ParameterizedTypeReference<Map<String, Object>>() {
        });

        //Assert
        assertThat(responseEntity.getStatusCode(), is(equalTo(OK)));
        assertThat(responseEntity.getBody(), is(equalTo(expectedWorkingHours())));
    }

    private Map<String, Object> expectedWorkingHours() {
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
