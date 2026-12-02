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
import static org.hamcrest.Matchers.is;
import static org.springframework.http.HttpStatus.OK;

class FaqControllerTest extends BaseControllerTest {

    @Test
    @DisplayName("GET /faq returns 200 OK with the two fixed FAQ entries")
    void faq() {
        //Act
        ResponseEntity<List<Map<String, String>>> responseEntity = makeGetRequest("/faq", new ParameterizedTypeReference<List<Map<String, String>>>() {
        });

        //Assert
        assertThat(responseEntity.getStatusCode(), is(equalTo(OK)));
        assertThat(responseEntity.getBody(), is(equalTo(List.of(
                Map.of("question", "How long does a transfer take?", "answer", "Instantly."),
                Map.of("question", "Is there a fee?", "answer", "No.")
        ))));
    }
}
