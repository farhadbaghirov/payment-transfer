package org.fintech.transfer.controller;

import org.fintech.transfer.util.BaseControllerTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.http.HttpStatus.OK;

class BankControllerTest extends BaseControllerTest {

    @Test
    @DisplayName("GET /banks returns 200 OK with the two fixed partner banks")
    void getAllBanks() {
        //Act
        ResponseEntity<List<Map<String, String>>> responseEntity = makeGetRequest("/banks", new ParameterizedTypeReference<List<Map<String, String>>>() {
        });

        //Assert
        assertThat(responseEntity.getStatusCode(), is(OK));
        assertThat(responseEntity.getBody(), hasSize(2));
        assertThat(responseEntity.getBody(), is(equalTo(List.of(
                Map.of("code", "D1", "name", "Demo Bank One"),
                Map.of("code", "D2", "name", "Demo Bank Two")
        ))));
    }
}
