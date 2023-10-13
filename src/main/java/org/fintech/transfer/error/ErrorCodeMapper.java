package org.fintech.transfer.error;

import org.springframework.http.HttpStatus;

import java.util.HashMap;
import java.util.Map;

public class ErrorCodeMapper {

    private ErrorCodeMapper() {
    }

    private static final Map<ErrorCode, HttpStatus> httpStatuses = new HashMap<>();

    public static void addHttpMappings(Map<ErrorCode, HttpStatus> statusMappings) {
        httpStatuses.putAll(statusMappings);
    }

    public static HttpStatus getHttpStatus(ErrorCode errorCode) {
        return httpStatuses.get(errorCode);
    }

}
