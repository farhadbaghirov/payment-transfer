package org.fintech.transfer.controller;

import org.fintech.transfer.util.BaseControllerTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.springframework.http.HttpStatus.OK;

class CurrencyControllerTest extends BaseControllerTest {

    @Test
    @DisplayName("GET /currencies returns 200 OK with body [AZN, EUR, USD]")
    void currencies() {
        //Act
        ResponseEntity<List<String>> responseEntity = makeGetRequest("/currencies", new ParameterizedTypeReference<List<String>>() {
        });

        //Assert
        assertThat(responseEntity.getStatusCode(), is(equalTo(OK)));
        assertThat(responseEntity.getBody(), is(equalTo(List.of("AZN", "EUR", "USD"))));
    }
}
