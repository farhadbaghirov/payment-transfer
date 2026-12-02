package org.fintech.transfer.controller;

import org.fintech.transfer.util.BaseControllerTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.springframework.http.HttpStatus.OK;

class CityControllerTest extends BaseControllerTest {

    @Test
    @DisplayName("List of Azerbaijan cities is returned in '/cities' API")
    void listOfCities() {
        //Arrange

        //Act
        ResponseEntity<List<String>> responseEntity = makeGetRequest("/cities", new ParameterizedTypeReference<List<String>>() {
        });

        //Assert
        assertThat(responseEntity.getStatusCode(), is(equalTo(OK)));
        assertThat(responseEntity.getBody(), contains(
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
        ));
    }
}
