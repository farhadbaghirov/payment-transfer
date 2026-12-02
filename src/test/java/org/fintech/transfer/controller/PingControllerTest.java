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

class PingControllerTest extends BaseControllerTest {

    @Test
    @DisplayName("GET /ping returns 200 OK with body {status: ok}")
    void ping() {
        //Act
        ResponseEntity<Map<String, String>> responseEntity = makeGetRequest("/ping", new ParameterizedTypeReference<Map<String, String>>() {
        });

        //Assert
        assertThat(responseEntity.getStatusCode(), is(equalTo(OK)));
        assertThat(responseEntity.getBody(), is(equalTo(Map.of("status", "ok"))));
    }
}
