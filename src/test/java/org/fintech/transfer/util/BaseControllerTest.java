package org.fintech.transfer.util;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class BaseControllerTest {
    @LocalServerPort
    private int serverPort;

    @Autowired
    private TestRestTemplate restTemplate;
    private static final HttpHeaders HEADERS;

    static {
        HEADERS = new HttpHeaders();
        HEADERS.setAccept(Collections.singletonList(MediaType.ALL));
        HEADERS.setContentType(MediaType.APPLICATION_JSON);
    }

    protected  <R, P> ResponseEntity<R> makePostRequest(String resourcePath, P request, ParameterizedTypeReference<R> responseType) {
        return makePostRequest(resourcePath, request, responseType, Collections.emptyMap());
    }

    protected  <R, P> ResponseEntity<R> makePostRequest(String resourcePath, P request, ParameterizedTypeReference<R> responseType, Map<String, String> extraHeaders) {
        HttpHeaders headers = new HttpHeaders();
        headers.putAll(HEADERS);
        extraHeaders.forEach(headers::set);
        String url = "http://localhost:" + serverPort + resourcePath;
        return restTemplate.exchange(url, HttpMethod.POST, new HttpEntity<>(request, headers), responseType);
    }

    protected <T> ResponseEntity<T> makeGetRequest(String resourcePath, ParameterizedTypeReference<T> responseType) {
        String url = "http://localhost:" + serverPort + resourcePath;
        return restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(HEADERS), responseType);
    }

}
