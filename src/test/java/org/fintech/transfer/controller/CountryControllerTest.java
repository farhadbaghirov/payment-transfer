package org.fintech.transfer.controller;

import org.fintech.transfer.model.CountryDTO;
import org.fintech.transfer.util.BaseControllerTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.http.HttpStatus.OK;

class CountryControllerTest extends BaseControllerTest {

    @Test
    @DisplayName("GET /countries returns 200 OK with the full ISO 3166-1 country list")
    void getAllCountries() {
        //Act
        ResponseEntity<List<CountryDTO>> responseEntity = makeGetRequest("/countries", new ParameterizedTypeReference<List<CountryDTO>>() {
        });

        //Assert
        assertThat(responseEntity.getStatusCode(), is(OK));
        assertThat(responseEntity.getBody(), is(notNullValue()));
        assertThat(responseEntity.getBody(), hasSize(249));
        assertThat(responseEntity.getBody(), hasItems(
                CountryDTO.builder().name("Azerbaijan").build(),
                CountryDTO.builder().name("Zimbabwe").build(),
                CountryDTO.builder().name("Åland Islands").build(),
                CountryDTO.builder().name("Côte d'Ivoire").build(),
                CountryDTO.builder().name("United States of America (the)").build(),
                CountryDTO.builder().name("Taiwan (Province of China)").build(),
                CountryDTO.builder().name("Zambia").build()
        ));
    }
}
