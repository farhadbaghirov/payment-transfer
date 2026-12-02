package org.fintech.transfer.controller;

import org.fintech.transfer.error.ErrorResponse;
import org.fintech.transfer.util.BaseControllerTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.OK;

class FeeEstimateControllerTest extends BaseControllerTest {

    @Test
    @DisplayName("GET /fees/estimate?amount=100.00 returns 200 OK with the minimum fee 1.00")
    void estimateFeeWithMinimum() {
        //Act
        ResponseEntity<Map<String, BigDecimal>> responseEntity = makeGetRequest("/fees/estimate?amount=100.00",
                new ParameterizedTypeReference<Map<String, BigDecimal>>() {
                });

        //Assert
        assertThat(responseEntity.getStatusCode(), is(equalTo(OK)));
        assertThat(responseEntity.getBody(), is(equalTo(Map.of("amount", new BigDecimal("100.00"), "fee", new BigDecimal("1.00")))));
    }

    @Test
    @DisplayName("GET /fees/estimate?amount=1000.00 returns 200 OK with fee 5.00")
    void estimateFee() {
        //Act
        ResponseEntity<Map<String, BigDecimal>> responseEntity = makeGetRequest("/fees/estimate?amount=1000.00",
                new ParameterizedTypeReference<Map<String, BigDecimal>>() {
                });

        //Assert
        assertThat(responseEntity.getStatusCode(), is(equalTo(OK)));
        assertThat(responseEntity.getBody(), is(equalTo(Map.of("amount", new BigDecimal("1000.00"), "fee", new BigDecimal("5.00")))));
    }

    @Test
    @DisplayName("GET /fees/estimate?amount=0 returns 400 Bad Request")
    void zeroAmountReturnsBadRequest() {
        //Act
        ResponseEntity<ErrorResponse> responseEntity = makeGetRequest("/fees/estimate?amount=0",
                new ParameterizedTypeReference<ErrorResponse>() {
                });

        //Assert
        assertThat(responseEntity.getStatusCode(), is(equalTo(BAD_REQUEST)));
        assertThat(responseEntity.getBody().getCode(), is(equalTo("TRNSFR-0101")));
    }

    @Test
    @DisplayName("GET /fees/estimate?amount=-10 returns 400 Bad Request")
    void negativeAmountReturnsBadRequest() {
        //Act
        ResponseEntity<ErrorResponse> responseEntity = makeGetRequest("/fees/estimate?amount=-10",
                new ParameterizedTypeReference<ErrorResponse>() {
                });

        //Assert
        assertThat(responseEntity.getStatusCode(), is(equalTo(BAD_REQUEST)));
        assertThat(responseEntity.getBody().getCode(), is(equalTo("TRNSFR-0101")));
    }
}
