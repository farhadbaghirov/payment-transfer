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

class LimitsControllerTest extends BaseControllerTest {

    @Test
    @DisplayName("GET /limits returns 200 OK with body {minAmount: 1, maxAmount: 10000}")
    void limits() {
        //Act
        ResponseEntity<Map<String, Integer>> responseEntity = makeGetRequest("/limits", new ParameterizedTypeReference<Map<String, Integer>>() {
        });

        //Assert
        assertThat(responseEntity.getStatusCode(), is(equalTo(OK)));
        assertThat(responseEntity.getBody(), is(equalTo(Map.of("minAmount", 1, "maxAmount", 10000))));
    }
}
